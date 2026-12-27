#!/usr/bin/env groovy
// SPDX-FileCopyrightText: 2026 Thomas Vincent
// SPDX-License-Identifier: MIT
package com.github.thomasvincent.jenkinsscripts.scripts

import com.github.thomasvincent.jenkinsscripts.supplychain.ControllerSbom
import com.github.thomasvincent.jenkinsscripts.util.CliBuilder
import groovy.json.JsonOutput
import hudson.AbortException
import jenkins.model.Jenkins

def cli = new CliBuilder(usage: 'GenerateControllerSbom.groovy [--spec-version 1.6|1.7]')
cli.h(longOpt: 'help', 'Show usage')
cli.s(longOpt: 'spec-version', args: 1, 'CycloneDX version (default 1.7)')
def options = cli.parse(binding.hasVariable('args') ? args : [])
if (!options) {
    throw new AbortException('Invalid arguments')
}
if (options.h) {
    println cli.usage()
    return
}
println JsonOutput.prettyPrint(JsonOutput.toJson(
    ControllerSbom.generate(Jenkins.get(), [specVersion: options.s ?: null])))
