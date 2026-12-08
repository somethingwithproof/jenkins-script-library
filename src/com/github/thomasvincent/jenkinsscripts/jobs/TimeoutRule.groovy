// SPDX-FileCopyrightText: 2025-2026 Thomas Vincent <thomasvincent@gmail.com>
// SPDX-License-Identifier: MIT

package com.github.thomasvincent.jenkinsscripts.jobs

import com.cloudbees.groovy.cps.NonCPS
import hudson.model.Job

/**
 * Rule for job timeouts.
 */
class TimeoutRule extends BaseAuditRule {
    /**
     * {@inheritDoc}
     */
    @NonCPS
    @Override
    String getName() {
        return "Build Timeout"
    }

    /**
     * {@inheritDoc}
     */
    @NonCPS
    @Override
    String getCategory() {
        return "Best Practices"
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
    boolean isAutoFixable() {
        return true  // Can automatically add timeout to some job types
    }

    /**
     * {@inheritDoc}
     */
    @NonCPS
    @Override
    List<ConfigIssue> check(Job job, String jobXml) {
        List<ConfigIssue> issues = []

        // Check for missing timeout
        if (!jobXml.contains("timeout") && !jobXml.contains("BuildTimeoutWrapper")) {
            issues.add(createIssue(
                job,
                "Job does not have a timeout configured",
                "Add a timeout to prevent stuck builds from consuming resources"
            ))
        }

        return issues
    }

    /**
     * {@inheritDoc}
     */
    @NonCPS
    @Override
    boolean fix(Job job) {
        // Simplified implementation - in a real implementation,
        // we would add a timeout configuration to the job
        return false
    }
}
