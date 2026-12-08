// SPDX-FileCopyrightText: 2025-2026 Thomas Vincent <thomasvincent@gmail.com>
// SPDX-License-Identifier: MIT

package com.github.thomasvincent.jenkinsscripts.jobs

import com.cloudbees.groovy.cps.NonCPS
import hudson.model.Job

/**
 * Rule for build concurrency.
 */
class ConcurrencyRule extends BaseAuditRule {
    /**
     * {@inheritDoc}
     */
    @NonCPS
    @Override
    String getName() {
        return "Build Concurrency"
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
    List<ConfigIssue> check(Job job, String jobXml) {
        List<ConfigIssue> issues = []

        // Check for missing concurrency control
        if (!jobXml.contains("disableConcurrentBuilds") && !jobXml.contains("throttle")) {
            issues.add(createIssue(
                job,
                "Job does not have concurrency control",
                "Add disableConcurrentBuilds or throttle to prevent resource contention"
            ))
        }

        return issues
    }
}
