// SPDX-FileCopyrightText: 2026 Thomas Vincent <thomasvincent@gmail.com>
// SPDX-License-Identifier: MIT

package com.github.thomasvincent.jenkinsscripts.credentials

import spock.lang.Specification
import spock.lang.Unroll

import java.time.Instant
import java.time.temporal.ChronoUnit

class RotationPolicySpec extends Specification {

    private static final Instant NOW = Instant.parse('2026-06-01T00:00:00Z')

    private static String daysAgo(long days) {
        return NOW.minus(days, ChronoUnit.DAYS).toString()
    }

    def "defaults cover each credential type and accept numeric or text overrides"() {
        expect:
        RotationPolicy.mergeWithDefaults(null) ==
            [PASSWORD: 90, API_KEY: 180, SSH_KEY: 365, SECRET: 180, CERTIFICATE: 365, OTHER: 180]
        RotationPolicy.mergeWithDefaults([PASSWORD: 30, SECRET: '45', OTHER: null]).subMap(['PASSWORD', 'SECRET', 'OTHER']) ==
            [PASSWORD: 30, SECRET: 45, OTHER: 180]
    }

    def "a non-numeric override is rejected"() {
        when:
        RotationPolicy.mergeWithDefaults([PASSWORD: 'soon'])

        then:
        thrown(NumberFormatException)
    }

    @Unroll
    def "daysSinceRotation prefers lastRotated, then created, else 999"() {
        expect:
        RotationPolicy.daysSinceRotation(lastRotated, created, NOW) == expected

        where:
        lastRotated  | created      | expected
        daysAgo(10)  | daysAgo(50)  | 10L
        null         | daysAgo(50)  | 50L
        null         | null         | 999L
    }

    @Unroll
    def "isDue for #type rotated #age days ago is #due"() {
        given:
        Map<String, Integer> policy = RotationPolicy.mergeWithDefaults([:])

        expect:
        RotationPolicy.isDue(type, daysAgo(age), daysAgo(1000), policy, NOW) == due

        where:
        type       | age  | due
        'PASSWORD' | 89   | false
        'PASSWORD' | 90   | true
        'SSH_KEY'  | 364  | false
        'UNKNOWN'  | 365  | true
        'UNKNOWN'  | 364  | false
    }

    def "isDue falls back to the creation date"() {
        expect:
        RotationPolicy.isDue('PASSWORD', null, daysAgo(91), [PASSWORD: 90], NOW)
    }

    def "rotationReason explains the age and policy"() {
        expect:
        RotationPolicy.rotationReason('PASSWORD', daysAgo(120), null, [PASSWORD: 90], NOW) ==
            'Last rotated 120 days ago (policy: 90 days)'
        RotationPolicy.rotationReason('OTHER', null, daysAgo(3), [:], NOW) ==
            'Last rotated 3 days ago (policy: 365 days)'
        RotationPolicy.rotationReason('PASSWORD', null, null, [:], NOW) == 'No rotation history found'
    }

    def "strength is strong for keys and certificates and medium otherwise"() {
        expect:
        RotationPolicy.strengthForType('SSH_KEY') == 'STRONG'
        RotationPolicy.strengthForType('CERTIFICATE') == 'STRONG'
        RotationPolicy.strengthForType('PASSWORD') == 'MEDIUM'
        RotationPolicy.strengthForType('OTHER') == 'MEDIUM'
    }
}
