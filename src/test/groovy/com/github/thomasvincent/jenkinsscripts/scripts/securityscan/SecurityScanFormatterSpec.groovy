// SPDX-FileCopyrightText: 2026 Thomas Vincent <thomasvincent@gmail.com>
// SPDX-License-Identifier: MIT

package com.github.thomasvincent.jenkinsscripts.scripts.securityscan

import spock.lang.Specification

class SecurityScanFormatterSpec extends Specification {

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
}
