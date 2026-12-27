// SPDX-FileCopyrightText: 2025-2026 Thomas Vincent <thomasvincent@gmail.com>
// SPDX-License-Identifier: MIT

/*
 * MIT License
 *
 * Copyright (c) 2023-2025 Thomas Vincent
 *
 * Permission is hereby granted, free of charge, to any person obtaining a copy
 * of this software and associated documentation files (the "Software"), to deal
 * in the Software without restriction, including without limitation the rights
 * to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
 * copies of the Software, and to permit persons to whom the Software is
 * furnished to do so, subject to the following conditions:
 *
 * The above copyright notice and this permission notice shall be included in all
 * copies or substantial portions of the Software.
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 * IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 * FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
 * AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
 * LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
 * OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
 * SOFTWARE.
 */

package com.github.thomasvincent.jenkinsscripts.scripts

import com.github.thomasvincent.jenkinsscripts.credentials.CredentialRotationManager
import com.github.thomasvincent.jenkinsscripts.util.ErrorHandler
import jenkins.model.Jenkins
import groovy.json.JsonBuilder
import java.util.logging.Logger

/**
 * Jenkins CLI script that lists the system credentials in the global domain by type.
 *
 * Usage:
 *   jenkins-cli groovy = < ManageCredentials.groovy <command> [options]
 *
 * Commands:
 *   analyze      - List credentials by type
 *   help         - Show this help message
 *
 * The rotate, unused and compliance commands are not implemented and fail with an error.
 *
 * Examples:
 *   jenkins-cli groovy = < ManageCredentials.groovy analyze --format text
 *   jenkins-cli groovy = < ManageCredentials.groovy analyze --format json
 *
 * @author Thomas Vincent
 * @since 1.4.0
 */

// Initialize logger
Logger logger = Logger.getLogger('com.github.thomasvincent.jenkinsscripts.ManageCredentials')

// Parse command line arguments
def cli = args as List
if (cli.isEmpty() || cli[0] in ['-h', '--help', 'help']) {
    showHelp(logger)
    return
}

String command = cli[0]
def options = parseOptions(cli.drop(1))

// Main execution
ErrorHandler.withErrorHandling('manage credentials', {
    def jenkins = Jenkins.get()
    def manager = new CredentialRotationManager(jenkins)

    switch (command.toLowerCase()) {
        case 'analyze':
            handleAnalyze(manager, options, logger)
            break

        case 'rotate':
            throw notImplemented('Credential rotation')

        case 'unused':
            throw notImplemented('Finding unused credentials')

        case 'compliance':
            throw notImplemented('Credential compliance checking')

        default:
            showHelp(logger)
            throw new hudson.AbortException("Unknown command: ${command}")
    }
}, logger)

/**
 * Shows help message.
 */
void showHelp(Logger logger) {
    logger.info """
Credential Management Tool
=========================

Lists the system credentials in the global domain by type. Folder credentials
and other domains are left out.

Usage: jenkins-cli groovy = < ManageCredentials.groovy <command> [options]

Commands:
  analyze      List credentials by type
  help         Show this help message

Not implemented (these fail with an error and change nothing):
  rotate       Rotate credentials
  unused       Find unused credentials
  compliance   Check credentials against compliance rules

Options:
  --format <format>     Output format: text, json, summary (default: summary)

Examples:
  List the global-domain system credentials with their types:
    jenkins-cli groovy = < ManageCredentials.groovy analyze --format text

  Write the list as JSON to the controller log:
    jenkins-cli groovy = < ManageCredentials.groovy analyze --format json
"""
}

/**
 * Parses command line options.
 */
Map parseOptions(List<String> args) {
    def options = [
        format: 'summary',
        includeUsage: false
    ]

    def iterator = args.iterator()
    while (iterator.hasNext()) {
        def arg = iterator.next()
        switch (arg) {
            case '--format':
                if (iterator.hasNext()) {
                    options.format = iterator.next()
                }
                break
            case '--include-usage':
                options.includeUsage = true
                break
        }
    }

    return options
}

/**
 * Builds the error for a feature that has no implementation.
 */
hudson.AbortException notImplemented(String feature) {
    return new hudson.AbortException("${feature} is not implemented. No credential was checked or changed.")
}

/**
 * Handles analyze command.
 */
void handleAnalyze(CredentialRotationManager manager, Map options, Logger logger) {
    if (options.includeUsage) {
        throw notImplemented('Credential usage tracking')
    }

    logger.info("Listing credentials...")

    def report = manager.analyzeCredentials()

    switch (options.format) {
        case 'json':
            outputJson(report, logger)
            break
        case 'text':
            outputDetailedAnalysis(report, logger)
            break
        case 'summary':
        default:
            outputAnalysisSummary(report, logger)
            break
    }
}

/**
 * Outputs JSON format.
 */
void outputJson(Object data, Logger logger) {
    def json = new JsonBuilder(data)
    logger.info(json.toPrettyString())
}

/**
 * Outputs analysis summary.
 */
void outputAnalysisSummary(Map report, Logger logger) {
    logger.info("\n" + "="*80)
    logger.info("CREDENTIAL SUMMARY")
    logger.info("="*80)

    def summary = report.summary as Map
    logger.info("  Total Credentials: ${summary.totalCredentials}")
    summary.byType.each { type, count ->
        logger.info("  ${type}: ${count}")
    }

    logger.info("\n" + "="*80)
}

/**
 * Outputs detailed analysis.
 */
void outputDetailedAnalysis(Map report, Logger logger) {
    outputAnalysisSummary(report, logger)

    logger.info("\nCREDENTIAL DETAILS:")
    logger.info("="*80)

    def credentials = report.credentials as List
    credentials.each { cred ->
        logger.info("\nCredential: ${cred.id}")
        logger.info("  Type: ${cred.type}")
        logger.info("  Description: ${cred.description}")
        logger.info("  Scope: ${cred.scope}")
    }
}

logger.info("Credential management operation complete.")
