// SPDX-FileCopyrightText: 2025-2026 Thomas Vincent <thomasvincent@gmail.com>
// SPDX-License-Identifier: MIT

package com.github.thomasvincent.jenkinsscripts.scripts.securityscan

/**
 * CIS, OWASP Top 10 and NIST SP 800-53 reports for SecurityVulnerabilityScan findings.
 *
 * Maps finding IDs to controls and counts the controls with findings. Works on the finding
 * maps alone, so it needs no Jenkins controller.
 */
class SecurityComplianceReports {

    /**
     * Generates a compliance report based on findings.
     *
     * @param findings List of finding maps
     * @param standards List of compliance standards to check against
     * @return Map with compliance information
     */
    static def generateComplianceReport(List findings, List<String> standards) {
        def result = [:]

        if ('cis' in standards) {
            result.cis = generateCISComplianceReport(findings)
        }

        if ('owasp' in standards) {
            result.owasp = generateOWASPComplianceReport(findings)
        }

        if ('nist' in standards) {
            result.nist = generateNISTComplianceReport(findings)
        }

        return result
    }

    /**
     * Generates a CIS compliance report.
     *
     * @param findings List of finding maps
     * @return Map with CIS compliance information
     */
    static def generateCISComplianceReport(List findings) {
        // Simplified CIS mapping - in a real implementation, this would map to actual CIS benchmarks
        def cisMapping = [
            "PLUGIN-001": "1.2 - Ensure security patches are applied",
            "PLUGIN-002": "1.2 - Ensure security patches are applied",
            "PLUGIN-003": "1.1 - Establish secure configurations",
            "PLUGIN-004": "1.2 - Ensure security patches are applied",
            "CRED-001": "16.4 - Encrypt sensitive data in transit",
            "CRED-002": "16.5 - Protect sensitive data at rest",
            "CRED-003": "16.5 - Protect sensitive data at rest",
            "PERM-001": "4.8 - Separate accounts based on duties",
            "PERM-002": "4.3 - Ensure individuals requiring admin privileges use separate accounts",
            "PERM-003": "4.3 - Ensure individuals requiring admin privileges use separate accounts",
            "PERM-004": "4.13 - Monitor attempts to access deactivated accounts",
            "PERM-005": "4.1 - Maintain inventory of admin accounts",
            "SCRIPT-001": "5.1 - Establish secure configurations for infrastructure",
            "SCRIPT-002": "5.1 - Establish secure configurations for infrastructure",
            "SCRIPT-003": "18.9 - Sanitize code to protect against injection flaws",
            "SCRIPT-004": "18.9 - Sanitize code to protect against injection flaws",
            "AGENT-001": "9.2 - Ensure only approved ports are used",
            "AGENT-002": "9.2 - Ensure only approved ports are used",
            "AGENT-003": "9.1 - Associate ports with services",
            "JVM-001": "2.2 - Ensure software is supported by vendor",
            "JVM-002": "2.2 - Ensure software is supported by vendor",
            "JVM-003": "9.2 - Ensure only approved ports are used",
            "CONFIG-001": "18.5 - Use security features built into systems",
            "CONFIG-002": "18.5 - Use security features built into systems",
            "CONFIG-003": "14.4 - Encrypt data in transit",
            "CONFIG-004": "18.5 - Use security features built into systems",
            "CONFIG-005": "16.5 - Protect sensitive data at rest",
            "CONFIG-006": "14.4 - Encrypt data in transit"
        ]

        // Count findings by CIS control
        def controlFindings = [:]

        findings.each { finding ->
            def control = cisMapping[finding.id]
            if (control) {
                if (!controlFindings[control]) {
                    controlFindings[control] = []
                }
                controlFindings[control] << finding
            }
        }

        // Calculate compliance percentage. toSet() copies: unique() would mutate the map's values() view,
        // which is unmodifiable and throws UnsupportedOperationException.
        def totalControls = cisMapping.values().toSet().size()
        def nonCompliantControls = controlFindings.keySet().size()
        def compliancePercentage = totalControls > 0 ? ((totalControls - nonCompliantControls) / totalControls) * 100 : 100

        return [
            framework: "CIS Controls",
            version: "8.0",
            compliancePercentage: compliancePercentage,
            compliantControls: totalControls - nonCompliantControls,
            totalControls: totalControls,
            nonCompliantControls: controlFindings.collect { control, ctrlFindings ->
                [
                    control: control,
                    findings: ctrlFindings.collect { it.id }
                ]
            }
        ]
    }

    /**
     * Generates an OWASP compliance report.
     *
     * @param findings List of finding maps
     * @return Map with OWASP compliance information
     */
    static def generateOWASPComplianceReport(List findings) {
        // Simplified OWASP Top 10 mapping
        def owaspMapping = [
            "PLUGIN-001": "A6:2017-Security Misconfiguration",
            "PLUGIN-002": "A9:2017-Using Components with Known Vulnerabilities",
            "PLUGIN-003": "A6:2017-Security Misconfiguration",
            "PLUGIN-004": "A9:2017-Using Components with Known Vulnerabilities",
            "CRED-001": "A6:2017-Security Misconfiguration",
            "CRED-002": "A3:2017-Sensitive Data Exposure",
            "CRED-003": "A3:2017-Sensitive Data Exposure",
            "PERM-001": "A5:2017-Broken Access Control",
            "PERM-002": "A5:2017-Broken Access Control",
            "PERM-003": "A5:2017-Broken Access Control",
            "PERM-004": "A2:2017-Broken Authentication",
            "PERM-005": "A5:2017-Broken Access Control",
            "SCRIPT-001": "A8:2017-Insecure Deserialization",
            "SCRIPT-002": "A8:2017-Insecure Deserialization",
            "SCRIPT-003": "A1:2017-Injection",
            "SCRIPT-004": "A1:2017-Injection",
            "AGENT-001": "A6:2017-Security Misconfiguration",
            "AGENT-002": "A6:2017-Security Misconfiguration",
            "AGENT-003": "A5:2017-Broken Access Control",
            "JVM-001": "A9:2017-Using Components with Known Vulnerabilities",
            "JVM-002": "A9:2017-Using Components with Known Vulnerabilities",
            "JVM-003": "A6:2017-Security Misconfiguration",
            "CONFIG-001": "A5:2017-Broken Access Control",
            "CONFIG-002": "A6:2017-Security Misconfiguration",
            "CONFIG-003": "A3:2017-Sensitive Data Exposure",
            "CONFIG-004": "A5:2017-Broken Access Control",
            "CONFIG-005": "A3:2017-Sensitive Data Exposure",
            "CONFIG-006": "A3:2017-Sensitive Data Exposure"
        ]

        // Count findings by OWASP category
        def categoryFindings = [:]

        findings.each { finding ->
            def category = owaspMapping[finding.id]
            if (category) {
                if (!categoryFindings[category]) {
                    categoryFindings[category] = []
                }
                categoryFindings[category] << finding
            }
        }

        // Total OWASP Top 10 categories
        def owaspCategories = [
            "A1:2017-Injection",
            "A2:2017-Broken Authentication",
            "A3:2017-Sensitive Data Exposure",
            "A4:2017-XML External Entities (XXE)",
            "A5:2017-Broken Access Control",
            "A6:2017-Security Misconfiguration",
            "A7:2017-Cross-Site Scripting (XSS)",
            "A8:2017-Insecure Deserialization",
            "A9:2017-Using Components with Known Vulnerabilities",
            "A10:2017-Insufficient Logging & Monitoring"
        ]

        // Calculate compliance percentage
        def totalCategories = owaspCategories.size()
        def nonCompliantCategories = categoryFindings.keySet().size()
        def compliancePercentage = ((totalCategories - nonCompliantCategories) / totalCategories) * 100

        def nonCompliantEntries = categoryFindings.collect { category, catFindings ->
            [
                control: category,
                category: category,
                findingsCount: catFindings.size(),
                findings: catFindings.collect { it.id }
            ]
        }

        return [
            framework: "OWASP Top 10",
            version: "2017",
            compliancePercentage: compliancePercentage,
            compliantControls: totalCategories - nonCompliantCategories,
            totalControls: totalCategories,
            nonCompliantControls: nonCompliantEntries,
            compliantCategories: totalCategories - nonCompliantCategories,
            totalCategories: totalCategories,
            nonCompliantCategories: nonCompliantEntries
        ]
    }

    /**
     * Generates a NIST compliance report.
     *
     * @param findings List of finding maps
     * @return Map with NIST compliance information
     */
    static def generateNISTComplianceReport(List findings) {
        // Simplified NIST mapping
        def nistMapping = [
            "PLUGIN-001": "SI-2",
            "PLUGIN-002": "SI-2",
            "PLUGIN-003": "SI-3",
            "PLUGIN-004": "SI-2",
            "CRED-001": "IA-5",
            "CRED-002": "AC-3",
            "CRED-003": "SC-28",
            "PERM-001": "AC-2",
            "PERM-002": "AC-6",
            "PERM-003": "AC-6",
            "PERM-004": "IA-5",
            "PERM-005": "AC-6",
            "SCRIPT-001": "SI-3",
            "SCRIPT-002": "SI-3",
            "SCRIPT-003": "SA-11",
            "SCRIPT-004": "SA-11",
            "AGENT-001": "CM-6",
            "AGENT-002": "CM-6",
            "AGENT-003": "AC-3",
            "JVM-001": "SI-2",
            "JVM-002": "SI-2",
            "JVM-003": "CM-7",
            "CONFIG-001": "SC-23",
            "CONFIG-002": "CM-6",
            "CONFIG-003": "SC-8",
            "CONFIG-004": "SC-23",
            "CONFIG-005": "SC-28",
            "CONFIG-006": "SC-8"
        ]

        // Count findings by NIST control
        def controlFindings = [:]

        findings.each { finding ->
            def control = nistMapping[finding.id]
            if (control) {
                if (!controlFindings[control]) {
                    controlFindings[control] = []
                }
                controlFindings[control] << finding
            }
        }

        // Calculate compliance percentage (simplified)
        def totalControls = nistMapping.values().toSet().size()
        def nonCompliantControls = controlFindings.keySet().size()
        def compliancePercentage = ((totalControls - nonCompliantControls) / totalControls) * 100

        return [
            framework: "NIST SP 800-53",
            version: "Rev. 5",
            compliancePercentage: compliancePercentage,
            compliantControls: totalControls - nonCompliantControls,
            totalControls: totalControls,
            nonCompliantControls: controlFindings.collect { control, ctrlFindings ->
                [
                    control: control,
                    findingsCount: ctrlFindings.size(),
                    findings: ctrlFindings.collect { it.id }
                ]
            }
        ]
    }
}
