#!/usr/bin/env groovy
// SPDX-FileCopyrightText: 2026 Thomas Vincent
// SPDX-License-Identifier: MIT
package com.github.thomasvincent.jenkinsscripts.scripts

import com.github.thomasvincent.jenkinsscripts.nodes.JavaRuntimeAudit
import com.github.thomasvincent.jenkinsscripts.util.CliBuilder
import groovy.json.JsonOutput
import hudson.AbortException
import jenkins.model.Jenkins

def cli = new CliBuilder(usage: 'AuditJavaRuntimes.groovy [--warn-days days] [--format text|json]')
cli.h(longOpt: 'help', 'Show usage')
cli.w(longOpt: 'warn-days', args: 1, 'Days before the end of support that count as expiring (default 365)')
cli.f(longOpt: 'format', args: 1, 'Output format (text or json)')
def options = cli.parse(binding.hasVariable('args') ? args : [])
if (!options) {
    throw new AbortException('Invalid arguments')
}
if (options.h) {
    println cli.usage()
    return
}
String format = options.f ?: 'text'
if (!(format in ['text', 'json'])) {
    throw new AbortException('Expected text or json')
}
if (options.w && !(options.w ==~ /\d{1,5}/)) {
    throw new AbortException('Expected a number of days')
}
def report = JavaRuntimeAudit.inspect(Jenkins.get(), options.w ? [warnDays: options.w.toInteger()] : [:])
if (format == 'json') {
    println JsonOutput.toJson(report)
} else {
    println 'NODE\tJAVA\tSTATUS\tSUPPORT ENDS'
    report.runtimes.each { runtime ->
        println([runtime.node, runtime.version ?: '-', runtime.status, runtime.supportEnds ?: '-'].join('\t'))
    }
}
if (report.counts.unsupported) {
    throw new AbortException("${report.counts.unsupported} Java runtimes are no longer supported by Jenkins")
}
