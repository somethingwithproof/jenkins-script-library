// SPDX-FileCopyrightText: 2026 Thomas Vincent <thomasvincent@gmail.com>
// SPDX-License-Identifier: MIT

package com.github.thomasvincent.jenkinsscripts.scripts.securityscan

import spock.lang.Specification
import spock.lang.Unroll

class SecurityScanFormatterSpec extends Specification {

    // formatDuration uses String.format, so pin the FORMAT locale ('1,5s' under a German locale).
    private Locale savedFormatLocale

    def setup() {
        savedFormatLocale = Locale.getDefault(Locale.Category.FORMAT)
        Locale.setDefault(Locale.Category.FORMAT, Locale.US)
    }

    def cleanup() {
        Locale.setDefault(Locale.Category.FORMAT, savedFormatLocale)
    }

    private static String serialize(Object evidence) {
        StringBuilder sb = new StringBuilder()
        SecurityScanFormatter.serializeEvidence(evidence, sb, '  ')
        return sb.toString()
    }

    def "scalar evidence is printed on one line"() {
        expect:
        serialize('plain') == '  plain\n'
        serialize(42) == '  42\n'
    }

    def "maps and lists are printed with keys or indexes, nesting by two spaces"() {
        expect:
        serialize([a: 1, nested: [x: [1, [y: 'z']], empty: []], list: ['p']]) ==
            '  a: 1\n' +
            '  nested:\n' +
            '    x:\n' +
            '      0: 1\n' +
            '      1:\n' +
            '        y: z\n' +
            '    empty:\n' +
            '  list:\n' +
            '    0: p\n'
    }

    @Unroll
    def "formatDuration(#ms) prints #expected"() {
        expect:
        SecurityScanFormatter.formatDuration(ms) == expected

        where:
        ms        | expected
        0L        | '0.0s'
        1500L     | '1.5s'
        59949L    | '59.9s'
        60000L    | '1m 00s'
        125000L   | '2m 05s'
        3600000L  | '1h 00m 00s'
        3723000L  | '1h 02m 03s'
    }

    def "formatScanResults prints the summary duration without throwing"() {
        when:
        String text = SecurityScanFormatter.formatScanResults([
            summary: [scanTime: '2026-01-02 03:04:05', duration: 65000L, jenkinsVersion: '2.479', totalFindings: 0,
                      severityCounts: [critical: 0, high: 0, medium: 0, low: 0, info: 0], scannedAreas: ['jvm']],
            findings: [],
            compliance: [:]
        ], false)

        then:
        text.contains('  Duration: 1m 05s\n')
    }
}
