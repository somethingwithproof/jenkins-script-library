// SPDX-FileCopyrightText: 2025-2026 Thomas Vincent <thomasvincent@gmail.com>
// SPDX-License-Identifier: MIT

package com.github.thomasvincent.jenkinsscripts.jobs

import com.cloudbees.groovy.cps.NonCPS

/**
 * Represents dependency graph for a single job.
 */
class JobDependencyGraph {
    String jobName
    Set<String> upstreamJobs = []
    Set<String> downstreamJobs = []

    JobDependencyGraph(String jobName) {
        this.jobName = jobName
    }

    @NonCPS
    boolean isOrphaned() {
        return upstreamJobs.isEmpty() && downstreamJobs.isEmpty()
    }
}
