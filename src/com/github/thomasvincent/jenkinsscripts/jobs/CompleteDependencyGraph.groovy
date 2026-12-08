// SPDX-FileCopyrightText: 2025-2026 Thomas Vincent <thomasvincent@gmail.com>
// SPDX-License-Identifier: MIT

package com.github.thomasvincent.jenkinsscripts.jobs

import com.cloudbees.groovy.cps.NonCPS
import java.util.regex.Pattern

/**
 * Represents a complete dependency graph for all jobs.
 */
class CompleteDependencyGraph {
    Map<String, JobDependencyGraph> jobGraphs = [:]

    @NonCPS
    void addJobGraph(JobDependencyGraph graph) {
        jobGraphs[graph.jobName] = graph
    }

    /**
     * Finds orphaned jobs (no upstream or downstream dependencies).
     *
     * @param excludePattern Optional regex pattern to exclude certain jobs
     * @return List of orphaned job names
     */
    @NonCPS
    List<String> findOrphanedJobs(String excludePattern = null) {
        Pattern pattern = excludePattern ? Pattern.compile(excludePattern) : null

        return jobGraphs.keySet().findAll { jobName ->
            JobDependencyGraph graph = jobGraphs[jobName]
            boolean orphaned = graph.isOrphaned()

            // Exclude jobs matching pattern
            if (pattern && pattern.matcher(jobName).matches()) {
                return false
            }

            return orphaned
        }.sort()
    }

    /**
     * Finds circular dependencies in the job graph.
     *
     * @return List of circular dependency chains
     */
    @NonCPS
    List<List<String>> findCircularDependencies() {
        List<List<String>> cycles = []

        // For each job, explore reachable cycles
        jobGraphs.keySet().each { String startJob ->
            findCycles(startJob, [], [:], new HashSet<String>(), cycles)
        }

        // Remove duplicates (same cycle can be detected from different starting points)
        return removeDuplicateCycles(cycles)
    }

    /**
     * Recursively finds cycles starting from a job.
     *
     * @param currentJob Current job being checked
     * @param path Current DFS stack
     * @param pathIndex Map from job name to its index in path for O(1) cycle detection
     * @param visited Set of already visited jobs for O(1) lookup
     * @param cycles List to store found cycles
     */
    @NonCPS
    private void findCycles(String currentJob, List<String> path, Map<String, Integer> pathIndex,
                            Set<String> visited, List<List<String>> cycles) {
        if (!jobGraphs.containsKey(currentJob)) {
            return
        }

        Integer index = pathIndex.get(currentJob)
        if (index != null) {
            // Copy slice without mutating path or appending a closing duplicate
            cycles.add(new ArrayList<>(path.subList(index, path.size())))
            return
        }

        if (!visited.add(currentJob)) {
            return
        }

        pathIndex.put(currentJob, path.size())
        path.add(currentJob)

        JobDependencyGraph graph = jobGraphs[currentJob]
        graph.downstreamJobs.each { String downstream ->
            findCycles(downstream, path, pathIndex, visited, cycles)
        }

        path.remove(path.size() - 1)
        pathIndex.remove(currentJob)
    }

    /**
     * Removes duplicate cycles from the list by rotating each cycle to start at its lexicographically smallest job.
     *
     * @param cycles List of cycles to deduplicate
     * @return Deduplicated list of cycles
     */
    @NonCPS
    private List<List<String>> removeDuplicateCycles(List<List<String>> cycles) {
        Map<String, List<String>> canonicalCycles = new LinkedHashMap<>()

        cycles.each { List<String> cycle ->
            if (!cycle) {
                return
            }
            int size = cycle.size()
            int minIndex = 0
            for (int i = 1; i < size; i++) {
                if (cycle[i] < cycle[minIndex]) {
                    minIndex = i
                }
            }

            List<String> normalizedCycle = new ArrayList<>(size)
            for (int i = 0; i < size; i++) {
                normalizedCycle.add(cycle[(minIndex + i) % size])
            }

            String key = normalizedCycle.join("\u0000")
            canonicalCycles[key] = normalizedCycle
        }

        return new ArrayList<>(canonicalCycles.values())
    }

    /**
     * Generates a DOT format representation of the graph.
     *
     * @return String in DOT format
     */
    @NonCPS
    String toDotFormat() {
        StringBuilder dot = new StringBuilder()
        dot.append("digraph JobDependencies {\n")

        // Add job nodes
        jobGraphs.keySet().each { jobName ->
            String escapedName = jobName.replaceAll('"', '\\\\"')
            dot.append("  \"${escapedName}\";\n")
        }

        // Add dependencies
        jobGraphs.each { jobName, graph ->
            String escapedName = jobName.replaceAll('"', '\\\\"')

            graph.downstreamJobs.each { downstream ->
                String escapedDownstream = downstream.replaceAll('"', '\\\\"')
                dot.append("  \"${escapedName}\" -> \"${escapedDownstream}\";\n")
            }
        }

        dot.append("}\n")
        return dot.toString()
    }
}
