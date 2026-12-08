// SPDX-FileCopyrightText: 2025-2026 Thomas Vincent <thomasvincent@gmail.com>
// SPDX-License-Identifier: MIT

package com.github.thomasvincent.jenkinsscripts.jobs

import hudson.model.Job

/**
 * Interface for job configuration audit rules.
 */
interface ConfigAuditRule {
    /**
     * Gets the name of the rule.
     *
     * @return Rule name
     */
    String getName()

    /**
     * Gets the category of the rule.
     *
     * @return Rule category
     */
    String getCategory()

    /**
     * Gets the severity of the rule.
     *
     * @return Rule severity
     */
    IssueSeverity getSeverity()

    /**
     * Checks a job for configuration issues.
     *
     * @param job Job to check
     * @param jobXml Job XML configuration
     * @return List of configuration issues
     */
    List<ConfigIssue> check(Job job, String jobXml)

    /**
     * Determines if the rule can auto-fix issues.
     *
     * @return true if auto-fixable
     */
    boolean isAutoFixable()

    /**
     * Fixes issues in a job.
     *
     * @param job Job to fix
     * @return true if fixed, false otherwise
     */
    boolean fix(Job job)
}
