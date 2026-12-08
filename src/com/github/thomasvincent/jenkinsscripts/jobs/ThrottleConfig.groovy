// SPDX-FileCopyrightText: 2025-2026 Thomas Vincent <thomasvincent@gmail.com>
// SPDX-License-Identifier: MIT

package com.github.thomasvincent.jenkinsscripts.jobs

import com.cloudbees.groovy.cps.NonCPS

/**
 * Configuration for throttling jobs.
 */
class ThrottleConfig {
    final int maxConcurrent
    final int periodSeconds
    final Deque<Long> executionTimes = new ArrayDeque<>()

    ThrottleConfig(int maxConcurrent, int periodSeconds) {
        this.maxConcurrent = maxConcurrent
        this.periodSeconds = periodSeconds
    }

    /**
     * Atomically checks concurrency/rate limits and records an execution if allowed.
     *
     * @param currentRunningExecutions Number of instances currently running for the associated job/label.
     * @return true if acquired (and recorded when rate-limited), false if throttled.
     */
    @NonCPS
    synchronized boolean tryAcquire(int currentRunningExecutions) {
        if (!isAllowedToStart(currentRunningExecutions)) {
            return false
        }
        recordExecution()
        return true
    }

    /**
     * Checks if a new build is allowed to start under this throttle config.
     * Considers both immediate concurrency and rate limiting over a period.
     *
     * @param currentRunningExecutions Number of instances currently running for the associated job/label.
     * @return true if allowed to start, false if throttled.
     */
    @NonCPS
    synchronized boolean isAllowedToStart(int currentRunningExecutions) {
        if (currentRunningExecutions >= maxConcurrent) {
            return false
        }

        if (periodSeconds > 0) {
            long cutoffTime = System.currentTimeMillis() - (periodSeconds * 1000L)
            evictExpired(cutoffTime)
            if (executionTimes.size() >= maxConcurrent) {
                return false
            }
        }

        return true
    }

    /**
     * Records a new execution under this throttle when rate limiting is enabled.
     * Skips timestamp recording when periodSeconds <= 0 to avoid unbounded growth.
     */
    @NonCPS
    synchronized void recordExecution() {
        if (periodSeconds <= 0) {
            return
        }
        long currentTime = System.currentTimeMillis()
        evictExpired(currentTime - (periodSeconds * 1000L))
        executionTimes.addLast(currentTime)
    }

    @NonCPS
    private void evictExpired(long cutoffTime) {
        while (!executionTimes.isEmpty() && executionTimes.peekFirst() < cutoffTime) {
            executionTimes.pollFirst()
        }
    }
}
