// SPDX-FileCopyrightText: 2025-2026 Thomas Vincent <thomasvincent@gmail.com>
// SPDX-License-Identifier: MIT

package com.github.thomasvincent.jenkinsscripts.scripts.securityscan

/**
 * Plain-text rendering of SecurityVulnerabilityScan results.
 */
class SecurityScanFormatter {

    /**
     * Formats the scan results into a human-readable string.
     *
     * @param scanResults The scan results map
     * @param includeDetailed Whether to include detailed information
     * @return Formatted string
     */
    static def formatScanResults(Map scanResults, boolean includeDetailed) {
        def builder = new StringBuilder()

        // Format header
        builder.append("=".multiply(80))
        builder.append("\n")
        builder.append("JENKINS SECURITY VULNERABILITY SCAN RESULTS\n")
        builder.append("=".multiply(80))
        builder.append("\n\n")

        // Format summary
        def summary = scanResults.summary
        builder.append("SUMMARY:\n")
        builder.append("  Scan Time: ${summary.scanTime}\n")
        builder.append("  Duration: ${formatDuration(summary.duration)}\n")
        builder.append("  Jenkins Version: ${summary.jenkinsVersion}\n")
        builder.append("  Total Findings: ${summary.totalFindings}\n")
        builder.append("  Scanned Areas: ${summary.scannedAreas.join(', ')}\n\n")

        builder.append("SEVERITY BREAKDOWN:\n")
        builder.append("  Critical: ${summary.severityCounts.critical}\n")
        builder.append("  High: ${summary.severityCounts.high}\n")
        builder.append("  Medium: ${summary.severityCounts.medium}\n")
        builder.append("  Low: ${summary.severityCounts.low}\n")
        builder.append("  Info: ${summary.severityCounts.info}\n\n")

        // Format findings
        if (scanResults.findings.isEmpty()) {
            builder.append("No security findings to report.\n\n")
        } else {
            builder.append("FINDINGS:\n")

            // Group by severity for better readability
            def severities = ['critical', 'high', 'medium', 'low', 'info']
            severities.each { severity ->
                def severityFindings = scanResults.findings.findAll { it.severity == severity }
                if (severityFindings) {
                    builder.append("\n${severity.toUpperCase()} SEVERITY (${severityFindings.size()}):\n")

                    severityFindings.each { finding ->
                        builder.append("-".multiply(80))
                        builder.append("\n")
                        builder.append("[${finding.id}] ${finding.title}\n")
                        builder.append("  Area: ${finding.area}\n")
                        builder.append("  Description: ${finding.description}\n")
                        builder.append("  Recommendation: ${finding.recommendation}\n")

                        if (includeDetailed && finding.evidence) {
                            builder.append("  Evidence:\n")
                            serializeEvidence(finding.evidence, builder, "    ")
                        }

                        builder.append("\n")
                    }
                }
            }
        }

        // Format compliance results if available
        if (scanResults.compliance) {
            builder.append("=".multiply(80))
            builder.append("\nCOMPLIANCE REPORTS\n")
            builder.append("=".multiply(80))
            builder.append("\n\n")

            scanResults.compliance.each { standard, report ->
                builder.append("${report.framework} (${report.version}):\n")
                builder.append("  Compliance: ${String.format("%.1f%%", report.compliancePercentage)}\n")
                builder.append("  Compliant Controls: ${report.compliantControls} of ${report.totalControls}\n")

                if (report.nonCompliantControls) {
                    builder.append("\n  Non-Compliant Controls:\n")
                    report.nonCompliantControls.each { controlIssue ->
                        builder.append("    - ${controlIssue.control}\n")
                    }
                }

                builder.append("\n")
            }
        }

        return builder.toString()
    }

    /**
     * Recursively serializes evidence data.
     *
     * @param evidence The evidence data
     * @param builder The string builder to append to
     * @param indent The indentation to use
     */
    static def serializeEvidence(evidence, StringBuilder builder, String indent) {
        if (evidence instanceof Map) {
            evidence.each { key, value ->
                if (value instanceof Map || value instanceof List) {
                    builder.append("${indent}${key}:\n")
                    serializeEvidence(value, builder, indent + "  ")
                } else {
                    builder.append("${indent}${key}: ${value}\n")
                }
            }
        } else if (evidence instanceof List) {
            evidence.eachWithIndex { item, index ->
                if (item instanceof Map || item instanceof List) {
                    builder.append("${indent}${index}:\n")
                    serializeEvidence(item, builder, indent + "  ")
                } else {
                    builder.append("${indent}${index}: ${item}\n")
                }
            }
        } else {
            builder.append("${indent}${evidence}\n")
        }
    }

    /**
     * Formats a duration in milliseconds to a human-readable string.
     *
     * @param durationMs Duration in milliseconds
     * @return Formatted duration string
     */
    static def formatDuration(long durationMs) {
        // Integer arithmetic: Groovy's "/" yields a BigDecimal, and "%" on a BigDecimal throws
        // UnsupportedOperationException.
        long totalSeconds = durationMs.intdiv(1000L)
        int minutes = (int) (totalSeconds.intdiv(60L))
        int hours = minutes.intdiv(60)

        minutes = minutes % 60
        BigDecimal seconds = new BigDecimal(durationMs % 60000L).movePointLeft(3)

        if (hours > 0) {
            return String.format("%dh %02dm %02ds", hours, minutes, (int)seconds)
        } else if (minutes > 0) {
            return String.format("%dm %02ds", minutes, (int)seconds)
        } else {
            return String.format("%.1fs", seconds)
        }
    }
}
