// SPDX-FileCopyrightText: 2025-2026 Thomas Vincent <thomasvincent@gmail.com>
// SPDX-License-Identifier: MIT

package com.github.thomasvincent.jenkinsscripts.credentials

import com.cloudbees.groovy.cps.NonCPS
import groovy.transform.CompileStatic

import java.time.Instant
import java.time.temporal.ChronoUnit

/**
 * Rotation ages and due-date rules for {@link CredentialRotationManager}.
 *
 * Takes credential types and ISO-8601 timestamps rather than credential objects, so the
 * rules can be tested without a Jenkins controller.
 */
@CompileStatic
final class RotationPolicy {

    // Default rotation policies (days)
    static final int DEFAULT_PASSWORD_ROTATION_DAYS = 90
    static final int DEFAULT_API_KEY_ROTATION_DAYS = 180
    static final int DEFAULT_SSH_KEY_ROTATION_DAYS = 365

    private RotationPolicy() {
    }

    /**
     * Returns the default maximum age per credential type, overridden by {@code customPolicy}.
     * Non-numeric override values are parsed as integers.
     */
    @NonCPS
    static Map<String, Integer> mergeWithDefaults(Map<String, ?> customPolicy) {
        Map<String, Integer> policy = [
            'PASSWORD': DEFAULT_PASSWORD_ROTATION_DAYS,
            'API_KEY': DEFAULT_API_KEY_ROTATION_DAYS,
            'SSH_KEY': DEFAULT_SSH_KEY_ROTATION_DAYS,
            'SECRET': DEFAULT_API_KEY_ROTATION_DAYS,
            'CERTIFICATE': 365,
            'OTHER': 180
        ]

        customPolicy?.each { String k, Object v ->
            if (v instanceof Number) {
                policy[k] = ((Number) v).intValue()
            } else if (v != null) {
                policy[k] = Integer.parseInt(v.toString())
            }
        }

        return policy
    }

    /**
     * Days since the last rotation, else since creation, else 999 when neither is known.
     */
    @NonCPS
    static long daysSinceRotation(String lastRotated, String created, Instant now) {
        if (lastRotated) {
            return ChronoUnit.DAYS.between(Instant.parse(lastRotated), now)
        } else if (created) {
            return ChronoUnit.DAYS.between(Instant.parse(created), now)
        }
        return 999L
    }

    /**
     * True when the credential has reached its policy age. Assumes {@code created} is set
     * when {@code lastRotated} is not, as it is for tracked credentials.
     */
    @NonCPS
    static boolean isDue(String type, String lastRotated, String created, Map<String, Integer> policy, Instant now) {
        def maxDays = policy[type] ?: 365

        def last = lastRotated ?
            Instant.parse(lastRotated) :
            Instant.parse(created)

        def daysSinceRotation = ChronoUnit.DAYS.between(last, now)

        return daysSinceRotation >= maxDays
    }

    /**
     * Explains why a credential is due, from its type, history and policy.
     */
    @NonCPS
    static String rotationReason(String type, String lastRotated, String created, Map<String, Integer> policy, Instant now) {
        def maxDays = policy[type] ?: 365

        def last = lastRotated ?
            Instant.parse(lastRotated) :
            created ? Instant.parse(created) : null

        if (!last) {
            return "No rotation history found"
        }

        def daysSinceRotation = ChronoUnit.DAYS.between(last, now)
        return "Last rotated ${daysSinceRotation} days ago (policy: ${maxDays} days)"
    }

    /**
     * Estimated strength by credential type. Secret values are not inspected.
     */
    @NonCPS
    static String strengthForType(String type) {
        if (type == 'SSH_KEY') {
            return 'STRONG' // SSH keys are generally strong
        } else if (type == 'CERTIFICATE') {
            return 'STRONG' // Certificates are strong
        } else {
            // For passwords/secrets, we'd need to check the actual value
            // For now, return MEDIUM as we can't inspect the value
            return 'MEDIUM'
        }
    }
}
