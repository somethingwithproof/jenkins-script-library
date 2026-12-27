// SPDX-FileCopyrightText: 2026 Thomas Vincent
// SPDX-License-Identifier: MIT
package com.github.thomasvincent.jenkinsscripts.nodes

import com.cloudbees.groovy.cps.NonCPS

import hudson.model.Computer
import hudson.remoting.RequestAbortedException
import java.time.LocalDate
import java.time.YearMonth
import java.time.temporal.ChronoUnit
import jenkins.model.Jenkins

/**
 * Compares the Java version of the controller and its agents with the Jenkins Java support policy.
 *
 * Jenkins applies one policy to controllers and agents:
 * https://www.jenkins.io/doc/book/platform-information/support-policy-java/
 */
class JavaRuntimeAudit {

    static final int DEFAULT_WARN_DAYS = 365

    // Final month of Jenkins support. The policy gives months, so support counts through the last day.
    private static final Map<Integer, String> SUPPORT_ENDS = [
        8: '2022-08', 11: '2024-10', 17: '2026-03', 21: '2027-09', 25: '2029-09'
    ]
    private static final String UNKNOWN = 'unknown'
    private static final String UNSUPPORTED = 'unsupported'
    private static final String EXPIRING = 'expiring'

    /**
     * Report the Java runtime of the controller and every agent.
     *
     * @param options warnDays (days before the end of support that count as expiring) and
     *        asOf (ISO date to evaluate, today by default)
     */
    @NonCPS
    static Map inspect(Jenkins controller, Map options = [:]) {
        controller.checkPermission(Jenkins.SYSTEM_READ)
        int warnDays = options.warnDays == null ? DEFAULT_WARN_DAYS : options.warnDays as int
        if (warnDays < 0) {
            throw new IllegalArgumentException('warnDays must not be negative')
        }
        LocalDate asOf = options.asOf ? LocalDate.parse(options.asOf.toString()) : LocalDate.now()
        // The controller has no Computer when it has no executors, so read its own JVM directly.
        def runtimes = [[node: '(controller)', controller: true] +
            assess(System.getProperty('java.version'), asOf, warnDays)]
        controller.computers.findAll { computer -> !(computer instanceof Jenkins.MasterComputer) }
            .sort { computer -> computer.name }
            .each { computer ->
                runtimes << [node: computer.name, controller: false] +
                    assess(agentJavaVersion(computer), asOf, warnDays)
            }
        def counts = [supported: 0, expiring: 0, unsupported: 0, untested: 0, unknown: 0]
        runtimes.each { runtime -> counts[runtime.status] = counts[runtime.status] + 1 }
        return [asOf: asOf.toString(), warnDays: warnDays, runtimes: runtimes, counts: counts,
            actionRequired: counts[UNSUPPORTED] + counts[EXPIRING] > 0]
    }

    /**
     * Classify one java.version value. A release that Jenkins has no policy for is untested when
     * it is newer than the oldest supported release, and unsupported when it is older.
     */
    @NonCPS
    static Map assess(String version, LocalDate asOf, int warnDays = DEFAULT_WARN_DAYS) {
        Integer major = majorVersion(version)
        if (major == null) {
            return [version: version, major: null, status: UNKNOWN, supportEnds: null, daysLeft: null]
        }
        String month = SUPPORT_ENDS[major]
        if (month == null) {
            Integer oldest = SUPPORT_ENDS.findAll { release, end -> !lastDay(end).isBefore(asOf) }.keySet().min()
            String status = oldest != null && major < oldest ? UNSUPPORTED : 'untested'
            return [version: version, major: major, status: status, supportEnds: null, daysLeft: null]
        }
        LocalDate end = lastDay(month)
        long daysLeft = ChronoUnit.DAYS.between(asOf, end)
        String status = daysLeft < 0 ? UNSUPPORTED : (daysLeft <= warnDays ? EXPIRING : 'supported')
        return [version: version, major: major, status: status, supportEnds: end.toString(), daysLeft: daysLeft]
    }

    /** '1.8.0_392' is 8, '21.0.9' is 21 and '25-ea' is 25. */
    @NonCPS
    static Integer majorVersion(String version) {
        def match = version =~ /^(?:1\.)?(\d+)/
        return version && match.find() ? match.group(1).toInteger() : null
    }

    @NonCPS
    private static LocalDate lastDay(String month) {
        return YearMonth.parse(month).atEndOfMonth()
    }

    @NonCPS
    private static String agentJavaVersion(Computer computer) {
        if (computer.offline) {
            return null
        }
        try {
            return computer.systemProperties['java.version']
        } catch (IOException | RequestAbortedException ignored) {
            // The agent disconnected during the audit, so its version is unknown.
            return null
        }
    }

}
