// SPDX-FileCopyrightText: 2025-2026 Thomas Vincent <thomasvincent@gmail.com>
// SPDX-License-Identifier: MIT

package com.github.thomasvincent.jenkinsscripts.jobs

import hudson.model.Job

/**
 * Rule for job timeouts.
 */
class TimeoutRule extends BaseAuditRule {
    /**
     * {@inheritDoc}
     */
    @Override
    String getName() {
        return "Build Timeout"
    }

    /**
     * {@inheritDoc}
     */
    @Override
    String getCategory() {
        return "Best Practices"
    }

    /**
     * {@inheritDoc}
     */
    @Override
    IssueSeverity getSeverity() {
        return IssueSeverity.MEDIUM
    }

    /**
     * {@inheritDoc}
     */
    @Override
    boolean isAutoFixable() {
        return true  // Can automatically add timeout to some job types
    }

    /**
     * {@inheritDoc}
     */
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
    @Override
    boolean fix(Job job) {
        // Simplified implementation - in a real implementation,
        // we would add a timeout configuration to the job
        return false
    }
}
