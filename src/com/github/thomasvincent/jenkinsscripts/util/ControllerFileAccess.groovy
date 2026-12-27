// SPDX-FileCopyrightText: 2026 Thomas Vincent
// SPDX-License-Identifier: MIT
package com.github.thomasvincent.jenkinsscripts.util

import com.cloudbees.groovy.cps.NonCPS
import groovy.transform.CompileStatic
import hudson.security.ACL
import jenkins.model.Jenkins
import jenkins.util.SystemProperties

/**
 * Decides who may use the code that reads or writes controller files or whole job configurations.
 *
 * Builds normally run as the system user, who passes every permission check whoever wrote the job.
 * The system user is therefore refused, unless an administrator starts Jenkins with the property
 * {@link #BUILD_OPT_IN} set to true.
 */
@CompileStatic
final class ControllerFileAccess {

    /** Java system property that lets builds use this code. It opens it to every job author. */
    static final String BUILD_OPT_IN = 'com.github.thomasvincent.jenkinsscripts.allowControllerFilesInBuilds'

    private ControllerFileAccess() {
    }

    /** Asks the running controller, not an instance that the caller passes in. */
    @NonCPS
    static void require() {
        Jenkins.get().checkPermission(Jenkins.ADMINISTER)
        if (ACL.SYSTEM2 == Jenkins.authentication2 && !SystemProperties.getBoolean(BUILD_OPT_IN)) {
            throw new SecurityException('Builds cannot use controller files or job configurations. Use the script ' +
                "console, or have an administrator set the system property ${BUILD_OPT_IN}")
        }
    }

    /** Opens a path on the controller for a caller who may use it. */
    @NonCPS
    static File file(Object path) {
        require()
        return new File(path as String)
    }
}
