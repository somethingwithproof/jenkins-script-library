// SPDX-FileCopyrightText: 2026 Thomas Vincent <thomasvincent@gmail.com>
// SPDX-License-Identifier: MIT

package com.github.thomasvincent.jenkinsscripts.credentials

import spock.lang.Specification

class CredentialComplianceReportSpec extends Specification {

    private static Map<String, Object> cred(String id, String type, long days, String strength, Integer uses) {
        Map<String, Object> c = [id: id, type: type, daysSinceRotation: days, strength: strength] as Map<String, Object>
        if (uses != null) {
            c.usage = [jobs: [], lastUsed: null, totalUses: uses]
        }
        return c
    }

    def "a fresh, used, medium-strength credential is compliant everywhere"() {
        when:
        Map<String, Object> result = CredentialComplianceReport.checkCompliance([cred('a', 'PASSWORD', 10L, 'MEDIUM', 3)])

        then:
        result.overall == 'COMPLIANT'
        result.sox == [compliant: true, violations: []]
        result.hipaa == [compliant: true, violations: []]
        result.pciDss == [compliant: true, violations: []]
    }

    def "each standard reports its own violations"() {
        given:
        List<Map<String, Object>> creds = [
            cred('old-pw', 'PASSWORD', 200L, 'MEDIUM', 1),
            cred('weak', 'SECRET', 5L, 'WEAK', 1),
            cred('default', 'SECRET', 5L, 'DEFAULT', null)
        ]

        when:
        Map<String, Object> result = CredentialComplianceReport.checkCompliance(creds)

        then:
        result.overall == 'NON_COMPLIANT'
        result.sox.violations == [
            "Credential 'old-pw' not rotated in 200 days",
            "Credential 'default' has no tracked usage"
        ]
        result.hipaa.violations == [
            "Password credential 'old-pw' not rotated in 200 days",
            "Credential 'weak' has weak security strength"
        ]
        result.pciDss.violations == [
            "Password credential 'old-pw' exceeds 90-day rotation requirement",
            "Credential 'weak' does not meet PCI-DSS strength requirements",
            "Credential 'default' does not meet PCI-DSS strength requirements"
        ]
    }

    def "summary counts and averages, and handles an empty list"() {
        expect:
        CredentialComplianceReport.summary([]) ==
            [totalCredentials: 0, needingRotation: 0, unusedCredentials: 0, weakCredentials: 0, averageAge: 0.0d]
        CredentialComplianceReport.summary([
            cred('a', 'PASSWORD', 100L, 'WEAK', 0),
            cred('b', 'SECRET', 20L, 'MEDIUM', 2)
        ]) == [totalCredentials: 2, needingRotation: 1, unusedCredentials: 1, weakCredentials: 1, averageAge: 60.0d]
    }

    def "recommendations list rotation, cleanup, compliance and security in order"() {
        given:
        List<Map<String, Object>> creds = [
            cred('old', 'PASSWORD', 400L, 'MEDIUM', 1),
            cred('idle', 'SECRET', 1L, 'WEAK', 0)
        ]
        Map<String, Object> compliance = CredentialComplianceReport.checkCompliance(creds)

        when:
        List<Map<String, Object>> recs = CredentialComplianceReport.recommendations(creds, compliance)

        then:
        recs*.type == ['ROTATION', 'CLEANUP', 'COMPLIANCE', 'SECURITY']
        recs[0].message.toString() == "1 credentials haven't been rotated in over 180 days"
        recs[0].credentialIds == ['old']
        recs[1].credentialIds == ['idle']
        recs[2].details.is(compliance)
        recs[3].credentialIds == ['idle']
    }

    def "no recommendations for a compliant, healthy set"() {
        given:
        List<Map<String, Object>> creds = [cred('ok', 'SECRET', 1L, 'STRONG', 4)]

        expect:
        CredentialComplianceReport.recommendations(creds, CredentialComplianceReport.checkCompliance(creds)) == []
    }
}
