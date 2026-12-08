// SPDX-FileCopyrightText: 2025-2026 Thomas Vincent <thomasvincent@gmail.com>
// SPDX-License-Identifier: MIT

package com.github.thomasvincent.jenkinsscripts.util

import com.cloudbees.groovy.cps.NonCPS

/**
 * Command-line option parser with the parts of Groovy's CliBuilder that these scripts use.
 *
 * Groovy's own CliBuilder lives in a different package in the Groovy that Jenkins bundles
 * than in newer releases, and it needs Commons CLI, which Jenkins does not ship. This class
 * has no such dependency, so the scripts run unchanged in the script console, through the
 * Jenkins CLI and under a standalone Groovy.
 *
 * Unlike Groovy's CliBuilder, parse throws IllegalArgumentException, with the usage text, for
 * arguments it cannot accept: output printed by a library class does not reach the script
 * console, and an exception does. Bundled flags (-ab), values attached to a flag (-ofile) and
 * abbreviated long names are not understood.
 *
 * ```groovy
 * def cli = new CliBuilder(usage: 'groovy MyScript [options]', header: 'Options:')
 * cli.with {
 *     h(longOpt: 'help', 'Show usage information')
 *     o(longOpt: 'output', args: 1, argName: 'file', 'Output file')
 * }
 * def options = cli.parse(['-o', 'report.txt'])
 * assert options.o == 'report.txt'
 * ```
 */
class CliBuilder {

    String usage = 'groovy script [options]'
    String header = ''

    private final List<Map> definitions = []

    /**
     * Declares an option. The method name is the short name, as in {@code h(longOpt: 'help', 'Show help')}.
     */
    @NonCPS
    def methodMissing(String name, Object arguments) {
        List values = (arguments as Object[]) as List
        Map settings = values.find { it instanceof Map } as Map ?: [:]
        String description = values.find { it instanceof CharSequence }?.toString() ?: ''

        definitions << [
            name: name,
            longOpt: settings.longOpt,
            args: (settings.args ?: 0) as int,
            argName: settings.argName ?: 'arg',
            required: settings.required == true,
            type: settings.type,
            valueSeparator: settings.valueSeparator,
            description: description
        ]
        return null
    }

    /**
     * Parses the arguments.
     *
     * @param arguments the script arguments; null means none
     * @return the parsed options
     * @throws IllegalArgumentException when an option is unknown, lacks its value or a required one is missing
     */
    @NonCPS
    CliOptions parse(Object arguments) {
        List<String> tokens = arguments == null ? [] : (arguments as List).collect { it.toString() }
        Map<String, List<String>> found = [:]
        List<String> remaining = []

        Iterator<String> iterator = tokens.iterator()
        while (iterator.hasNext()) {
            String token = iterator.next()
            if (token == '--') {
                iterator.each { remaining << it }
                break
            }
            if (!token.startsWith('-') || token == '-') {
                remaining << token
                continue
            }

            String inlineValue = null
            if (token.startsWith('--') && token.contains('=')) {
                int split = token.indexOf('=')
                inlineValue = token.substring(split + 1)
                token = token.substring(0, split)
            }

            Map definition = find(token)
            if (definition == null) {
                throw failure("Unknown option: ${token}")
            }

            List<String> values = found[definition.name as String]
            if (values == null) {
                values = []
                found[definition.name as String] = values
            }
            if ((definition.args as int) > 0) {
                String value = inlineValue != null ? inlineValue : (iterator.hasNext() ? iterator.next() : null)
                // Another option where the value should be means the value was left out.
                if (value == null || (inlineValue == null && value != '-' && value.startsWith('-') && find(value) != null)) {
                    throw failure("Option ${token} needs a value")
                }
                List<String> parts = split(definition, value)
                // Callers read separated values in fixed-size groups, so a short group would shift every later one.
                if (definition.valueSeparator && parts.size() != (definition.args as int)) {
                    throw failure("Option ${token} needs a value of the form ${definition.argName}, got '${value}'")
                }
                values.addAll(parts)
            } else if (inlineValue != null) {
                throw failure("Option ${token} does not take a value")
            }
        }

        // Typed values are checked here, so a bad one is reported with the usage text
        // instead of failing later where the script first reads it.
        found.each { String name, List<String> values ->
            Map definition = definitions.find { it.name == name }
            if (definition.type && values) {
                try {
                    values.each { it.asType(definition.type as Class) }
                } catch (Exception e) {
                    throw failure("Option ${display(definition)} needs a ${(definition.type as Class).simpleName} value, got '${values.join(', ')}'")
                }
            }
        }

        // Asking for help must work even when required options are absent.
        boolean helpRequested = found.keySet().any { key -> definitions.find { it.name == key }?.longOpt == 'help' }
        if (!helpRequested) {
            List<String> missing = definitions.findAll { it.required && !found.containsKey(it.name as String) }
                .collect { display(it) }
            if (missing) {
                throw failure("Missing required option(s): ${missing.join(', ')}")
            }
        }

        return new CliOptions(definitions, found, remaining)
    }

    /**
     * Returns the usage text. Print it with println so it reaches the script's own output.
     */
    @NonCPS
    String usage() {
        List<String> lefts = definitions.collect { Map definition ->
            String left = display(definition)
            (definition.args as int) > 0 ? "${left} <${definition.argName}>".toString() : left
        }
        int width = lefts.collect { it.length() }.max() ?: 0

        StringBuilder text = new StringBuilder("usage: ${usage}\n")
        if (header) {
            text.append(header).append('\n')
        }
        definitions.eachWithIndex { Map definition, int index ->
            text.append(' ').append(lefts[index].padRight(width + 2)).append(definition.description).append('\n')
        }
        return text.toString()
    }

    @NonCPS
    private Map find(String token) {
        if (token.startsWith('--')) {
            return definitions.find { it.longOpt == token.substring(2) }
        }
        return definitions.find { it.name == token.substring(1) }
    }

    @NonCPS
    private static List<String> split(Map definition, String value) {
        // A separator only applies to options that take several values, such as key=value pairs.
        if (definition.valueSeparator && (definition.args as int) > 1) {
            return value.split(java.util.regex.Pattern.quote(definition.valueSeparator.toString()), definition.args as int) as List<String>
        }
        return [value]
    }

    @NonCPS
    private static String display(Map definition) {
        return definition.longOpt ? "-${definition.name}, --${definition.longOpt}".toString() : "-${definition.name}".toString()
    }

    @NonCPS
    private IllegalArgumentException failure(String message) {
        return new IllegalArgumentException("${message}\n${usage()}")
    }
}
