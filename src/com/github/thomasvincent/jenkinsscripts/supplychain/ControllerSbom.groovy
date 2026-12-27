// SPDX-FileCopyrightText: 2026 Thomas Vincent
// SPDX-License-Identifier: MIT
package com.github.thomasvincent.jenkinsscripts.supplychain

import com.cloudbees.groovy.cps.NonCPS

import com.github.thomasvincent.jenkinsscripts.security.SecurityWarnings
import hudson.PluginWrapper
import java.time.Instant
import java.time.temporal.ChronoUnit
import java.util.jar.Attributes
import jenkins.model.Jenkins

/**
 * CycloneDX bill of materials for a Jenkins controller: the core, its plugins, their
 * dependencies and the security warnings published for the installed versions.
 */
class ControllerSbom {

    static final String DEFAULT_SPEC_VERSION = '1.7'
    // The document uses only fields that both releases define.
    private static final List<String> SPEC_VERSIONS = ['1.6', '1.7']
    private static final String CORE_REF = 'jenkins-core'

    /** Build the document for the running controller. The only option is specVersion. */
    @NonCPS
    static Map generate(Jenkins controller, Map options = [:]) {
        controller.checkPermission(Jenkins.SYSTEM_READ)
        def plugins = controller.pluginManager.plugins.collect { plugin -> describe(plugin) }
        return document(Jenkins.VERSION, plugins, SecurityWarnings.inspect(controller), options)
    }

    /** Assemble the document from plain values. */
    @NonCPS
    static Map document(String coreVersion, List<Map> plugins, Map security, Map options = [:]) {
        String specVersion = options.specVersion ?: DEFAULT_SPEC_VERSION
        if (!(specVersion in SPEC_VERSIONS)) {
            throw new IllegalArgumentException("specVersion must be one of ${SPEC_VERSIONS.join(', ')}")
        }
        def sorted = plugins.sort(false) { plugin -> plugin.id }
        def installed = sorted*.id as Set
        def dependencies = [[ref: CORE_REF, dependsOn: sorted.collect { plugin -> pluginRef(plugin.id) }]]
        sorted.each { plugin ->
            // An optional dependency that is not installed has no component to refer to.
            def present = plugin.dependencies.findAll { id -> id in installed }.unique(false).sort(false)
            dependencies << [ref: pluginRef(plugin.id), dependsOn: present.collect { id -> pluginRef(id) }]
        }
        return [
            bomFormat: 'CycloneDX',
            specVersion: specVersion,
            serialNumber: 'urn:uuid:' + UUID.randomUUID(),
            version: 1,
            metadata: [
                timestamp: Instant.now().truncatedTo(ChronoUnit.SECONDS).toString(),
                tools: [components: [[type: 'application', name: 'jenkins-script-library']]],
                component: [
                    type: 'application', 'bom-ref': CORE_REF, group: 'org.jenkins-ci.main', name: 'jenkins-war',
                    version: coreVersion, purl: mavenPurl('org.jenkins-ci.main', 'jenkins-war', coreVersion)
                ],
                properties: [[name: 'jenkins:security-warnings:available', value: security.available.toString()]]
            ],
            components: sorted.collect { plugin -> component(plugin) },
            dependencies: dependencies,
            vulnerabilities: vulnerabilities(security.warnings, installed)
        ]
    }

    @NonCPS
    private static Map describe(PluginWrapper plugin) {
        Attributes manifest = plugin.manifest.mainAttributes
        def licenses = []
        // A plugin with several licenses numbers the attributes after the first: Plugin-License-Name-2.
        for (int number = 1; ; number++) {
            String suffix = number == 1 ? '' : "-${number}"
            String name = manifest.getValue("Plugin-License-Name${suffix}")?.trim()
            if (!name) {
                break
            }
            licenses << [name: name, url: manifest.getValue("Plugin-License-Url${suffix}")?.trim()]
        }
        return [
            id: plugin.shortName, group: manifest.getValue('Group-Id')?.trim(), version: plugin.version,
            title: plugin.longName, active: plugin.active, licenses: licenses,
            website: plugin.url, scm: manifest.getValue('Plugin-ScmUrl')?.trim(),
            dependencies: plugin.dependencies.collect { dependency -> dependency.shortName }
        ]
    }

    @NonCPS
    private static Map component(Map plugin) {
        def result = [type: 'library', 'bom-ref': pluginRef(plugin.id), name: plugin.id, version: plugin.version]
        // Without a group ID the Maven coordinates are unknown, so there is no package URL to give.
        if (plugin.group) {
            result.group = plugin.group
            result.purl = mavenPurl(plugin.group, plugin.id, plugin.version)
        }
        if (plugin.title) {
            result.description = plugin.title
        }
        if (plugin.licenses) {
            result.licenses = plugin.licenses.collect { license ->
                [license: license.url ? [name: license.name, url: license.url] : [name: license.name]]
            }
        }
        def references = [website: plugin.website, vcs: plugin.scm].findAll { type, url -> url }
        if (references) {
            result.externalReferences = references.collect { type, url -> [type: type, url: url] }
        }
        result.properties = [[name: 'jenkins:plugin:active', value: plugin.active.toString()]]
        return result
    }

    @NonCPS
    private static List<Map> vulnerabilities(List<Map> warnings, Set<String> installed) {
        return warnings.findAll { warning -> warning.core || warning.component in installed }.collect { warning ->
            [
                id: warning.id,
                source: [name: 'Jenkins security advisory', url: warning.url],
                description: warning.message,
                affects: [[ref: warning.core ? CORE_REF : pluginRef(warning.component)]],
                properties: [[name: 'jenkins:warning:hidden', value: warning.hidden.toString()]]
            ]
        }
    }

    @NonCPS
    private static String pluginRef(String id) {
        return 'jenkins-plugin:' + id
    }

    @NonCPS
    private static String mavenPurl(String group, String name, String version) {
        return "pkg:maven/${group}/${name}@${URLEncoder.encode(version, 'UTF-8')}".toString()
    }

}
