// SPDX-FileCopyrightText: 2025-2026 Thomas Vincent <thomasvincent@gmail.com>
// SPDX-License-Identifier: MIT

/*
 * MIT License
 *
 * Copyright (c) 2023-2025 Thomas Vincent
 *
 * Permission is hereby granted, free of charge, to any person obtaining a copy
 * of this software and associated documentation files (the "Software"), to deal
 * in the Software without restriction, including without limitation the rights
 * to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
 * copies of the Software, and to permit persons to whom the Software is
 * furnished to do so, subject to the following conditions:
 *
 * The above copyright notice and this permission notice shall be included in all
 * copies or substantial portions of the Software.
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 * IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 * FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
 * AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
 * LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
 * OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
 * SOFTWARE.
 */

package com.github.thomasvincent.jenkinsscripts.jobs

import com.cloudbees.groovy.cps.NonCPS
import jenkins.model.Jenkins
import hudson.model.Queue
import hudson.model.Job
import hudson.model.Run
import hudson.model.Computer
import hudson.model.Executor
import hudson.model.Label

import com.github.thomasvincent.jenkinsscripts.util.ValidationUtils
import com.github.thomasvincent.jenkinsscripts.util.ErrorHandler

import java.util.logging.Logger

/**
 * Manages Jenkins job scheduling and throttling.
 *
 * Provides mechanisms to optimize job scheduling, implement rate limiting, and balance workloads.
 *
 * @author Thomas Vincent
 * @since 1.2
 */
class JobScheduler {
    private static final Logger LOGGER = Logger.getLogger(JobScheduler.class.getName())

    private final Jenkins jenkins

    /**
     * Creates a JobScheduler instance.
     *
     * ```groovy
     * def scheduler = new JobScheduler(Jenkins.get())
     * ```
     *
     * @param jenkins Jenkins instance
     */
    JobScheduler(Jenkins jenkins) {
        this.jenkins = ValidationUtils.requireNonNull(jenkins, "Jenkins instance")
    }

    /**
     * Analyzes the job queue and executor load distribution.
     *
     * ```groovy
     * def report = scheduler.analyzeQueue()
     * println "Queue size: ${report.queueSize}"
     * println "Blocked jobs: ${report.blockedJobs.size()}"
     * ```
     *
     * @return QueueAnalysisReport with current state
     */
    @NonCPS
    QueueAnalysisReport analyzeQueue() {
        QueueAnalysisReport report = new QueueAnalysisReport()

        return ErrorHandler.withErrorHandling("analyzing job queue", {
            // Analyze queue items
            Queue.Item[] queueItems = jenkins.queue.items
            report.queueSize = queueItems.length

            // Categorize queue items
            queueItems.each { item ->
                String jobName = item.task.name

                if (item.blocked) {
                    report.blockedJobs.add(jobName)
                }

                if (item.stuck) {
                    report.stuckJobs.add(jobName)
                }

                // Track job labels
                Label label = item.assignedLabel
                if (label) {
                    String labelName = label.name
                    report.labelDemand[labelName] = (report.labelDemand[labelName] ?: 0) + 1
                }
            }

            // Analyze executor load
            for (Computer computer : jenkins.computers) {
                String nodeName = computer.name ?: "master"
                int totalExecutors = computer.numExecutors
                int busyExecutors = 0

                // Skip offline nodes
                if (computer.offline) {
                    report.offlineNodes.add(nodeName)
                    continue
                }

                // Count busy executors
                for (Executor executor : computer.executors) {
                    if (executor.busy) {
                        busyExecutors++

                        // Record what's running
                        Queue.Executable executable = executor.currentExecutable
                        if (executable instanceof Run) {
                            Run run = (Run) executable
                            String jobName = run.parent.fullName
                            report.runningJobs.add(jobName)
                        }
                    }
                }

                // Calculate utilization
                if (totalExecutors > 0) {
                    double utilization = busyExecutors * 100.0 / totalExecutors
                    report.nodeUtilization[nodeName] = utilization

                    // Track executor availability
                    report.availableExecutors[nodeName] = totalExecutors - busyExecutors
                }

                // Track labels for this node
                Set<String> labels = computer.assignedLabels.collect { it.name }
                labels.each { label ->
                    if (label && !label.startsWith("node-")) {
                        if (!report.labelCapacity.containsKey(label)) {
                            report.labelCapacity[label] = 0
                        }
                        report.labelCapacity[label] += totalExecutors
                    }
                }
            }

            // Calculate resource pressure
            report.labelDemand.each { label, demand ->
                int capacity = report.labelCapacity[label] ?: 0
                if (capacity > 0) {
                    report.labelPressure[label] = demand * 100.0 / capacity
                } else {
                    report.labelPressure[label] = -1  // No capacity
                }
            }

            return report
        }, LOGGER, new QueueAnalysisReport())
    }

    /**
     * Limits how many builds of a job run at once. More builds wait in the queue.
     *
     * The limit applies at once, to Pipeline jobs too, and lasts until it is removed or Jenkins
     * restarts. Builds that already run count, but are not stopped. In a multibranch project, each
     * branch is a job of its own. Needs an administrator; builds that run as SYSTEM are refused.
     *
     * ```groovy
     * // Limit a job to max 2 concurrent builds
     * scheduler.setJobThrottle("intensive-job", 2)
     *
     * // Also start at most 5 builds in any 60 seconds
     * scheduler.setJobThrottle("api-job", 5, 60)
     * ```
     *
     * @param jobName Full name of the job
     * @param maxConcurrent Maximum concurrent builds, at least 1
     * @param periodSeconds With a value above 0, also the time in which at most maxConcurrent builds start
     * @return false if there is no such job
     */
    @NonCPS
    boolean setJobThrottle(String jobName, int maxConcurrent, int periodSeconds = 0) {
        JobThrottles.requireAdministrator()
        jobName = ValidationUtils.requireNonEmpty(jobName, "Job name")
        ThrottleConfig config = new ThrottleConfig(maxConcurrent, periodSeconds)
        Job job = jenkins.getItemByFullName(jobName, Job.class)
        if (!job) {
            LOGGER.warning("Job not found: ${jobName}")
            return false
        }
        JobThrottles.set(JobThrottles.JOB, job.fullName, config)
        LOGGER.info("Set throttle for job ${job.fullName}: ${config}")
        return true
    }

    /**
     * Removes the limit of a job. Needs an administrator.
     *
     * @param jobName Full name of the job
     * @return false if the job had no limit
     */
    @NonCPS
    boolean removeJobThrottle(String jobName) {
        return JobThrottles.remove(JobThrottles.JOB, ValidationUtils.requireNonEmpty(jobName, "Job name"))
    }

    /**
     * Limits how many executors are busy at once on all agents with a label together.
     *
     * Everything that runs on those agents counts, whichever label it asked for. For a Pipeline that
     * is each {@code node} block, not the build itself. The limit lasts as long as one for a job.
     *
     * ```groovy
     * scheduler.setLabelThrottle("database", 3)
     * ```
     *
     * @param labelName A single label, not an expression
     * @param maxConcurrent Maximum busy executors, at least 1
     * @param periodSeconds With a value above 0, also the time in which at most maxConcurrent builds start
     * @return true
     */
    @NonCPS
    boolean setLabelThrottle(String labelName, int maxConcurrent, int periodSeconds = 0) {
        labelName = ValidationUtils.requireNonEmpty(labelName, "Label name")
        ThrottleConfig config = new ThrottleConfig(maxConcurrent, periodSeconds)
        JobThrottles.set(JobThrottles.LABEL, labelName, config)
        LOGGER.info("Set throttle for label ${labelName}: ${config}")
        return true
    }

    /**
     * Removes the limit of a label. Needs an administrator.
     *
     * @param labelName Name of the label
     * @return false if the label had no limit
     */
    @NonCPS
    boolean removeLabelThrottle(String labelName) {
        return JobThrottles.remove(JobThrottles.LABEL, ValidationUtils.requireNonEmpty(labelName, "Label name"))
    }

    /** Removes every limit, whoever set it. Needs an administrator. */
    @NonCPS
    void removeAllThrottles() {
        JobThrottles.removeAll()
        LOGGER.info("Removed all throttles")
    }

    /**
     * Analyzes current resource usage and generates recommendations.
     *
     * ```groovy
     * def recommendations = scheduler.generateRecommendations()
     * recommendations.each { println it }
     * ```
     *
     * @return List of scheduling recommendations
     */
    @NonCPS
    List<String> generateRecommendations() {
        List<String> recommendations = []

        QueueAnalysisReport report = analyzeQueue()

        // Check for overloaded labels
        report.labelPressure.each { label, pressure ->
            if (pressure > 90) {
                recommendations.add("High demand for label '${label}': Consider adding more executors (${pressure.round(1)}% utilization)")
            }
        }

        // Check for underutilized nodes
        report.nodeUtilization.findAll { node, utilization -> utilization < 30 }.each { node, utilization ->
            recommendations.add("Low utilization for node '${node}': Consider consolidating workloads (${utilization.round(1)}% utilization)")
        }

        // Check for stuck jobs
        if (report.stuckJobs.size() > 0) {
            recommendations.add("${report.stuckJobs.size()} stuck jobs detected: ${report.stuckJobs.join(', ')}")
        }

        // Generate throttling recommendations
        getThrottleRecommendations(report).each { recommendations.add(it) }

        return recommendations
    }

    /**
     * Applies recommended throttle settings automatically. Jobs that have a limit keep it.
     * Needs an administrator.
     *
     * ```groovy
     * def applied = scheduler.autoOptimizeThrottling()
     * println "Applied ${applied.size()} throttle settings"
     * ```
     *
     * @return List of applied changes
     */
    @NonCPS
    List<String> autoOptimizeThrottling() {
        JobThrottles.requireAdministrator()
        List<String> applied = []
        Set<String> limited = getJobThrottles().keySet()

        // Get recommendations and apply them
        QueueAnalysisReport report = analyzeQueue()
        Map<String, Integer> recommendations = calculateThrottleSettings(report)

        recommendations.each { jobName, limit ->
            if (!limited.contains(jobName) && setJobThrottle(jobName, limit)) {
                applied.add("Set throttle for ${jobName}: max ${limit} concurrent builds")
            }
        }

        return applied
    }

    /**
     * Gets the job limits in force, whichever script set them. Needs an administrator.
     *
     * ```groovy
     * def throttles = scheduler.getJobThrottles()
     * throttles.each { job, config ->
     *     println "${job}: max ${config.maxConcurrent} concurrent"
     * }
     * ```
     *
     * @return Map of job names to throttle configs
     */
    @NonCPS
    Map<String, ThrottleConfig> getJobThrottles() {
        return JobThrottles.list(JobThrottles.JOB)
    }

    /**
     * Gets the label limits in force, whichever script set them. Needs an administrator.
     *
     * ```groovy
     * def throttles = scheduler.getLabelThrottles()
     * throttles.each { label, config ->
     *     println "${label}: max ${config.maxConcurrent} concurrent"
     * }
     * ```
     *
     * @return Map of label names to throttle configs
     */
    @NonCPS
    Map<String, ThrottleConfig> getLabelThrottles() {
        return JobThrottles.list(JobThrottles.LABEL)
    }

    /**
     * Generates throttle recommendations based on queue analysis.
     *
     * @param report Queue analysis report
     * @return List of throttle recommendations
     */
    @NonCPS
    private List<String> getThrottleRecommendations(QueueAnalysisReport report) {
        List<String> recommendations = []
        Map<String, Integer> throttleSettings = calculateThrottleSettings(report)

        // Recommendations need no administrator, but the limits in force do.
        Map<String, ThrottleConfig> inForce = Jenkins.get().hasPermission(Jenkins.ADMINISTER) ? getJobThrottles() : [:]

        throttleSettings.each { jobName, limit ->
            ThrottleConfig existing = inForce[jobName]
            if (!existing || existing.maxConcurrent != limit) {
                recommendations.add("Consider throttling job '${jobName}' to max ${limit} concurrent builds")
            }
        }

        return recommendations
    }

    /**
     * Calculates recommended throttle settings based on job history.
     *
     * @param report Queue analysis report
     * @return Map of job names to recommended concurrent build limits
     */
    @NonCPS
    private Map<String, Integer> calculateThrottleSettings(QueueAnalysisReport report) {
        Map<String, Integer> throttleSettings = [:]

        // Count active builds directly from computers/executors in O(E) instead of scanning full build history
        Map<String, Integer> concurrentByJob = [:]
        Map<String, Job> jobsByName = [:]

        for (Computer computer : jenkins.computers) {
            if (computer == null) {
                continue
            }
            // Pipeline builds run on one-off executors.
            for (Executor executor : computer.allExecutors) {
                if (executor.busy) {
                    Queue.Executable executable = executor.currentExecutable
                    if (executable instanceof Run) {
                        Run run = (Run) executable
                        Job parentJob = run.parent
                        if (parentJob != null) {
                            String jobName = parentJob.fullName
                            concurrentByJob[jobName] = (concurrentByJob[jobName] ?: 0) + 1
                            jobsByName[jobName] = parentJob
                        }
                    }
                }
            }
        }

        concurrentByJob.each { String jobName, int running ->
            if (running > 3) {
                throttleSettings[jobName] = calculateRecommendedLimit(jobsByName[jobName], running)
            }
        }

        return throttleSettings
    }

    /**
     * Calculates recommended concurrent builds limit for a job.
     *
     * @param job Job to calculate for
     * @param currentConcurrent Current concurrent builds
     * @return Recommended limit
     */
    @NonCPS
    private int calculateRecommendedLimit(Job job, int currentConcurrent) {
        // In a real implementation, this would analyze:
        // - Historical resource usage
        // - Build duration
        // - Node utilization
        // - Impact on other jobs

        // For this simplified implementation, we'll use a basic heuristic
        if (currentConcurrent > 10) {
            return 8  // Heavily throttle extremely concurrent jobs
        } else if (currentConcurrent > 5) {
            return 5  // Moderately throttle highly concurrent jobs
        } else {
            return 3  // Lightly throttle concurrent jobs
        }
    }
}
