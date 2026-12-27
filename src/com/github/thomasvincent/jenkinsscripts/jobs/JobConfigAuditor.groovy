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

import com.github.thomasvincent.jenkinsscripts.util.ControllerFileAccess
import com.cloudbees.groovy.cps.NonCPS
import jenkins.model.Jenkins
import hudson.model.Job
import hudson.model.TopLevelItem
import hudson.model.AbstractItem
import hudson.plugins.git.GitSCM
import hudson.plugins.git.extensions.GitSCMExtension
import hudson.plugins.git.extensions.impl.CloneOption
import hudson.scm.SCM
import hudson.tasks.Builder
import hudson.tasks.Publisher
import hudson.triggers.Trigger
import hudson.triggers.TriggerDescriptor
import hudson.security.Permission
import java.io.ByteArrayOutputStream

import com.github.thomasvincent.jenkinsscripts.util.ValidationUtils
import com.github.thomasvincent.jenkinsscripts.util.ErrorHandler

import java.util.logging.Level
import java.util.logging.Logger
import java.util.regex.Pattern

/**
 * Audits Jenkins job configurations for security and compliance.
 *
 * Detects insecure configurations, deprecated plugins, and policy violations.
 *
 * @author Thomas Vincent
 * @since 1.2
 */
class JobConfigAuditor {
    private static final Logger LOGGER = Logger.getLogger(JobConfigAuditor.class.getName())

    private final Jenkins jenkins
    private final List<ConfigAuditRule> auditRules = []

    /**
     * Creates a JobConfigAuditor instance.
     *
     * ```groovy
     * def auditor = new JobConfigAuditor(Jenkins.get())
     * ```
     *
     * @param jenkins Jenkins instance
     */
    JobConfigAuditor(Jenkins jenkins) {
        // Here, because auditJob would turn a refusal into a report without issues.
        ControllerFileAccess.require()
        this.jenkins = ValidationUtils.requireNonNull(jenkins, "Jenkins instance")
        registerDefaultRules()
    }

    /**
     * Audits a specific job's configuration.
     *
     * ```groovy
     * def report = auditor.auditJob("my-pipeline")
     * println "Issues found: ${report.issues.size()}"
     * ```
     *
     * @param jobName Name of job to audit
     * @return JobAuditReport for the job
     */
    @NonCPS
    JobAuditReport auditJob(String jobName) {
        jobName = ValidationUtils.requireNonEmpty(jobName, "Job name")

        Job job = jenkins.getItemByFullName(jobName, Job.class)
        if (job == null) {
            LOGGER.warning("Job not found: ${jobName}")
            return new JobAuditReport(jobName)
        }

        return ErrorHandler.withErrorHandling("auditing job ${jobName}", {
            JobAuditReport report = new JobAuditReport(job.fullName)

            // Extract job XML for content-based rules
            String jobXml = extractJobConfig(job)

            // Apply all audit rules
            auditRules.each { rule ->
                try {
                    List<ConfigIssue> issues = rule.check(job, jobXml)
                    issues.each { issue ->
                        report.addIssue(issue)
                    }
                } catch (Exception e) {
                    LOGGER.warning("Error applying rule ${rule.name} to job ${jobName}: ${e.message}")
                }
            }

            return report
        }, LOGGER, new JobAuditReport(jobName))
    }

    /**
     * Audits all jobs in Jenkins.
     *
     * ```groovy
     * def reports = auditor.auditAllJobs()
     * println "Found ${reports.size()} jobs with issues"
     * ```
     *
     * @param pattern Optional regex pattern to filter jobs by name
     * @return Map of job names to audit reports
     */
    @NonCPS
    Map<String, JobAuditReport> auditAllJobs(String pattern = null) {
        Pattern jobPattern = pattern ? Pattern.compile(pattern) : null

        Map<String, JobAuditReport> reports = [:]
        List<Job> allJobs = jenkins.getAllItems(Job.class)

        allJobs.each { job ->
            if (!jobPattern || jobPattern.matcher(job.fullName).matches()) {
                JobAuditReport report = auditJob(job.fullName)
                if (report.hasIssues()) {
                    reports[job.fullName] = report
                }
            }
        }

        LOGGER.info("Audited ${allJobs.size()} jobs, found issues in ${reports.size()}")
        return reports
    }

    /**
     * Registers a custom audit rule.
     *
     * ```groovy
     * auditor.registerRule(new CustomAuditRule())
     * ```
     *
     * @param rule Rule to register
     */
    @NonCPS
    void registerRule(ConfigAuditRule rule) {
        ValidationUtils.requireNonNull(rule, "Audit rule")
        auditRules.add(rule)
        LOGGER.fine("Registered audit rule: ${rule.name}")
    }

    /**
     * Gets all registered audit rules.
     *
     * ```groovy
     * def rules = auditor.getAuditRules()
     * println "Registered rules: ${rules.collect { it.name }}"
     * ```
     *
     * @return List of registered audit rules
     */
    @NonCPS
    List<ConfigAuditRule> getAuditRules() {
        return new ArrayList<>(auditRules)
    }

    /**
     * Generates a compliance report summarizing all issues.
     *
     * ```groovy
     * def complianceReport = auditor.generateComplianceReport()
     * println complianceReport.generateReport()
     * ```
     *
     * @return ComplianceReport summarizing all issues
     */
    @NonCPS
    ComplianceReport generateComplianceReport() {
        Map<String, JobAuditReport> reports = auditAllJobs()
        return new ComplianceReport(reports)
    }

    /**
     * Fixes auto-fixable issues in a job.
     *
     * ```groovy
     * def fixed = auditor.fixJob("my-pipeline")
     * println "Fixed ${fixed.size()} issues"
     * ```
     *
     * @param jobName Name of job to fix
     * @return List of fixed issues
     */
    @NonCPS
    List<ConfigIssue> fixJob(String jobName) {
        jobName = ValidationUtils.requireNonEmpty(jobName, "Job name")

        Job job = jenkins.getItemByFullName(jobName, Job.class)
        if (job == null) {
            LOGGER.warning("Job not found: ${jobName}")
            return []
        }

        return ErrorHandler.withErrorHandling("fixing job ${jobName}", {
            List<ConfigIssue> fixedIssues = []

            // Audit job to find issues
            JobAuditReport report = auditJob(jobName)

            // Filter auto-fixable issues
            List<ConfigIssue> fixableIssues = report.issues.findAll { it.autoFixable }

            if (fixableIssues.isEmpty()) {
                LOGGER.info("No auto-fixable issues found for job ${jobName}")
                return fixedIssues
            }

            // Apply fixes
            fixableIssues.each { issue ->
                try {
                    boolean fixed = issue.rule.fix(job)
                    if (fixed) {
                        fixedIssues.add(issue)
                        LOGGER.info("Fixed issue: ${issue.description} in job ${jobName}")
                    }
                } catch (Exception e) {
                    LOGGER.warning("Error fixing issue in job ${jobName}: ${e.message}")
                }
            }

            return fixedIssues
        }, LOGGER, [])
    }

    /**
     * Registers default audit rules.
     */
    @NonCPS
    private void registerDefaultRules() {
        // Security rules
        registerRule(new UnrestrictedAgentRule())
        registerRule(new InsecureCredentialsRule())
        registerRule(new ScriptSecurityRule())

        // Best practices rules
        registerRule(new TimeoutRule())
        registerRule(new GitShallowCloneRule())
        registerRule(new ConcurrencyRule())

        // Deprecated features rules
        registerRule(new DeprecatedPluginsRule())
        registerRule(new LegacyScmRule())
    }

    /**
     * Extracts XML configuration from a job.
     *
     * @param job Job to extract configuration from
     * @return XML configuration as string
     */
    @NonCPS
    private String extractJobConfig(Job job) {
        ControllerFileAccess.require()
        ValidationUtils.requireNonNull(job, "Job instance")

        return ErrorHandler.withErrorHandling("extracting job config for ${job.fullName}", {
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream()
            job.writeConfigDotXml(outputStream)
            return outputStream.toString("UTF-8")
        }, LOGGER, "")
    }
}
