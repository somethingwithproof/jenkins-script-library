// SPDX-FileCopyrightText: 2026 Thomas Vincent
// SPDX-License-Identifier: MIT
package com.github.thomasvincent.jenkinsscripts.live

import spock.lang.Shared
import spock.lang.Specification

/**
 * Runs the script console checks in src/live-test/console on the controller and reports every
 * line they print as a test of its own.
 */
class ControllerChecksSpec extends Specification {

    // In this order: later checks use what earlier ones leave behind.
    private static final List<String> CHECKS = ['compile', 'cps-audit', 'library', 'scripts', 'steps']

    @Shared
    List<Map<String, Object>> results = []

    def setupSpec() {
        CHECKS.each { results.addAll(LiveJenkins.check(it)) }
    }

    def "#check: #title"() {
        expect:
        assert passed, detail

        where:
        result << results
        check = result.check
        title = result.title
        passed = result.passed
        detail = result.detail
    }

    def "every check reported something"() {
        expect:
        CHECKS.every { name -> results.any { it.check == name && it.passed } }
    }
}
