// SPDX-FileCopyrightText: 2025-2026 Thomas Vincent <thomasvincent@gmail.com>
// SPDX-License-Identifier: MIT

package com.github.thomasvincent.jenkinsscripts.jobs

import com.cloudbees.groovy.cps.NonCPS
import groovy.transform.CompileStatic

/**
 * A limit on how many builds run at once and, with a period, on how many start within it.
 */
@CompileStatic
final class ThrottleConfig {
    final int maxConcurrent
    final int periodSeconds

    ThrottleConfig(int maxConcurrent, int periodSeconds) {
        if (maxConcurrent < 1) {
            throw new IllegalArgumentException("The limit must be at least 1, not ${maxConcurrent}")
        }
        if (periodSeconds < 0) {
            throw new IllegalArgumentException("The period cannot be negative: ${periodSeconds}")
        }
        this.maxConcurrent = maxConcurrent
        this.periodSeconds = periodSeconds
    }

    /**
     * Tells whether one more build may start.
     *
     * @param running builds that hold an executor, including those in assigned
     * @param assigned builds that have an executor but have not started yet
     * @param starts start times of earlier builds, in milliseconds
     * @param now the current time in milliseconds
     */
    @NonCPS
    boolean allows(int running, int assigned, Collection<Long> starts, long now) {
        if (running >= maxConcurrent) {
            return false
        }
        if (periodSeconds == 0) {
            return true
        }
        long since = now - periodSeconds * 1000L
        int recent = assigned
        for (Long start : starts) {
            if (start > since) {
                recent++
            }
        }
        return recent < maxConcurrent
    }

    @NonCPS
    @Override
    String toString() {
        return "max ${maxConcurrent} concurrent" +
            (periodSeconds > 0 ? ", max ${maxConcurrent} per ${periodSeconds}s" : '')
    }
}
