// SPDX-FileCopyrightText: 2026 Thomas Vincent
// SPDX-License-Identifier: MIT
package com.github.thomasvincent.jenkinsscripts.credentials

import spock.lang.Specification

import java.time.Instant

class CredentialPolicySpec extends Specification {

    private static final Instant NOW = Instant.parse('2027-06-30T00:00:00Z')
    private static final String RECENT = '2027-06-20T00:00:00Z'
    private static final String OLD = '2027-01-01T00:00:00Z'

    def "rotated #rotated and used #used gives #result under #limits"() {
        when:
        Map check = CredentialPolicy.check([[id: 'a', type: 'SECRET', lastRotated: rotated, lastUsed: used]], limits, NOW)

        then:
        check.credentials[0].result == result
        check.credentials[0].reasons.size() == reasons
        check.passed == (result == 'pass')
        check.summary[result] == 1

        where:
        rotated | used   | limits                              || result    | reasons
        RECENT  | RECENT | [maxAgeDays: 90, maxUnusedDays: 90] || 'pass'    | 0
        OLD     | RECENT | [maxAgeDays: 90, maxUnusedDays: 90] || 'fail'    | 1
        RECENT  | OLD    | [maxAgeDays: 90, maxUnusedDays: 90] || 'fail'    | 1
        null    | RECENT | [maxAgeDays: 90]                    || 'unknown' | 1
        RECENT  | null   | [maxUnusedDays: 90]                 || 'unknown' | 1
        null    | OLD    | [maxAgeDays: 90, maxUnusedDays: 90] || 'fail'    | 2
        null    | RECENT | [maxUnusedDays: 90]                 || 'pass'    | 0
        RECENT  | null   | [maxAgeDays: '10']                  || 'pass'    | 0
        RECENT  | null   | [maxAgeDays: 9]                     || 'fail'    | 1
    }

    def "a check that found no credentials does not pass"() {
        expect:
        !CredentialPolicy.check([], [maxAgeDays: 90], NOW).passed
    }

    def "part of a day over the limit fails"() {
        when:
        Map check = CredentialPolicy.check([[id: 'a', lastUsed: '2027-06-19T23:00:00Z']], [maxUnusedDays: 10], NOW)

        then:
        check.credentials[0].reasons == ['Last recorded use was on 2027-06-19, more than 10 days ago']
    }

    def "limits #limits are refused"() {
        when:
        CredentialPolicy.check([], limits, NOW)

        then:
        thrown(IllegalArgumentException)

        where:
        limits << [[:], [maxAge: 90], [maxAgeDays: -1], [maxAgeDays: 'soon'], [maxUnusedDays: 1.5]]
    }
}
