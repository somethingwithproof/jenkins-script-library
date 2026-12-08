// SPDX-FileCopyrightText: 2026 Thomas Vincent
// SPDX-License-Identifier: MIT
package com.github.thomasvincent.jenkinsscripts.live

import java.time.Duration
import spock.lang.Specification

/**
 * Restarts the controller in the middle of a pipeline that uses the library. Pipeline saves a
 * running build to disk and reloads it afterwards, which fails if a step left something
 * behind that cannot be saved.
 */
class PipelineResumeSpec extends Specification {

    def "a pipeline that uses the library steps resumes after a controller restart"() {
        given: "a build that has called the steps and is now waiting"
        LiveJenkins.startPipeline('resume', 'resume.jenkinsfile')
        Map<String, Object> waiting = LiveJenkins.awaitBuild('resume', Duration.ofMinutes(3)) {
            it.log.contains('READY FOR RESTART') || !it.building
        }
        assert waiting.building && waiting.log.contains('READY FOR RESTART'), waiting.log

        when:
        LiveJenkins.restart()
        Map<String, Object> build = LiveJenkins.awaitResult('resume', Duration.ofMinutes(5))

        then:
        assert build.result == 'SUCCESS', build.log
        build.log.contains('Resuming build')
        build.log.contains('AFTER RESTART')
    }
}
