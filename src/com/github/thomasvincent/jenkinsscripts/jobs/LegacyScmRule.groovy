// SPDX-FileCopyrightText: 2025-2026 Thomas Vincent <thomasvincent@gmail.com>
// SPDX-License-Identifier: MIT

package com.github.thomasvincent.jenkinsscripts.jobs

import com.cloudbees.groovy.cps.NonCPS
import hudson.model.Job

/**
 * Rule for legacy SCM usage.
 */
class LegacyScmRule extends BaseAuditRule {
    /**
     * {@inheritDoc}
     */
    @NonCPS
    @Override
    String getName() {
        return "Legacy SCM"
    }

    /**
     * {@inheritDoc}
     */
    @NonCPS
    @Override
    String getCategory() {
        return "Deprecated Features"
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
    List<ConfigIssue> check(Job job, String jobXml) {
        List<ConfigIssue> issues = []

        // Check for legacy SCM
        if (jobXml.contains("<hudson.scm.SubversionSCM") ||
            jobXml.contains("<hudson.scm.CVSSCM")) {

            issues.add(createIssue(
                job,
                "Job uses legacy SCM (Subversion/CVS)",
                "Migrate to Git for improved features and performance"
            ))
        }

        return issues
    }
}
