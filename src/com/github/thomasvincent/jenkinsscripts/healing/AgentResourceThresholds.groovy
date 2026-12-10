// SPDX-FileCopyrightText: 2026 Thomas Vincent <thomasvincent@gmail.com>
// SPDX-License-Identifier: MIT

package com.github.thomasvincent.jenkinsscripts.healing

import com.cloudbees.groovy.cps.NonCPS
import groovy.transform.CompileStatic
import org.codehaus.groovy.runtime.InvokerHelper

/**
 * Disk-space and response-time limits that {@link SelfHealingAgentManager} warns about.
 *
 * Reads node-monitor results by property name, so any object with a {@code freeSize} or
 * {@code average} property works and no Jenkins controller is needed.
 */
@CompileStatic
final class AgentResourceThresholds {

    static final String DISK_SPACE_MONITOR = 'hudson.node_monitors.DiskSpaceMonitor'
    static final String RESPONSE_TIME_MONITOR = 'hudson.node_monitors.ResponseTimeMonitor'

    private AgentResourceThresholds() {
    }

    /**
     * Free disk space in MB when it is below 1 GB, otherwise null. Null also when the
     * monitor result is missing or has no {@code freeSize}.
     */
    @NonCPS
    static Long lowDiskSpaceMB(Object diskSpace) {
        if (diskSpace?.hasProperty('freeSize')) {
            long freeBytes = (InvokerHelper.getProperty(diskSpace, 'freeSize') as Number).longValue()
            long freeMB = freeBytes.intdiv(1024L * 1024L).longValue()

            if (freeMB < 1024) {  // Less than 1GB
                return freeMB
            }
        }
        return null
    }

    /**
     * Average response time in ms when it exceeds 5 seconds, otherwise null. Null also when
     * the monitor result is missing or has no {@code average}.
     */
    @NonCPS
    static Long slowResponseMs(Object responseTime) {
        if (responseTime?.hasProperty('average')) {
            long avgMs = (InvokerHelper.getProperty(responseTime, 'average') as Number).longValue()

            if (avgMs > 5000) {  // More than 5 seconds
                return avgMs
            }
        }
        return null
    }
}
