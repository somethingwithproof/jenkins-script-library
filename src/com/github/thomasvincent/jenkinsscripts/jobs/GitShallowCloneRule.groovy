// SPDX-FileCopyrightText: 2025-2026 Thomas Vincent <thomasvincent@gmail.com>
// SPDX-License-Identifier: MIT

package com.github.thomasvincent.jenkinsscripts.jobs

import com.cloudbees.groovy.cps.NonCPS
import hudson.model.Job
import hudson.plugins.git.GitSCM
import hudson.plugins.git.extensions.GitSCMExtension
import hudson.plugins.git.extensions.impl.CloneOption
import hudson.scm.SCM
import java.util.logging.Logger

/**
 * Rule for Git shallow clone usage.
 */
class GitShallowCloneRule extends BaseAuditRule {
    /**
     * {@inheritDoc}
     */
    @NonCPS
    @Override
    String getName() {
        return "Git Shallow Clone"
    }

    /**
     * {@inheritDoc}
     */
    @NonCPS
    @Override
    String getCategory() {
        return "Best Practices"
    }

    /**
     * {@inheritDoc}
     */
    @NonCPS
    @Override
    IssueSeverity getSeverity() {
        return IssueSeverity.LOW
    }

    /**
     * {@inheritDoc}
     */
    @NonCPS
    @Override
    boolean isAutoFixable() {
        return true
    }

    /**
     * {@inheritDoc}
     */
    @NonCPS
    @Override
    List<ConfigIssue> check(Job job, String jobXml) {
        List<ConfigIssue> issues = []

        // Check if job uses Git but not shallow clone
        if (jobXml.contains("<hudson.plugins.git.GitSCM") &&
            !jobXml.contains("<shallow>true</shallow>")) {

            issues.add(createIssue(
                job,
                "Git SCM is not using shallow clone",
                "Enable shallow clone to improve performance for large repositories"
            ))
        }

        return issues
    }

    /**
     * {@inheritDoc}
     */
    @NonCPS
    @Override
    boolean fix(Job job) {
        boolean fixed = false

        try {
            // Find Git SCM
            SCM scm = null
            if (job.hasProperty("scm")) {
                scm = job.getProperty("scm")
            }

            if (scm instanceof GitSCM) {
                GitSCM gitScm = (GitSCM) scm

                // Check if shallow clone is already configured
                boolean hasShallowClone = false
                for (GitSCMExtension extension : gitScm.extensions) {
                    if (extension instanceof CloneOption && ((CloneOption) extension).shallow) {
                        hasShallowClone = true
                        break
                    }
                }

                // Add shallow clone if not present and persist configuration
                if (!hasShallowClone) {
                    CloneOption cloneOption = new CloneOption(true, false, null, null)
                    gitScm.extensions.add(cloneOption)
                    job.save()
                    fixed = true
                }
            }
        } catch (Exception e) {
            // Log error and return false
            Logger.getLogger(GitShallowCloneRule.class.getName())
                  .warning("Failed to fix Git shallow clone: ${e.message}")
        }

        return fixed
    }
}
