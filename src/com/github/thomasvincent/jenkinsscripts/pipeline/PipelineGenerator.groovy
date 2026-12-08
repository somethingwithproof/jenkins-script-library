// SPDX-FileCopyrightText: 2025-2026 Thomas Vincent <thomasvincent@gmail.com>
// SPDX-License-Identifier: MIT

/*
 * MIT License
 *
 * Copyright (c) 2023-2025 Thomas Vincent
 */

package com.github.thomasvincent.jenkinsscripts.pipeline

import com.cloudbees.groovy.cps.NonCPS
import com.github.thomasvincent.jenkinsscripts.util.ValidationUtils

/**
 * Generates Jenkins pipeline scripts from templates.
 *
 * Usage:
 * def generator = new PipelineGenerator(templateText)
 * def script = generator.generate([project: 'demo'])
 */
class PipelineGenerator {
    private final String template

    PipelineGenerator(String template) {
        this.template = ValidationUtils.requireNonEmpty(template, 'Template')
    }

    @NonCPS
    static PipelineGenerator fromFile(File templateFile) {
        ValidationUtils.requireNonNull(templateFile, 'Template file')
        return new PipelineGenerator(templateFile.getText('UTF-8'))
    }

    /**
     * Fills the template's ${name} and $name placeholders from the given values.
     *
     * This is plain substitution. A template engine would run any Groovy code a template
     * contains with the controller's privileges. Placeholders with no value are left as
     * they are, so Pipeline expressions such as ${env.BUILD_ID} pass through untouched.
     */
    @NonCPS
    String generate(Map params = [:]) {
        Map values = params ?: [:]
        return template.replaceAll(/\$\{(\w+)\}|\$(\w+)/) { String all, String braced, String bare ->
            String name = braced ?: bare
            return values.containsKey(name) ? String.valueOf(values[name]) : all
        }
    }

    @NonCPS
    void writeToFile(File destination, Map params = [:]) {
        ValidationUtils.requireNonNull(destination, 'Destination file')
        destination.setText(generate(params), 'UTF-8')
    }
}
