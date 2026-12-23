// SPDX-FileCopyrightText: 2025-2026 Thomas Vincent <thomasvincent@gmail.com>
// SPDX-License-Identifier: MIT

package com.github.thomasvincent.gradle

import org.gradle.api.Plugin
import org.gradle.api.Project
import org.owasp.dependencycheck.gradle.extension.DependencyCheckExtension

/**
 * Convention plugin for security scanning configuration.
 * Sets up standard OWASP dependency check settings.
 */
class SecurityConventionPlugin implements Plugin<Project> {
    void apply(Project project) {
        project.plugins.apply('org.owasp.dependencycheck')
        
        project.extensions.configure(DependencyCheckExtension) { extension ->
            extension.formats = ['HTML', 'XML', 'JSON']
            extension.failBuildOnCVSS = 7.0
            // Each suppression names one package and CVE with its reason.
            extension.suppressionFile = project.rootProject.file('config/dependency-check-suppressions.xml').path
            extension.nvd.datafeedUrl = 'https://nvd.nist.gov/feeds/json/cve/2.0/nvdcve-2.0-{0}.json.gz'
            extension.analyzers {
                assemblyEnabled = false
                nugetconfEnabled = false
                nodePackage.enabled = false
                retirejs.enabled = true
                ossIndex.enabled = true
                experimentalEnabled = true
            }
            extension.scanConfigurations = [
                'runtimeClasspath',
                'testRuntimeClasspath'
            ]
            extension.skipTestGroups = false
        }
    }
}

