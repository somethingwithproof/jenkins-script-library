// SPDX-FileCopyrightText: 2025-2026 Thomas Vincent <thomasvincent@gmail.com>
// SPDX-License-Identifier: MIT
package com.github.thomasvincent.jenkinsscripts.util

import spock.lang.Specification

class CliBuilderSpec extends Specification {

    private static CliBuilder builder() {
        CliBuilder cli = new CliBuilder(usage: 'groovy Example.groovy [options]')
        cli.h(longOpt: 'help', 'Show usage information')
        cli.o(longOpt: 'out', args: 1, argName: 'file', 'Output file')
        cli.p(longOpt: 'param', args: 2, valueSeparator: '=', argName: 'key=value', 'Parameter')
        cli.n(longOpt: 'num', args: 1, type: Integer, required: true, 'Count')
        return cli
    }

    def "options are readable by short and by long name"() {
        when:
        CliOptions options = builder().parse(['-o', 'report.txt', '--num', '5'])

        then:
        options.o == 'report.txt'
        options.out == 'report.txt'
        options.n == 5
        options.num == 5
        !options.h
    }

    def "a long option accepts its value after an equals sign"() {
        expect:
        builder().parse(['--num=7', '--out=a=b']).with { it.n == 7 && it.out == 'a=b' }
    }

    def "a repeated option with a separator collects every value under the plural name"() {
        when:
        CliOptions options = builder().parse(['-n', '1', '-p', 'a=b=c', '-p', 'd=e'])

        then:
        options.ps as List == ['a', 'b=c', 'd', 'e']
    }

    def "arguments that are not options are kept in order"() {
        expect:
        builder().parse(['-n', '1', 'first', 'second']).arguments() == ['first', 'second']
    }

    def "no arguments at all is the same as an empty list"() {
        given:
        CliBuilder cli = new CliBuilder()
        cli.v(longOpt: 'verbose', 'Verbose output')

        expect:
        !cli.parse(null).v
        !cli.parse([]).v
        cli.parse(['-v'] as String[]).v
    }

    def "help is honoured even when a required option is missing"() {
        expect:
        builder().parse(['--help']).h
    }

    def "#problem is rejected with the usage text"() {
        when:
        builder().parse(arguments)

        then:
        IllegalArgumentException e = thrown()
        e.message.contains(expected)
        e.message.contains('usage: groovy Example.groovy [options]')

        where:
        problem                     | arguments              | expected
        'a missing required option' | ['-o', 'x']            | '--num'
        'an unknown option'         | ['-n', '1', '--bogus'] | 'bogus'
        'an option without a value' | ['-n']                 | 'n'
        'a value of the wrong type' | ['-n', 'many']         | 'many'
        'an option in place of a value' | ['-o', '--num', '1']  | '-o needs a value'
        'a pair without its separator' | ['-n', '1', '-p', 'x'] | 'key=value'
        'a value given to a flag'    | ['-n', '1', '--help=yes'] | 'does not take a value'
    }

    def "usage lists every option with its description"() {
        when:
        String usage = builder().usage()

        then:
        usage.startsWith('usage: groovy Example.groovy [options]')
        usage.contains('-o, --out <file>')
        usage.contains('Output file')
        usage.contains('-h, --help')
    }
}
