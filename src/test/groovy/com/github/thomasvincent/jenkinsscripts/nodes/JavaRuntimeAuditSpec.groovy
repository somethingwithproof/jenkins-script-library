// SPDX-FileCopyrightText: 2026 Thomas Vincent
// SPDX-License-Identifier: MIT
package com.github.thomasvincent.jenkinsscripts.nodes

import hudson.model.Computer
import java.time.LocalDate
import jenkins.model.Jenkins
import spock.lang.Specification

class JavaRuntimeAuditSpec extends Specification {

    def "Java #version on #asOf is #status"() {
        when:
        def result = JavaRuntimeAudit.assess(version, LocalDate.parse(asOf), warnDays)

        then:
        result.major == major
        result.status == status
        result.daysLeft == daysLeft

        where:
        version     | asOf         | warnDays || major | status        | daysLeft
        '21.0.9'    | '2027-09-29' | 0        || 21    | 'supported'   | 1
        '21.0.9'    | '2027-09-30' | 0        || 21    | 'expiring'    | 0
        '21.0.9'    | '2027-10-01' | 0        || 21    | 'unsupported' | -1
        '21.0.9'    | '2026-12-27' | 276      || 21    | 'supported'   | 277
        '21.0.9'    | '2026-12-27' | 277      || 21    | 'expiring'    | 277
        '25-ea'     | '2026-12-27' | 365      || 25    | 'supported'   | 1008
        '17.0.18'   | '2026-12-27' | 365      || 17    | 'unsupported' | -271
        '1.8.0_392' | '2022-08-31' | 0        || 8     | 'expiring'    | 0
        '19.0.2'    | '2026-12-27' | 365      || 19    | 'unsupported' | null
        '26.0.2'    | '2026-12-27' | 365      || 26    | 'untested'    | null
        null        | '2026-12-27' | 365      || null  | 'unknown'     | null
        'N/A'       | '2026-12-27' | 365      || null  | 'unknown'     | null
    }

    def "reports the controller and each agent, and does not call offline agents"() {
        given:
        def old = Stub(Computer) {
            getName() >> 'old'
            isOffline() >> false
            getSystemProperties() >> ['java.version': '17.0.18']
        }
        def lost = Stub(Computer) {
            getName() >> 'lost'
            isOffline() >> false
            getSystemProperties() >> { throw new IOException('channel closed') }
        }
        def offline = Mock(Computer) {
            getName() >> 'asleep'
            isOffline() >> true
        }
        def controller = Mock(Jenkins)
        controller.getComputers() >> ([old, offline, lost] as Computer[])

        when:
        def report = JavaRuntimeAudit.inspect(controller, [asOf: '2026-12-27'])

        then:
        1 * controller.checkPermission(Jenkins.SYSTEM_READ)
        0 * offline.getSystemProperties()
        report.runtimes*.node == ['(controller)', 'asleep', 'lost', 'old']
        report.runtimes[0].version == System.getProperty('java.version')
        report.runtimes[1..3]*.status == ['unknown', 'unknown', 'unsupported']
        report.counts.unknown == 2
        report.actionRequired
    }

    def "rejects a negative warning period"() {
        when:
        JavaRuntimeAudit.inspect(Mock(Jenkins), [warnDays: -1])

        then:
        thrown(IllegalArgumentException)
    }
}
