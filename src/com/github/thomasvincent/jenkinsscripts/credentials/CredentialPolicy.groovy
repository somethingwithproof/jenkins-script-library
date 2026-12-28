// SPDX-FileCopyrightText: 2026 Thomas Vincent
// SPDX-License-Identifier: MIT
package com.github.thomasvincent.jenkinsscripts.credentials

import com.cloudbees.groovy.cps.NonCPS
import groovy.transform.CompileStatic

import java.time.Instant
import java.time.temporal.ChronoUnit

/**
 * Checks credentials against limits that the caller sets.
 *
 * This is not a SOX, HIPAA or PCI-DSS assessment: Jenkins holds too little to support one. A date
 * that is not known gives the result "unknown", which never counts as a pass. Neither does a check
 * that found no credentials.
 */
@CompileStatic
final class CredentialPolicy {

    private CredentialPolicy() {
    }

    /**
     * @param credentials maps with id, type, lastRotated and lastUsed (ISO-8601 or null)
     * @param limits maxAgeDays, maxUnusedDays, or both
     * @return passed, counts by result, and the result and reasons for each credential
     */
    @NonCPS
    static Map<String, Object> check(List<Map<String, Object>> credentials, Map<String, ?> limits, Instant now) {
        Integer maxAge = limit(limits, 'maxAgeDays')
        Integer maxUnused = limit(limits, 'maxUnusedDays')
        if (maxAge == null && maxUnused == null) {
            throw new IllegalArgumentException('Set maxAgeDays, maxUnusedDays or both')
        }

        Map<String, Integer> counts = [pass: 0, fail: 0, unknown: 0]
        List<Map<String, Object>> results = []
        for (Map<String, Object> credential : credentials) {
            List<String> failures = []
            List<String> unknowns = []
            if (maxAge != null) {
                judge(credential.lastRotated as String, maxAge, now, 'rotation by this library', failures, unknowns)
            }
            if (maxUnused != null) {
                judge(credential.lastUsed as String, maxUnused, now, 'recorded use', failures, unknowns)
            }
            String result = failures ? 'fail' : (unknowns ? 'unknown' : 'pass')
            counts[result] = counts[result] + 1
            results.add([id: credential.id, type: credential.type, result: result,
                         reasons: failures + unknowns] as Map<String, Object>)
        }
        return [passed: counts.pass > 0 && counts.fail == 0 && counts.unknown == 0, summary: counts,
                credentials: results] as Map<String, Object>
    }

    @NonCPS
    private static void judge(String date, int maxDays, Instant now, String event, List<String> failures,
                              List<String> unknowns) {
        if (date == null) {
            unknowns.add("No known ${event}".toString())
        } else if (Instant.parse(date).isBefore(now.minus(maxDays, ChronoUnit.DAYS))) {
            failures.add("Last ${event} was on ${date.take(10)}, more than ${maxDays} days ago".toString())
        }
    }

    @NonCPS
    private static Integer limit(Map<String, ?> limits, String name) {
        Object value = limits[name]
        if (value == null) {
            return null
        }
        if (!(value.toString() ==~ /\d{1,6}/)) {
            throw new IllegalArgumentException("${name} must be a whole number of days")
        }
        return Integer.valueOf(value.toString())
    }
}
