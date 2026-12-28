// SPDX-FileCopyrightText: 2026 Thomas Vincent
// SPDX-License-Identifier: MIT
package com.github.thomasvincent.jenkinsscripts.jobs

import com.cloudbees.groovy.cps.NonCPS
import groovy.transform.CompileStatic
import hudson.model.Job
import hudson.model.Node
import hudson.model.Queue
import hudson.model.queue.QueueListener

import java.util.concurrent.ConcurrentMap

/** Records when builds start, for throttles with a period. {@link JobThrottles} registers it. */
@CompileStatic
final class ThrottleListener extends QueueListener {

    /** The limits, as described in {@link JobThrottles}. */
    final ConcurrentMap<String, Map<String, Object>> limits

    ThrottleListener(ConcurrentMap<String, Map<String, Object>> limits) {
        this.limits = limits
    }

    /** Jenkins calls this under the queue lock, just before it creates the build. */
    @NonCPS
    @Override
    void onLeft(Queue.LeftItem item) {
        if (item.outcome == null) {
            return // Cancelled.
        }
        Node node = item.outcome.primaryWorkUnit.executor?.owner?.node
        long now = System.currentTimeMillis()
        for (Map<String, Object> limit : limits.values()) {
            int period = (int) limit.get('period')
            String name = (String) limit.get('name')
            boolean counts = limit.get('kind') == JobThrottles.JOB ?
                item.task instanceof Job && ((Job) item.task).fullName == name :
                ThrottleDispatcher.takesNewExecutor(item.task) && ThrottleDispatcher.hasLabel(node, name)
            if (period > 0 && counts) {
                Deque<Long> starts = (Deque<Long>) limit.get('starts')
                while (!starts.isEmpty() && starts.peekFirst() <= now - period * 1000L) {
                    starts.pollFirst()
                }
                starts.addLast(now)
            }
        }
    }
}
