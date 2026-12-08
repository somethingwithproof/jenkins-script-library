// SPDX-FileCopyrightText: 2025-2026 Thomas Vincent <thomasvincent@gmail.com>
// SPDX-License-Identifier: MIT

package com.github.thomasvincent.jenkinsscripts.jobs

import com.cloudbees.groovy.cps.NonCPS

/**
 * Represents a single configuration issue.
 */
class ConfigIssue {
    ConfigAuditRule rule
    String jobName
    String description
    String recommendation
    IssueSeverity severity
    String category
    boolean autoFixable

    /**
     * Gets a formatted description of the issue.
     *
     * @return Formatted description
     */
    @NonCPS
    String getFormattedDescription() {
        return "[${severity}] ${description}"
    }
}
