// SPDX-FileCopyrightText: 2025-2026 Thomas Vincent <thomasvincent@gmail.com>
// SPDX-License-Identifier: MIT

package com.github.thomasvincent.jenkinsscripts.credentials

import com.cloudbees.groovy.cps.NonCPS
import groovy.transform.CompileStatic

/**
 * Summary, compliance checks and recommendations for {@link CredentialRotationManager}.
 *
 * Works on the per-credential analysis maps the manager builds ({@code id}, {@code type},
 * {@code daysSinceRotation}, {@code strength} and optional {@code usage}), so it needs no
 * Jenkins controller and never sees a secret value.
 */
@CompileStatic
final class CredentialComplianceReport {

    private CredentialComplianceReport() {
    }

    /**
     * Checks SOX, HIPAA and PCI-DSS rules and reports an overall verdict.
     */
    @NonCPS
    static Map<String, Object> checkCompliance(List<Map<String, Object>> credentialAnalysis) {
        Map<String, Object> sox = checkSOXCompliance(credentialAnalysis)
        Map<String, Object> hipaa = checkHIPAACompliance(credentialAnalysis)
        Map<String, Object> pciDss = checkPCIDSSCompliance(credentialAnalysis)

        boolean allCompliant = (sox.compliant as boolean) && (hipaa.compliant as boolean) && (pciDss.compliant as boolean)
        return [
            sox: sox,
            hipaa: hipaa,
            pciDss: pciDss,
            overall: allCompliant ? 'COMPLIANT' : 'NON_COMPLIANT'
        ] as Map<String, Object>
    }

    /**
     * SOX: rotated within 180 days and some tracked usage.
     */
    @NonCPS
    static Map<String, Object> checkSOXCompliance(List<Map<String, Object>> credentialAnalysis) {
        List<String> violations = []

        credentialAnalysis.each { Map<String, Object> cred ->
            long days = ((Number) cred.daysSinceRotation).longValue()
            if (days > 180L) {
                violations.add("Credential '${cred.id}' not rotated in ${days} days".toString())
            }

            Map<String, Object> credUsage = (Map<String, Object>) cred.usage
            int totalUses = credUsage ? ((Number) (credUsage.totalUses ?: 0)).intValue() : 0
            if (totalUses == 0) {
                violations.add("Credential '${cred.id}' has no tracked usage".toString())
            }
        }

        return [
            compliant: violations.isEmpty(),
            violations: violations
        ] as Map<String, Object>
    }

    /**
     * HIPAA: passwords rotated within 90 days, no weak credentials.
     */
    @NonCPS
    static Map<String, Object> checkHIPAACompliance(List<Map<String, Object>> credentialAnalysis) {
        List<String> violations = []

        credentialAnalysis.each { Map<String, Object> cred ->
            long days = ((Number) cred.daysSinceRotation).longValue()
            if (cred.type == 'PASSWORD' && days > 90L) {
                violations.add("Password credential '${cred.id}' not rotated in ${days} days".toString())
            }

            if (cred.strength == 'WEAK') {
                violations.add("Credential '${cred.id}' has weak security strength".toString())
            }
        }

        return [
            compliant: violations.isEmpty(),
            violations: violations
        ] as Map<String, Object>
    }

    /**
     * PCI-DSS: passwords rotated within 90 days, no weak or default credentials.
     */
    @NonCPS
    static Map<String, Object> checkPCIDSSCompliance(List<Map<String, Object>> credentialAnalysis) {
        List<String> violations = []

        credentialAnalysis.each { Map<String, Object> cred ->
            long days = ((Number) cred.daysSinceRotation).longValue()
            if (cred.type == 'PASSWORD' && days > 90L) {
                violations.add("Password credential '${cred.id}' exceeds 90-day rotation requirement".toString())
            }

            if (cred.strength in ['WEAK', 'DEFAULT']) {
                violations.add("Credential '${cred.id}' does not meet PCI-DSS strength requirements".toString())
            }
        }

        return [
            compliant: violations.isEmpty(),
            violations: violations
        ] as Map<String, Object>
    }

    /**
     * Counts credentials needing rotation, unused and weak, and the average age in days.
     */
    @NonCPS
    static Map<String, Object> summary(List<Map<String, Object>> credentialAnalysis) {
        int total = credentialAnalysis.size()
        int needRotation = credentialAnalysis.count { Map<String, Object> c ->
            ((Number) c.daysSinceRotation).longValue() > 90L
        }.intValue()
        int unused = credentialAnalysis.count { Map<String, Object> c ->
            Map<String, Object> u = (Map<String, Object>) c.usage
            !u || ((Number) (u.totalUses ?: 0)).intValue() == 0
        }.intValue()
        int weak = credentialAnalysis.count { Map<String, Object> c -> c.strength == 'WEAK' }.intValue()

        double ageSum = 0.0d
        for (Map<String, Object> c : credentialAnalysis) {
            ageSum += ((Number) c.daysSinceRotation).doubleValue()
        }
        double averageAge = total > 0 ? (ageSum / total) : 0.0d

        return [
            totalCredentials: total,
            needingRotation: needRotation,
            unusedCredentials: unused,
            weakCredentials: weak,
            averageAge: averageAge
        ] as Map<String, Object>
    }

    /**
     * Builds rotation, cleanup, compliance and security recommendations.
     */
    @NonCPS
    static List<Map<String, Object>> recommendations(List<Map<String, Object>> credentialAnalysis,
                                                     Map<String, Object> compliance) {
        List<Map<String, Object>> recommendations = []

        List<Map<String, Object>> oldCredentials = credentialAnalysis.findAll { Map<String, Object> c ->
            ((Number) c.daysSinceRotation).longValue() > 180L
        }
        if (oldCredentials) {
            recommendations.add([
                type: 'ROTATION',
                priority: 'HIGH',
                message: "${oldCredentials.size()} credentials haven't been rotated in over 180 days",
                credentialIds: oldCredentials.collect { Map<String, Object> c -> c.id }
            ] as Map<String, Object>)
        }

        List<Map<String, Object>> unused = credentialAnalysis.findAll { Map<String, Object> c ->
            Map<String, Object> u = (Map<String, Object>) c.usage
            !u || ((Number) (u.totalUses ?: 0)).intValue() == 0
        }
        if (unused) {
            recommendations.add([
                type: 'CLEANUP',
                priority: 'MEDIUM',
                message: "${unused.size()} credentials appear to be unused and should be reviewed for removal",
                credentialIds: unused.collect { Map<String, Object> c -> c.id }
            ] as Map<String, Object>)
        }

        if (compliance.overall != 'COMPLIANT') {
            recommendations.add([
                type: 'COMPLIANCE',
                priority: 'HIGH',
                message: 'Credential management is not compliant with security standards',
                details: compliance
            ] as Map<String, Object>)
        }

        List<Map<String, Object>> weak = credentialAnalysis.findAll { Map<String, Object> c -> c.strength == 'WEAK' }
        if (weak) {
            recommendations.add([
                type: 'SECURITY',
                priority: 'HIGH',
                message: "${weak.size()} credentials have weak security strength",
                credentialIds: weak.collect { Map<String, Object> c -> c.id }
            ] as Map<String, Object>)
        }

        return recommendations
    }
}
