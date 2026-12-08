// SPDX-FileCopyrightText: 2025-2026 Thomas Vincent <thomasvincent@gmail.com>
// SPDX-License-Identifier: MIT

package com.github.thomasvincent.jenkinsscripts.util

import com.cloudbees.groovy.cps.NonCPS

/**
 * Parsed options. Read one by its short or long name: a flag gives true or false, an
 * option with a value gives the value or null. Append "s" to a name for all values of a
 * repeatable option, as an array or null.
 */
class CliOptions {

    private final List<Map> definitions
    private final Map<String, List<String>> found
    private final List<String> remaining

    CliOptions(List<Map> definitions, Map<String, List<String>> found, List<String> remaining) {
        this.definitions = definitions
        this.found = found
        this.remaining = remaining
    }

    @NonCPS
    List<String> arguments() {
        return remaining
    }

    @NonCPS
    def propertyMissing(String name) {
        Map definition = definitions.find { it.name == name || it.longOpt == name }
        if (definition != null) {
            List<String> values = found[definition.name as String]
            if ((definition.args as int) == 0) {
                return values != null
            }
            return values ? convert(definition, values[0]) : null
        }

        if (name.endsWith('s')) {
            String singular = name.substring(0, name.length() - 1)
            definition = definitions.find { it.name == singular || it.longOpt == singular }
            if (definition != null) {
                List<String> values = found[definition.name as String]
                return values ? values as String[] : null
            }
        }

        throw new MissingPropertyException(name, CliOptions)
    }

    @NonCPS
    private static Object convert(Map definition, String value) {
        return definition.type ? value.asType(definition.type as Class) : value
    }
}
