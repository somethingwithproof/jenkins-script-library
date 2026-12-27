// SPDX-FileCopyrightText: 2026 Thomas Vincent
// SPDX-License-Identifier: MIT
package com.github.thomasvincent.jenkinsscripts.security

import com.cloudbees.groovy.cps.NonCPS

import hudson.ExtensionList
import jenkins.model.Jenkins
import jenkins.security.UpdateSiteWarningsConfiguration

/** Security warnings that the Jenkins update sites publish for the installed core and plugins. */
class SecurityWarnings {

    /**
     * List the warnings that apply to the installed versions, including those an administrator
     * has hidden. When available is false an update site has not been read, so an empty list
     * does not mean that the controller has no known vulnerabilities.
     */
    @NonCPS
    static Map inspect(Jenkins controller) {
        controller.checkPermission(Jenkins.SYSTEM_READ)
        def sites = controller.updateCenter.sites
        boolean available = !sites.empty && sites.every { site -> site.data != null }
        def configuration = ExtensionList.lookupSingleton(UpdateSiteWarningsConfiguration)
        def warnings = configuration.applicableWarnings.collect { warning ->
            def plugin = configuration.getPlugin(warning)
            [id: warning.id, component: warning.component, core: plugin == null,
             version: plugin == null ? Jenkins.VERSION : plugin.version,
             message: warning.message, url: warning.url, hidden: configuration.isIgnored(warning)]
        }.sort { warning -> "${warning.id} ${warning.component}".toString() }
        return [available: available, warnings: warnings]
    }

}
