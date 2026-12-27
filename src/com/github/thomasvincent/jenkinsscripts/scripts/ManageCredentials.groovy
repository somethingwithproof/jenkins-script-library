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
import com.github.thomasvincent.jenkinsscripts.credentials.CredentialUsage
import com.github.thomasvincent.jenkinsscripts.util.ErrorHandler
import groovy.json.JsonBuilder
import java.util.logging.Logger

/**
 * Jenkins CLI script that lists, checks and rotates the system credentials in the global domain.
 *
 * Usage:
 *   jenkins-cli groovy = < ManageCredentials.groovy <command> [options]
 *
 * Examples:
 *   jenkins-cli groovy = < ManageCredentials.groovy analyze --format text
 *   jenkins-cli groovy = < ManageCredentials.groovy unused --days 60
 *   jenkins-cli groovy = < ManageCredentials.groovy policy --max-age 180 --max-unused 90
 *   jenkins-cli groovy = < ManageCredentials.groovy rotate --id deploy --from deploy-next --apply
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
    def manager = new CredentialRotationManager()

    switch (command.toLowerCase()) {
        case 'analyze':
            handleAnalyze(manager, options, logger)
            break

        case 'rotate':
            handleRotate(manager, options, logger)
            break

        case 'unused':
            handleUnused(manager, options, logger)
            break

        case 'policy':
            handlePolicy(manager, options, logger)
            break

        case 'compliance':
            throw new hudson.AbortException('The compliance command is gone. Use policy with your own limits')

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

Lists, checks and rotates the system credentials in the global domain. Folder
credentials and other domains are left out. The output goes to the controller log.

Usage: jenkins-cli groovy = < ManageCredentials.groovy <command> [options]

Commands:
  analyze      List credentials by type
  unused       List credentials without a recorded use. Jenkins loses these
               records when old builds are deleted and when a credential or its
               plugin changes, and some plugins record nothing. Review each one
               before you delete it
  policy       Check credentials against your own limits. A date that is not
               known gives "unknown", which never counts as a pass
  rotate       Put the secret of one credential into another. Change it on the
               target system first. Without --apply this only checks
  help         Show this help message

Options:
  --format <format>     Output format: text, json, summary (default: summary)
  --include-usage       Add the last recorded use (analyze)
  --days <number>       Days without a recorded use (unused, default: 90)
  --max-age <number>    Days since the last rotation by this library (policy)
  --max-unused <number> Days since the last recorded use (policy)
  --id <id>             Credential to rotate (rotate)
  --from <id>           Credential that holds the new secret (rotate)
  --apply               Change the credential (rotate)

Examples:
  jenkins-cli groovy = < ManageCredentials.groovy analyze --format text
  jenkins-cli groovy = < ManageCredentials.groovy unused --days 60
  jenkins-cli groovy = < ManageCredentials.groovy policy --max-age 180 --max-unused 90
  jenkins-cli groovy = < ManageCredentials.groovy rotate --id deploy --from deploy-next --apply
"""
}

/**
 * Parses command line options.
 */
Map parseOptions(List<String> args) {
    def options = [format: 'summary', includeUsage: false, days: 90, apply: false]
    def named = ['--format': 'format', '--days': 'days', '--max-age': 'maxAgeDays', '--max-unused': 'maxUnusedDays',
                 '--id': 'id', '--from': 'from']

    def iterator = args.iterator()
    while (iterator.hasNext()) {
        def arg = iterator.next()
        if (arg == '--include-usage') {
            options.includeUsage = true
        } else if (arg == '--apply') {
            options.apply = true
        } else if (named.containsKey(arg) && iterator.hasNext()) {
            options[named[arg]] = iterator.next()
        } else {
            throw new hudson.AbortException("Unknown option, or option without a value: ${arg}")
        }
    }
    if (!(options.format in ['text', 'json', 'summary'])) {
        throw new hudson.AbortException('--format must be text, json or summary')
    }
    if (!(options.days.toString() ==~ /\d{1,6}/)) {
        throw new hudson.AbortException('--days must be a whole number')
    }

    return options
}

/**
 * Handles analyze command.
 */
void handleAnalyze(CredentialRotationManager manager, Map options, Logger logger) {
    logger.info("Listing credentials...")

    def report = manager.analyzeCredentials(options.includeUsage)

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
 * Handles unused command.
 */
void handleUnused(CredentialRotationManager manager, Map options, Logger logger) {
    def unused = manager.findUnusedCredentials(options.days as int)
    if (options.format == 'json') {
        outputJson([days: options.days as int, note: CredentialUsage.NOTE, credentials: unused], logger)
        return
    }
    logger.info("${unused.size()} credentials have no recorded use in ${options.days} days")
    logger.info(CredentialUsage.NOTE)
    unused.each { cred ->
        logger.info("  ${cred.id} (${cred.type}), last recorded use: ${cred.lastUsed ?: 'none'}")
    }
}

/**
 * Handles policy command.
 */
void handlePolicy(CredentialRotationManager manager, Map options, Logger logger) {
    def policy = manager.checkPolicy([maxAgeDays: options.maxAgeDays, maxUnusedDays: options.maxUnusedDays])
    if (options.format == 'json') {
        outputJson(policy, logger)
        return
    }
    logger.info("Policy ${policy.passed ? 'passed' : 'not passed'}: ${policy.summary}")
    policy.credentials.findAll { it.result != 'pass' }.each { cred ->
        logger.info("  ${cred.result.toUpperCase()} ${cred.id}: ${cred.reasons.join('; ')}")
    }
}

/**
 * Handles rotate command.
 */
void handleRotate(CredentialRotationManager manager, Map options, Logger logger) {
    def result = manager.rotateCredential(options.id as String, options.from as String, !options.apply)
    if (options.format == 'json') {
        outputJson(result, logger)
        return
    }
    logger.info("${result.rotated ? 'Rotated' : 'Would rotate'} ${result.id} from ${result.from}" +
        (result.usernameChanged ? ', with a new user name' : ''))
    if (result.historySaved == false) {
        logger.warning('The rotation date could not be saved, so the age of this credential is not updated')
    }
    if (!result.rotated) {
        logger.info('Nothing changed. Add --apply to rotate')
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
        if (cred.containsKey('usedBy')) {
            logger.info("  Last rotated here: ${cred.lastRotated ?: 'no record'}")
            logger.info("  Last recorded use: ${cred.lastUsed ?: 'none'}")
            logger.info("  Used by: ${cred.usedBy.join(', ')}")
        }
    }
}

logger.info("Credential management operation complete.")
