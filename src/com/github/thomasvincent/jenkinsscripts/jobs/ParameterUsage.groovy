// SPDX-FileCopyrightText: 2025-2026 Thomas Vincent <thomasvincent@gmail.com>
// SPDX-License-Identifier: MIT

package com.github.thomasvincent.jenkinsscripts.jobs

import com.cloudbees.groovy.cps.NonCPS

/**
 * Usage statistics for a parameter.
 */
class ParameterUsage {
    String name
    String primaryType
    Set<String> jobs = []
    Set<String> types = []
    Set<String> defaultValues = []
    Set<String> choices = []

    ParameterUsage(String name, String primaryType) {
        this.name = name
        this.primaryType = primaryType
        this.types.add(primaryType)
    }

    /**
     * Adds a job to the usage statistics.
     *
     * @param jobName Name of job using this parameter
     */
    @NonCPS
    void addJob(String jobName) {
        jobs.add(jobName)
    }

    /**
     * Adds a type to the usage statistics.
     *
     * @param type Type of the parameter
     */
    @NonCPS
    void addType(String type) {
        types.add(type)
    }

    /**
     * Adds a default value to the usage statistics.
     *
     * @param value Default value
     */
    @NonCPS
    void addDefaultValue(String value) {
        defaultValues.add(value)
    }

    /**
     * Adds choices to the usage statistics.
     *
     * @param newChoices Choices for the parameter
     */
    @NonCPS
    void addChoices(List<String> newChoices) {
        if (newChoices) {
            choices.addAll(newChoices)
        }
    }

    /**
     * Gets the number of jobs using this parameter.
     *
     * @return Job count
     */
    @NonCPS
    int getJobCount() {
        return jobs.size()
    }

    /**
     * Checks if the parameter has multiple types.
     *
     * @return true if multiple types exist
     */
    @NonCPS
    boolean hasMultipleTypes() {
        return types.size() > 1
    }

    /**
     * Checks if the parameter has multiple default values.
     *
     * @return true if multiple default values exist
     */
    @NonCPS
    boolean hasMultipleDefaultValues() {
        return defaultValues.size() > 1
    }
}
