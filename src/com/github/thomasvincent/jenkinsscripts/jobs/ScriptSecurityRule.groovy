// SPDX-FileCopyrightText: 2025-2026 Thomas Vincent <thomasvincent@gmail.com>
// SPDX-License-Identifier: MIT

package com.github.thomasvincent.jenkinsscripts.jobs

import com.cloudbees.groovy.cps.NonCPS
import hudson.model.Job

/**
 * Rule for script security issues.
 */
class ScriptSecurityRule extends BaseAuditRule {
    /**
     * {@inheritDoc}
     */
    @NonCPS
    @Override
    String getName() {
        return "Script Security"
    }

    /**
     * {@inheritDoc}
     */
    @NonCPS
    @Override
    String getCategory() {
        return "Security"
    }

    /**
     * {@inheritDoc}
     */
    @NonCPS
    @Override
    IssueSeverity getSeverity() {
        return IssueSeverity.HIGH
    }

    /**
     * {@inheritDoc}
     */
    @NonCPS
    @Override
    List<ConfigIssue> check(Job job, String jobXml) {
        List<ConfigIssue> issues = []

        // Check for sandbox bypassing
        if (jobXml.contains("sandbox>false</sandbox") ||
            jobXml.contains("scriptApproval")) {

            issues.add(createIssue(
                job,
                "Job uses script approval or sandbox bypass",
                "Use sandbox mode and approved standard libraries"
            ))
        }

        return issues
    }
}
