// SPDX-FileCopyrightText: 2025-2026 Thomas Vincent <thomasvincent@gmail.com>
// SPDX-License-Identifier: MIT

package com.github.thomasvincent.gradle

import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.testing.jacoco.plugins.JacocoPluginExtension
import org.gradle.testing.jacoco.tasks.JacocoCoverageVerification
import org.gradle.testing.jacoco.tasks.JacocoReport

/**
 * Convention plugin for JaCoCo coverage configuration.
 * Applies JaCoCo, writes XML, CSV and HTML reports after the unit tests, and makes
 * {@code check} fail when line or branch coverage of the unit test run drops below the
 * minimums set here.
 *
 * The minimums are the measured coverage rounded down to a whole percent. Raise them as
 * coverage improves; never lower them to make a build pass.
 */
class JacocoConventionPlugin implements Plugin<Project> {
    static final BigDecimal MINIMUM_LINE_COVERAGE = 0.27
    static final BigDecimal MINIMUM_BRANCH_COVERAGE = 0.22

    void apply(Project project) {
        project.plugins.apply('jacoco')

        project.extensions.configure(JacocoPluginExtension) { extension ->
            extension.toolVersion = '0.8.16'
        }

        project.tasks.withType(JacocoReport).configureEach { task ->
            task.reports {
                xml.required = true
                csv.required = true
                html.required = true
                html.outputLocation = project.layout.buildDirectory.dir('reports/jacoco/html')
            }
        }

        project.tasks.named('test') { it.finalizedBy('jacocoTestReport') }

        project.tasks.withType(JacocoCoverageVerification).configureEach { task ->
            task.violationRules {
                rule {
                    limit {
                        counter = 'LINE'
                        value = 'COVEREDRATIO'
                        minimum = MINIMUM_LINE_COVERAGE
                    }
                    limit {
                        counter = 'BRANCH'
                        value = 'COVEREDRATIO'
                        minimum = MINIMUM_BRANCH_COVERAGE
                    }
                }
            }
        }

        project.tasks.named('check') { it.dependsOn('jacocoTestCoverageVerification') }
    }
}
