// SPDX-FileCopyrightText: 2025-2026 Thomas Vincent <thomasvincent@gmail.com>
// SPDX-License-Identifier: MIT

package com.github.thomasvincent.jenkinsscripts.jobs

import com.cloudbees.groovy.cps.NonCPS

/**
 * Overall compliance report for Jenkins jobs.
 */
class ComplianceReport {
    Map<String, JobAuditReport> jobReports

    ComplianceReport(Map<String, JobAuditReport> jobReports) {
        this.jobReports = jobReports
    }

    /**
     * Gets the total number of issues.
     *
     * @return Total issues
     */
    @NonCPS
    int getTotalIssueCount() {
        return jobReports.values().sum { it.issues.size() } ?: 0
    }

    /**
     * Gets the number of issues by severity.
     *
     * @return Map of severity to count
     */
    @NonCPS
    Map<IssueSeverity, Integer> getIssueCountBySeverity() {
        Map<IssueSeverity, Integer> counts = [:]

        IssueSeverity.values().each { severity ->
            counts[severity] = 0
        }

        jobReports.values().each { report ->
            report.issues.each { issue ->
                counts[issue.severity] = (counts[issue.severity] ?: 0) + 1
            }
        }

        return counts
    }

    /**
     * Gets the number of issues by category.
     *
     * @return Map of category to count
     */
    @NonCPS
    Map<String, Integer> getIssueCountByCategory() {
        Map<String, Integer> counts = [:]

        jobReports.values().each { report ->
            report.issues.each { issue ->
                counts[issue.category] = (counts[issue.category] ?: 0) + 1
            }
        }

        return counts
    }

    /**
     * Gets jobs with critical issues.
     *
     * @return List of job names with critical issues
     */
    @NonCPS
    List<String> getJobsWithCriticalIssues() {
        return jobReports.findAll { jobName, report ->
            report.getIssuesBySeverity(IssueSeverity.CRITICAL).size() > 0
        }.keySet().toList()
    }

    /**
     * Generates a formatted compliance report.
     *
     * @return Formatted report
     */
    @NonCPS
    String generateReport() {
        StringBuilder report = new StringBuilder()

        report.append("Jenkins Job Compliance Report\n")
        report.append("============================\n")
        report.append("Generated: ${new Date()}\n\n")

        report.append("Overview:\n")
        report.append("- Total jobs analyzed: ${jobReports.size()}\n")
        report.append("- Total issues found: ${getTotalIssueCount()}\n\n")

        // Severity breakdown
        report.append("Issues by Severity:\n")
        getIssueCountBySeverity().each { severity, count ->
            if (count > 0) {
                report.append("- ${severity}: ${count}\n")
            }
        }
        report.append("\n")

        // Category breakdown
        report.append("Issues by Category:\n")
        getIssueCountByCategory().each { category, count ->
            report.append("- ${category}: ${count}\n")
        }
        report.append("\n")

        // Critical issues
        List<String> criticalJobs = getJobsWithCriticalIssues()
        if (!criticalJobs.isEmpty()) {
            report.append("Jobs with Critical Issues (${criticalJobs.size()}):\n")
            criticalJobs.each { jobName ->
                report.append("- ${jobName}\n")
            }
            report.append("\n")
        }

        // Top 5 jobs with most issues
        report.append("Top 5 Jobs with Most Issues:\n")
        jobReports.sort { -it.value.issues.size() }.take(5).each { jobName, jobReport ->
            report.append("- ${jobName}: ${jobReport.issues.size()} issues\n")
        }

        return report.toString()
    }
}
