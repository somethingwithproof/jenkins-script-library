// SPDX-FileCopyrightText: 2025-2026 Thomas Vincent <thomasvincent@gmail.com>
// SPDX-License-Identifier: MIT

package com.github.thomasvincent.jenkinsscripts.jobs

import com.cloudbees.groovy.cps.NonCPS

/**
 * Contains health metrics for a Jenkins job.
 */
class JobHealthReport {
    String jobName
    int buildCount = 0

    // Build result metrics
    int successCount = 0
    int failureCount = 0
    int unstableCount = 0
    int abortedCount = 0
    double successRate = 0.0

    // Duration metrics
    long averageDuration = 0
    long minDuration = 0
    long maxDuration = 0
    double durationTrend = 0.0  // Percentage change (positive = getting slower)

    // Failure analysis
    Map<String, Integer> failurePatterns = [:]

    JobHealthReport(String jobName) {
        this.jobName = jobName
    }

    /**
     * Generates a formatted report string.
     *
     * @return String representation of the report
     */
    @NonCPS
    String generateReport() {
        StringBuilder report = new StringBuilder()

        report.append("Health Report for ${jobName}\n")
        report.append("==============================\n")
        report.append("Build Statistics:\n")
        report.append("- Total builds analyzed: ${buildCount}\n")
        report.append("- Success rate: ${String.format("%.1f", successRate)}%\n")
        report.append("- Successful builds: ${successCount}\n")
        report.append("- Failed builds: ${failureCount}\n")
        report.append("- Unstable builds: ${unstableCount}\n")
        report.append("- Aborted builds: ${abortedCount}\n")

        report.append("\nDuration Statistics:\n")
        report.append("- Average duration: ${formatDuration(averageDuration)}\n")
        report.append("- Minimum duration: ${formatDuration(minDuration)}\n")
        report.append("- Maximum duration: ${formatDuration(maxDuration)}\n")

        String trendDirection = durationTrend > 0 ? "increasing" : "decreasing"
        report.append("- Duration trend: ${String.format("%.1f", Math.abs(durationTrend))}% ${trendDirection}\n")

        if (failureCount > 0) {
            report.append("\nFailure Patterns:\n")
            failurePatterns.each { pattern, count ->
                double percentage = count * 100.0 / failureCount
                report.append("- ${pattern}: ${count} occurrences (${String.format("%.1f", percentage)}%)\n")
            }
        }

        report.append("\nRecommendations:\n")
        if (successRate < 80.0) {
            report.append("- Job has low success rate. Consider investigating frequent failures.\n")
        }

        if (durationTrend > 10.0) {
            report.append("- Job duration is increasing. Consider optimizing performance.\n")
        }

        if (abortedCount > buildCount * 0.2) {
            report.append("- High rate of aborted builds. Consider checking timeout settings.\n")
        }

        return report.toString()
    }

    /**
     * Formats duration in a human-readable format.
     *
     * @param durationMs Duration in milliseconds
     * @return Formatted duration string
     */
    @NonCPS
    private String formatDuration(long durationMs) {
        long seconds = durationMs / 1000
        long minutes = seconds / 60
        long hours = minutes / 60

        seconds %= 60
        minutes %= 60

        if (hours > 0) {
            return String.format("%d:%02d:%02d", hours, minutes, seconds)
        } else {
            return String.format("%d:%02d", minutes, seconds)
        }
    }
}
