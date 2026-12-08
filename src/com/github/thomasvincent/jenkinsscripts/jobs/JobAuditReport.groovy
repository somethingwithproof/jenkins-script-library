// SPDX-FileCopyrightText: 2025-2026 Thomas Vincent <thomasvincent@gmail.com>
// SPDX-License-Identifier: MIT

package com.github.thomasvincent.jenkinsscripts.jobs

import com.cloudbees.groovy.cps.NonCPS

/**
 * Report of configuration issues for a job.
 */
class JobAuditReport {
    String jobName
    List<ConfigIssue> issues = []

    JobAuditReport(String jobName) {
        this.jobName = jobName
    }

    /**
     * Adds an issue to the report.
     *
     * @param issue Issue to add
     */
    @NonCPS
    void addIssue(ConfigIssue issue) {
        issues.add(issue)
    }

    /**
     * Checks if the report has any issues.
     *
     * @return true if issues exist
     */
    @NonCPS
    boolean hasIssues() {
        return !issues.isEmpty()
    }

    /**
     * Gets issues by severity.
     *
     * @param severity Severity to filter by
     * @return List of issues with specified severity
     */
    @NonCPS
    List<ConfigIssue> getIssuesBySeverity(IssueSeverity severity) {
        return issues.findAll { it.severity == severity }
    }

    /**
     * Gets issues by category.
     *
     * @param category Category to filter by
     * @return List of issues with specified category
     */
    @NonCPS
    List<ConfigIssue> getIssuesByCategory(String category) {
        return issues.findAll { it.category == category }
    }

    /**
     * Generates a formatted report of issues.
     *
     * @return Formatted report
     */
    @NonCPS
    String generateReport() {
        StringBuilder report = new StringBuilder()

        report.append("Audit Report for ${jobName}\n")
        report.append("==============================\n")

        if (issues.isEmpty()) {
            report.append("No issues found.\n")
            return report.toString()
        }

        report.append("Total issues: ${issues.size()}\n\n")

        // Group by severity
        IssueSeverity.values().reverse().each { severity ->
            List<ConfigIssue> severityIssues = getIssuesBySeverity(severity)

            if (!severityIssues.isEmpty()) {
                report.append("${severity} Issues (${severityIssues.size()}):\n")

                severityIssues.each { issue ->
                    report.append("- ${issue.description}\n")
                    report.append("  Recommendation: ${issue.recommendation}\n")
                    if (issue.autoFixable) {
                        report.append("  (Auto-fixable)\n")
                    }
                }

                report.append("\n")
            }
        }

        return report.toString()
    }
}
