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
import com.cloudbees.plugins.credentials.CredentialsProvider
import com.cloudbees.plugins.credentials.CredentialsStore
import com.cloudbees.plugins.credentials.SystemCredentialsProvider
import com.cloudbees.plugins.credentials.common.StandardCredentials
import com.cloudbees.plugins.credentials.impl.UsernamePasswordCredentialsImpl
import com.cloudbees.plugins.credentials.domains.Domain
import org.jenkinsci.plugins.plaincredentials.impl.StringCredentialsImpl
import hudson.Extension
import hudson.model.AbstractDescribableImpl
import hudson.security.ACL
import hudson.security.ACLContext
import hudson.security.Permission
import jenkins.model.Jenkins
import org.kohsuke.stapler.DataBoundConstructor
import groovy.transform.CompileStatic
import java.time.Instant
import java.util.logging.Logger
import com.github.thomasvincent.jenkinsscripts.utils.ErrorHandler

/**
 * Lists the system credentials in the global domain by type.
 *
 * Rotation, usage tracking and compliance checks are not implemented. Jenkins records no
 * creation date or usage that covers every credential, and the library keeps no history of its
 * own, so any answer would be a guess. Those methods throw
 * {@link UnsupportedOperationException} rather than report a result.
 *
 * @author Thomas Vincent
 * @since 1.4.0
 */
@CompileStatic
class CredentialRotationManager extends AbstractDescribableImpl<CredentialRotationManager> {

    private static final Logger LOGGER = Logger.getLogger(CredentialRotationManager.class.name)

    private final Jenkins jenkins
    private final ErrorHandler errorHandler

    private static final Permission VIEW_PERMISSION = CredentialsProvider.VIEW

    @DataBoundConstructor
    CredentialRotationManager() {
        this(Jenkins.get())
    }

    /**
     * Constructor with provided Jenkins instance and default ErrorHandler.
     */
    CredentialRotationManager(Jenkins jenkins) {
        this(jenkins, new ErrorHandler(LOGGER))
    }

    /**
     * Constructor for testing with dependency injection.
     */
    CredentialRotationManager(Jenkins jenkins, ErrorHandler errorHandler) {
        this.jenkins = jenkins
        this.errorHandler = errorHandler
    }

    /**
     * Lists the credentials with their type, description and scope, and counts them by type.
     * Requires Credentials/View permission, because the list is read as the system user.
     *
     * @param includeUsageAnalysis must be false: usage tracking is not implemented
     */
    @NonCPS
    Map<String, Object> analyzeCredentials(boolean includeUsageAnalysis = false) {
        if (includeUsageAnalysis) {
            throw notImplemented('Credential usage tracking')
        }
        return errorHandler.withErrorHandling("Failed to analyze credentials") {
            jenkins.checkPermission(VIEW_PERMISSION)

            List<Map<String, Object>> credentials = []
            Map<String, Integer> byType = [:]
            getAllCredentials().each { StandardCredentials cred ->
                String type = getCredentialType(cred)
                byType[type] = (byType[type] ?: 0) + 1
                credentials.add([
                    id: cred.id,
                    type: type,
                    description: cred.description,
                    scope: cred.scope?.toString() ?: 'GLOBAL'
                ] as Map<String, Object>)
            }

            return [
                analysisTimestamp: Instant.now().toString(),
                summary: [totalCredentials: credentials.size(), byType: byType],
                credentials: credentials
            ] as Map<String, Object>
        }
    }

    /**
     * Not implemented, for a dry run too: without a known age, no credential can be shown as due.
     *
     * @throws UnsupportedOperationException always
     */
    @NonCPS
    Map<String, Object> rotateCredentials(boolean dryRun = true, Map<String, ?> rotationPolicy = [:]) {
        throw notImplemented('Credential rotation')
    }

    /**
     * Not implemented.
     *
     * @throws UnsupportedOperationException always
     */
    @NonCPS
    Map<String, Object> trackCredentialUsage() {
        throw notImplemented('Credential usage tracking')
    }

    /**
     * Not implemented.
     *
     * @throws UnsupportedOperationException always
     */
    @NonCPS
    List<Map<String, Object>> findUnusedCredentials(int daysUnused = 90) {
        throw notImplemented('Finding unused credentials')
    }

    @NonCPS
    private static UnsupportedOperationException notImplemented(String feature) {
        return new UnsupportedOperationException("${feature} is not implemented. No credential was checked or changed.")
    }

    /**
     * Gets all credentials from Jenkins.
     * Uses proper ACL context for system access.
     */
    @NonCPS
    protected List<StandardCredentials> getAllCredentials() {
        List<StandardCredentials> allCredentials = []

        ACLContext ctx = ACL.as2(ACL.SYSTEM2)
        try {
            Iterable<CredentialsStore> stores = CredentialsProvider.lookupStores(jenkins)
            if (stores != null) {
                for (CredentialsStore store : stores) {
                    if (store?.provider instanceof SystemCredentialsProvider.ProviderImpl) {
                        store.getCredentials(Domain.global()).each { cred ->
                            if (cred instanceof StandardCredentials) {
                                allCredentials.add((StandardCredentials) cred)
                            }
                        }
                    }
                }
            }
        } finally {
            ctx.close()
        }

        return allCredentials
    }

    /**
     * Gets the type of a credential.
     */
    @NonCPS
    private String getCredentialType(StandardCredentials credential) {
        if (credential instanceof UsernamePasswordCredentialsImpl) {
            return 'PASSWORD'
        } else if (credential instanceof StringCredentialsImpl) {
            return 'SECRET'
        } else if (credential.class.name.contains('SSH')) {
            return 'SSH_KEY'
        } else if (credential.class.name.contains('Certificate')) {
            return 'CERTIFICATE'
        } else {
            return 'OTHER'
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
            return "Credential Rotation Manager"
        }
    }
}
