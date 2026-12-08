// SPDX-FileCopyrightText: 2025-2026 Thomas Vincent <thomasvincent@gmail.com>
// SPDX-License-Identifier: MIT

package com.github.thomasvincent.jenkinsscripts.jobs

import com.cloudbees.groovy.cps.NonCPS

/**
 * Report containing queue and executor analysis.
 */
class QueueAnalysisReport {
    int queueSize = 0
    List<String> blockedJobs = []
    List<String> stuckJobs = []
    List<String> runningJobs = []
    List<String> offlineNodes = []

    Map<String, Double> nodeUtilization = [:]
    Map<String, Integer> availableExecutors = [:]

    Map<String, Integer> labelDemand = [:]
    Map<String, Integer> labelCapacity = [:]
    Map<String, Double> labelPressure = [:]

    /**
     * Generates a formatted report string.
     *
     * @return String representation of the report
     */
    @NonCPS
    String generateReport() {
        StringBuilder report = new StringBuilder()

        report.append("Jenkins Queue Analysis Report\n")
        report.append("============================\n")
        report.append("Generated: ${new Date()}\n\n")

        report.append("Queue Status:\n")
        report.append("- Queue size: ${queueSize}\n")
        report.append("- Blocked jobs: ${blockedJobs.size()}\n")
        report.append("- Stuck jobs: ${stuckJobs.size()}\n\n")

        report.append("Node Status:\n")
        if (offlineNodes.isEmpty()) {
            report.append("- All nodes online\n")
        } else {
            report.append("- Offline nodes: ${offlineNodes.join(', ')}\n")
        }

        report.append("\nExecutor Utilization:\n")
        nodeUtilization.sort { -it.value }.each { node, utilization ->
            report.append(String.format("- %-20s: %5.1f%% (%d available executors)\n",
                                       node, utilization, availableExecutors[node] ?: 0))
        }

        report.append("\nLabel Resource Pressure:\n")
        labelPressure.sort { -it.value }.each { label, pressure ->
            if (pressure >= 0) {
                report.append(String.format("- %-20s: %5.1f%% (Demand: %d, Capacity: %d)\n",
                                           label, pressure, labelDemand[label] ?: 0, labelCapacity[label] ?: 0))
            } else {
                report.append(String.format("- %-20s: No capacity (Demand: %d)\n",
                                           label, labelDemand[label] ?: 0))
            }
        }

        return report.toString()
    }
}
