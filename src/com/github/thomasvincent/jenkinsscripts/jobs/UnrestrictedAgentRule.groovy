// SPDX-FileCopyrightText: 2025-2026 Thomas Vincent <thomasvincent@gmail.com>
// SPDX-License-Identifier: MIT

package com.github.thomasvincent.jenkinsscripts.jobs

import com.cloudbees.groovy.cps.NonCPS
import hudson.model.Job

/**
 * Rule for unrestricted agent usage.
 */
class UnrestrictedAgentRule extends BaseAuditRule {
    /**
     * {@inheritDoc}
     */
    @NonCPS
    @Override
    String getName() {
        return "Unrestricted Agent"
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

        // Check for pipeline with agent any or no agent restrictions
        if (jobXml.contains("agent any") || (jobXml.contains("pipeline") && !jobXml.contains("agent {"))) {
            issues.add(createIssue(
                job,
                "Job uses unrestricted agent execution",
                "Use agent with label restrictions or specific nodes"
            ))
        }

        return issues
    }
}
