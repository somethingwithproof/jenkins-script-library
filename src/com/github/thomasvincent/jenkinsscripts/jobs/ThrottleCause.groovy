// SPDX-FileCopyrightText: 2026 Thomas Vincent
// SPDX-License-Identifier: MIT
package com.github.thomasvincent.jenkinsscripts.jobs

import com.cloudbees.groovy.cps.NonCPS
import groovy.transform.CompileStatic
import hudson.model.queue.CauseOfBlockage

/** The reason that Jenkins shows for a build that waits because of a throttle. */
@CompileStatic
final class ThrottleCause extends CauseOfBlockage {

    private final String description

    ThrottleCause(String description) {
        this.description = description
    }

    @NonCPS
    @Override
    String getShortDescription() {
        return description
    }
}
