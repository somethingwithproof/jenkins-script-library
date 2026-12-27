// SPDX-FileCopyrightText: 2026 Thomas Vincent
// SPDX-License-Identifier: MIT
package com.github.thomasvincent.jenkinsscripts.credentials

import com.cloudbees.groovy.cps.NonCPS
import groovy.transform.CompileStatic
import hudson.security.ACL
import jenkins.model.Jenkins
import jenkins.util.SystemProperties

/**
 * Decides who may use the credential tools beyond the plain list.
 *
 * Builds normally run as the system user, who passes every permission check whoever wrote the job.
 * The system user is therefore refused, unless an administrator starts Jenkins with the property
 * {@link #BUILD_OPT_IN} set to true.
 */
@CompileStatic
final class CredentialGuard {

    /** Java system property that lets builds use the tools. It opens them to every job author. */
    static final String BUILD_OPT_IN = 'com.github.thomasvincent.jenkinsscripts.credentials.allowInBuilds'

    private CredentialGuard() {
    }

    @NonCPS
    static void requireAdministrator() {
        Jenkins.get().checkPermission(Jenkins.ADMINISTER)
        if (runsAsSystem() && !SystemProperties.getBoolean(BUILD_OPT_IN)) {
            throw new SecurityException('Builds cannot use this credential tool. Run it in the script console, ' +
                "or have an administrator set the system property ${BUILD_OPT_IN}")
        }
    }

    @NonCPS
    static boolean runsAsSystem() {
        return ACL.SYSTEM2 == Jenkins.authentication2
    }
}
