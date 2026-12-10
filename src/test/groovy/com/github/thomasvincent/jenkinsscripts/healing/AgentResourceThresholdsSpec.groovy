// SPDX-FileCopyrightText: 2026 Thomas Vincent <thomasvincent@gmail.com>
// SPDX-License-Identifier: MIT

package com.github.thomasvincent.jenkinsscripts.healing

import spock.lang.Specification
import spock.lang.Unroll

class AgentResourceThresholdsSpec extends Specification {

    static class DiskResult {
        long freeSize
    }

    static class ResponseResult {
        long average
    }

    private static final long MB = 1024L * 1024L

    @Unroll
    def "lowDiskSpaceMB reports #expected for #bytes free bytes"() {
        expect:
        AgentResourceThresholds.lowDiskSpaceMB(new DiskResult(freeSize: bytes)) == expected

        where:
        bytes              | expected
        0L                 | 0L
        512L * MB + 7L     | 512L
        1023L * MB         | 1023L
        1024L * MB - 1L    | 1023L
        1024L * MB         | null
        50L * 1024L * MB   | null
    }

    @Unroll
    def "slowResponseMs reports #expected for an average of #avg ms"() {
        expect:
        AgentResourceThresholds.slowResponseMs(new ResponseResult(average: avg)) == expected

        where:
        avg    | expected
        0L     | null
        5000L  | null
        5001L  | 5001L
        60000L | 60000L
    }

    def "missing monitor results and results without the property are ignored"() {
        expect:
        AgentResourceThresholds.lowDiskSpaceMB(null) == null
        AgentResourceThresholds.slowResponseMs(null) == null
        AgentResourceThresholds.lowDiskSpaceMB('not a disk result') == null
        AgentResourceThresholds.slowResponseMs(new DiskResult(freeSize: 1L)) == null
    }

    def "monitor keys match the Jenkins node monitor class names"() {
        expect:
        AgentResourceThresholds.DISK_SPACE_MONITOR == hudson.node_monitors.DiskSpaceMonitor.name
        AgentResourceThresholds.RESPONSE_TIME_MONITOR == hudson.node_monitors.ResponseTimeMonitor.name
    }
}
