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

package com.github.thomasvincent.jenkinsscripts.credentials

import com.cloudbees.groovy.cps.NonCPS
import com.github.thomasvincent.jenkinsscripts.utils.ErrorHandler
import groovy.transform.CompileStatic
import hudson.Extension
import hudson.model.AbstractDescribableImpl
import org.kohsuke.stapler.DataBoundConstructor

import java.time.Instant
import java.time.temporal.ChronoUnit
import java.util.logging.Logger

/**
 * Lists, checks and rotates the system credentials in the global domain.
 *
 * Folder credentials and other domains are left out. Dates come from two records: the uses that
 * plugins report to Jenkins ({@link CredentialUsage}) and the rotations done here
 * ({@link CredentialHistory}). A date that neither holds is reported as unknown.
 *
 * Everything except the plain list needs Overall/Administer and refuses builds that run as the
 * system user, as {@link CredentialGuard} describes. {@link CredentialVault} makes those checks.
 *
 * @author Thomas Vincent
 * @since 1.4.0
 */
@CompileStatic
final class CredentialRotationManager extends AbstractDescribableImpl<CredentialRotationManager> {

    private static final Logger LOGGER = Logger.getLogger(CredentialRotationManager.name)

    private final ErrorHandler errorHandler = new ErrorHandler(LOGGER)

    @DataBoundConstructor
    CredentialRotationManager() {
    }

    /**
     * Lists the credentials with their type, description and scope, and counts them by type.
     * Requires Credentials/View permission.
     *
     * @param includeUsage add lastRotated, lastUsed and usedBy. Requires Overall/Administer
     */
    @NonCPS
    Map<String, Object> analyzeCredentials(boolean includeUsage = false) {
        return errorHandler.withErrorHandling('Failed to analyze credentials') {
            List<Map<String, Object>> credentials = CredentialVault.list(includeUsage)
            Map<String, Integer> byType = [:]
            for (Map<String, Object> credential : credentials) {
                String type = credential.type as String
                byType[type] = (byType[type] ?: 0) + 1
            }

            return [
                analysisTimestamp: Instant.now().toString(),
                summary: [totalCredentials: credentials.size(), byType: byType],
                credentials: credentials
            ] as Map<String, Object>
        }
    }

    /**
     * Lists credentials without a recorded use in the last days. Review each one before you delete
     * it, for the reasons in {@link CredentialUsage}.
     */
    @NonCPS
    List<Map<String, Object>> findUnusedCredentials(int days = 90) {
        if (days < 0) {
            throw new IllegalArgumentException('days must not be negative')
        }
        return errorHandler.withErrorHandling('Failed to find unused credentials') {
            Instant cutoff = Instant.now().minus(days, ChronoUnit.DAYS)
            return CredentialVault.list(true).findAll { Map<String, Object> credential ->
                credential.lastUsed == null || Instant.parse(credential.lastUsed as String).isBefore(cutoff)
            }
        }
    }

    /**
     * Checks every credential against limits the caller sets, as {@link CredentialPolicy} describes.
     *
     * @param limits maxAgeDays, maxUnusedDays, or both
     */
    @NonCPS
    Map<String, Object> checkPolicy(Map<String, ?> limits) {
        return errorHandler.withErrorHandling('Failed to check the credential policy') {
            return CredentialPolicy.check(CredentialVault.list(true), limits, Instant.now())
        }
    }

    /**
     * Replaces the secret of one credential with the secret of another, so that the new value never
     * appears in a script. Change it on the target system first. The source stays in place.
     *
     * @param id credential to update
     * @param sourceId credential that holds the new secret (and user name)
     * @param dryRun check everything and change nothing
     * @return id, from, type, dryRun, usernameChanged, rotated, and after a rotation rotatedAt
     *         (plus historySaved: false when that date could not be saved)
     */
    @NonCPS
    Map<String, Object> rotateCredential(String id, String sourceId, boolean dryRun = true) {
        return errorHandler.withErrorHandling('Failed to rotate credential') {
            return CredentialVault.rotate(id, sourceId, dryRun)
        }
    }

    /**
     * Descriptor for configuration.
     */
    @Extension
    static class DescriptorImpl extends hudson.model.Descriptor<CredentialRotationManager> {
        @NonCPS
        @Override
        String getDisplayName() {
            return 'Credential Rotation Manager'
        }
    }
}
