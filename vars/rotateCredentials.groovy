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
import com.github.thomasvincent.jenkinsscripts.credentials.CredentialUsage

/**
 * Pipeline step that lists, checks and rotates the system credentials in the global domain.
 *
 * Usage in Pipeline:
 *
 * @Library('jenkins-script-library') _
 *
 * rotateCredentials()   // list credentials by type
 *
 * The rest works in builds only after an administrator starts Jenkins with the system property
 * com.github.thomasvincent.jenkinsscripts.credentials.allowInBuilds=true. That lets every job
 * author on the controller use it, so prefer the ManageCredentials script if you do not trust them all.
 *
 * // Credentials without a recorded use in 90 days. Review them before you delete any.
 * def candidates = rotateCredentials.findUnused(days: 90).credentials
 *
 * // Your own limits. "unknown" never counts as a pass.
 * def policy = rotateCredentials.checkPolicy(maxAgeDays: 180, maxUnusedDays: 90)
 *
 * // Put the secret of deploy-next into deploy. Without dryRun: false this only checks.
 * rotateCredentials.rotate(id: 'deploy', from: 'deploy-next', dryRun: false)
 */
def call(Map args = [:]) {
    String action = (args.action ?: 'analyze') as String

    try {
        switch (action.toLowerCase()) {
            case 'analyze':
                Map analysis = analyzeCredentialsNonCps(args.includeUsage == true)

                echo "[rotateCredentials] Total credentials: ${analysis.summary.totalCredentials}"
                echo "  By type: ${analysis.summary.byType}"

                return analysis

            case 'rotate':
                if (!args.id || !args.from) {
                    error 'rotate needs id (the credential to rotate) and from (the credential with the new secret)'
                }
                Map result = rotateCredentialNonCps(args.id as String, args.from as String, args.dryRun != false)

                echo "[rotateCredentials] ${result.rotated ? 'Rotated' : 'Would rotate'} ${result.id} from ${result.from}"
                if (result.usernameChanged) {
                    echo '  The user name changes too'
                }
                if (result.historySaved == false) {
                    echo '  WARNING: the rotation date could not be saved, so the age of this credential is not updated'
                }

                return result

            case 'unused':
                int days = (args.days == null ? 90 : args.days) as int
                List unused = findUnusedCredentialsNonCps(days)

                echo "[rotateCredentials] ${unused.size()} credentials have no recorded use in ${days} days"
                echo "  ${CredentialUsage.NOTE}"

                return [days: days, note: CredentialUsage.NOTE, credentials: unused]

            case 'policy':
                Map policy = checkPolicyNonCps([maxAgeDays: args.maxAgeDays, maxUnusedDays: args.maxUnusedDays])

                echo "[rotateCredentials] Policy ${policy.passed ? 'passed' : 'not passed'}: ${policy.summary}"

                return policy

            default:
                error "Unknown credential action: ${action}. Valid actions: analyze, rotate, unused, policy"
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
private Map analyzeCredentialsNonCps(boolean includeUsage) {
    return new CredentialRotationManager().analyzeCredentials(includeUsage)
}

@NonCPS
private Map rotateCredentialNonCps(String id, String from, boolean dryRun) {
    return new CredentialRotationManager().rotateCredential(id, from, dryRun)
}

@NonCPS
private List findUnusedCredentialsNonCps(int days) {
    return new CredentialRotationManager().findUnusedCredentials(days)
}

@NonCPS
private Map checkPolicyNonCps(Map limits) {
    return new CredentialRotationManager().checkPolicy(limits)
}

/**
 * List credentials (default action). includeUsage: true adds the last recorded use.
 */
def analyze(Map args = [:]) {
    return call(args + [action: 'analyze'])
}

/**
 * List credentials without a recorded use in the last days (default: 90).
 */
def findUnused(Map args = [:]) {
    return call(args + [action: 'unused'])
}

/**
 * Put the secret of one credential into another. Checks only, unless dryRun is false.
 */
def rotate(Map args = [:]) {
    return call(args + [action: 'rotate'])
}

/**
 * Check credentials against maxAgeDays, maxUnusedDays or both.
 */
def checkPolicy(Map args = [:]) {
    return call(args + [action: 'policy'])
}

/**
 * Removed: Jenkins cannot show SOX, HIPAA or PCI-DSS compliance. Always fails.
 */
def checkCompliance() {
    error 'checkCompliance is gone. Use checkPolicy(maxAgeDays:, maxUnusedDays:) with your own limits'
}
