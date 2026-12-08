// SPDX-FileCopyrightText: 2025-2026 Thomas Vincent <thomasvincent@gmail.com>
// SPDX-License-Identifier: MIT

package com.github.thomasvincent.jenkinsscripts.jobs

import com.cloudbees.groovy.cps.NonCPS
import hudson.model.Job

/**
 * Rule for deprecated plugins.
 */
class DeprecatedPluginsRule extends BaseAuditRule {
    // List of deprecated plugins and their replacements
    private static final Map<String, String> DEPRECATED_PLUGINS = [
        "checkstyle": "warnings-ng",
        "findbugs": "warnings-ng",
        "pmd": "warnings-ng",
        "analysis-core": "warnings-ng",
        "ssh-slaves": "ssh-agent",
        "subversion": "git",
        "cvs": "git"
    ]

    /**
     * {@inheritDoc}
     */
    @NonCPS
    @Override
    String getName() {
        return "Deprecated Plugins"
    }

    /**
     * {@inheritDoc}
     */
    @NonCPS
    @Override
    String getCategory() {
        return "Deprecated Features"
    }

    /**
     * {@inheritDoc}
     */
    @NonCPS
    @Override
    IssueSeverity getSeverity() {
        return IssueSeverity.MEDIUM
    }

    /**
     * {@inheritDoc}
     */
    @NonCPS
    @Override
    List<ConfigIssue> check(Job job, String jobXml) {
        List<ConfigIssue> issues = []

        // Check for deprecated plugins
        DEPRECATED_PLUGINS.each { deprecated, replacement ->
            String pattern = "<hudson.plugins.${deprecated}."
            if (jobXml.contains(pattern)) {
                issues.add(createIssue(
                    job,
                    "Job uses deprecated plugin: ${deprecated}",
                    "Migrate to recommended replacement: ${replacement}"
                ))
            }
        }

        return issues
    }
}
