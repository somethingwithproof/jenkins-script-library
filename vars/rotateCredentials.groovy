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

import com.cloudbees.groovy.cps.NonCPS
import com.github.thomasvincent.jenkinsscripts.credentials.CredentialRotationManager
import jenkins.model.Jenkins

/**
 * Pipeline step that lists the system credentials in the global domain by type.
 *
 * Rotation, finding unused credentials and compliance checks are not implemented. Those actions
 * fail the build, so that no pipeline acts on a result the library cannot know.
 *
 * Usage in Pipeline:
 *
 * @Library('jenkins-script-library') _
 *
 * def inventory = rotateCredentials.analyze()
 * echo "Credentials: ${inventory.summary.totalCredentials}, by type: ${inventory.summary.byType}"
 */
def call(Map args = [:]) {
    String action = (args.action ?: 'analyze') as String

    try {
        switch (action.toLowerCase()) {
            case 'analyze':
                if (args.includeUsage) {
                    error notImplemented('Credential usage tracking')
                }
                echo "[rotateCredentials] Listing credentials..."
                Map analysis = analyzeCredentialsNonCps()

                echo "  Total credentials: ${analysis.summary.totalCredentials}"
                echo "  By type: ${analysis.summary.byType}"

                return analysis

            case 'rotate':
                error notImplemented('Credential rotation')
                break

            case 'unused':
                error notImplemented('Finding unused credentials')
                break

            default:
                error "Unknown credential action: ${action}. Valid action: analyze"
        }

    } catch (InterruptedException e) {
        // A build abort (FlowInterruptedException) is an InterruptedException: let it through
        // without reporting it as a failure of this step.
        throw e
    } catch (Exception e) {
        echo "[rotateCredentials] ERROR: Credential management failed: ${e.message}"
        throw e
    }
}

@NonCPS
private Map analyzeCredentialsNonCps() {
    def manager = new CredentialRotationManager(Jenkins.get())
    return manager.analyzeCredentials()
}

@NonCPS
private String notImplemented(String feature) {
    return "${feature} is not implemented. No credential was checked or changed.".toString()
}

/**
 * List credentials (default action).
 */
def analyze(Map args = [:]) {
    return call(args + [action: 'analyze'])
}

/**
 * Not implemented: always fails.
 */
def findUnused(Map args = [:]) {
    return call(args + [action: 'unused'])
}

/**
 * Not implemented: always fails, for a dry run too.
 */
def rotate(Map args = [:]) {
    return call(args + [action: 'rotate'])
}

/**
 * Not implemented: always fails.
 */
def checkCompliance() {
    error notImplemented('Credential compliance checking')
}
