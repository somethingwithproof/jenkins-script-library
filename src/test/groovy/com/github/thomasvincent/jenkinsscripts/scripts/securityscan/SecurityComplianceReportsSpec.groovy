// SPDX-FileCopyrightText: 2026 Thomas Vincent <thomasvincent@gmail.com>
// SPDX-License-Identifier: MIT

package com.github.thomasvincent.jenkinsscripts.scripts.securityscan

import spock.lang.Specification

class SecurityComplianceReportsSpec extends Specification {

    private static Map finding(String id) {
        return [id: id, severity: 'high', area: 'test']
    }

    def "OWASP report with no findings is fully compliant"() {
        when:
        Map report = SecurityComplianceReports.generateOWASPComplianceReport([])

        then:
        report.framework == 'OWASP Top 10'
        report.version == '2017'
        report.compliancePercentage == 100
        report.compliantControls == 10
        report.totalControls == 10
        report.nonCompliantControls == []
        report.compliantCategories == 10
        report.totalCategories == 10
        report.nonCompliantCategories == []
    }

    def "OWASP report groups findings by category in first-seen order"() {
        when:
        Map report = SecurityComplianceReports.generateOWASPComplianceReport([
            finding('SCRIPT-003'), finding('CRED-002'), finding('SCRIPT-004'), finding('UNMAPPED-1'), finding('CONFIG-005')
        ])

        then:
        report.compliantControls == 8
        report.compliancePercentage == 80
        report.nonCompliantControls == [
            [control: 'A1:2017-Injection', category: 'A1:2017-Injection', findingsCount: 2,
             findings: ['SCRIPT-003', 'SCRIPT-004']],
            [control: 'A3:2017-Sensitive Data Exposure', category: 'A3:2017-Sensitive Data Exposure', findingsCount: 2,
             findings: ['CRED-002', 'CONFIG-005']]
        ]
        report.nonCompliantCategories == report.nonCompliantControls
    }

    def "generateComplianceReport only includes requested standards it knows"() {
        expect:
        SecurityComplianceReports.generateComplianceReport([finding('PERM-001')], []) == [:]
        SecurityComplianceReports.generateComplianceReport([finding('PERM-001')], ['pci']) == [:]
        SecurityComplianceReports.generateComplianceReport([finding('PERM-001')], ['owasp']).keySet() == ['owasp'] as Set
    }

    def "CIS report with no findings is fully compliant instead of throwing"() {
        when:
        Map report = SecurityComplianceReports.generateCISComplianceReport([])

        then:
        report.framework == 'CIS Controls'
        report.compliancePercentage == 100
        report.compliantControls == report.totalControls
        report.totalControls > 0
        report.nonCompliantControls == []
    }

    def "CIS report counts distinct controls once when several finding ids share a control"() {
        when:
        Map report = SecurityComplianceReports.generateCISComplianceReport([
            finding('PLUGIN-001'), finding('PLUGIN-002'), finding('UNMAPPED-1')
        ])

        then:
        report.nonCompliantControls == [
            [control: '1.2 - Ensure security patches are applied', findings: ['PLUGIN-001', 'PLUGIN-002']]
        ]
        report.compliantControls == report.totalControls - 1
    }

    def "NIST report with no findings is fully compliant instead of throwing"() {
        when:
        Map report = SecurityComplianceReports.generateNISTComplianceReport([])

        then:
        report.framework == 'NIST SP 800-53'
        report.compliancePercentage == 100
        report.compliantControls == report.totalControls
        report.totalControls > 0
        report.nonCompliantControls == []
    }

    def "NIST report counts distinct controls once when several finding ids share a control"() {
        when:
        Map report = SecurityComplianceReports.generateNISTComplianceReport([
            finding('PLUGIN-001'), finding('JVM-001')
        ])

        then:
        report.nonCompliantControls == [[control: 'SI-2', findingsCount: 2, findings: ['PLUGIN-001', 'JVM-001']]]
        report.compliantControls == report.totalControls - 1
    }

    def "generateComplianceReport handles cis and nist together"() {
        expect:
        SecurityComplianceReports.generateComplianceReport([finding('PERM-001')], ['cis', 'owasp', 'nist']).keySet() ==
            ['cis', 'owasp', 'nist'] as Set
    }
}
