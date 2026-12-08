// SPDX-FileCopyrightText: 2025-2026 Thomas Vincent <thomasvincent@gmail.com>
// SPDX-License-Identifier: MIT

package com.github.thomasvincent.jenkinsscripts.jobs

import com.cloudbees.groovy.cps.NonCPS
import hudson.model.Job

/**
 * Base class for audit rules with common functionality.
 */
abstract class BaseAuditRule implements ConfigAuditRule {
    /**
     * {@inheritDoc}
     */
    @NonCPS
    @Override
    boolean isAutoFixable() {
        return false
    }

    /**
     * {@inheritDoc}
     */
    @NonCPS
    @Override
    boolean fix(Job job) {
        return false
    }

    /**
     * Creates a configuration issue.
     *
     * @param job Job with the issue
     * @param description Issue description
     * @param recommendation Recommendation to fix
     * @return ConfigIssue instance
     */
    @NonCPS
    protected ConfigIssue createIssue(Job job, String description, String recommendation) {
        return new ConfigIssue(
            rule: this,
            jobName: job.fullName,
            description: description,
            recommendation: recommendation,
            severity: getSeverity(),
            category: getCategory(),
            autoFixable: isAutoFixable()
        )
    }
}
