// SPDX-FileCopyrightText: 2026 Thomas Vincent
// SPDX-License-Identifier: MIT
package com.github.thomasvincent.jenkinsscripts.live

import java.time.Duration
import spock.lang.Specification

/**
 * Installs Helm on the controller through HelmHelper and runs the binary. The controller
 * downloads the release from get.helm.sh, so this spec needs internet access.
 */
class HelmHelperSpec extends Specification {

    def "HelmHelper installs Helm and puts it on the PATH"() {
        when:
        LiveJenkins.startPipeline('helm', 'helm.jenkinsfile')
        Map<String, Object> build = LiveJenkins.awaitResult('helm', Duration.ofMinutes(5))

        then:
        assert build.result == 'SUCCESS', build.log
        build.log.contains('helm reports v')
    }
}
