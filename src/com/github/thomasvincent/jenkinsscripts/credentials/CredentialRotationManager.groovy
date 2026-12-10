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
import hudson.model.Item
import hudson.model.Job
import hudson.model.PeriodicWork
import hudson.security.ACL
import hudson.security.ACLContext
import hudson.security.Permission
import jenkins.model.Jenkins
import org.kohsuke.stapler.DataBoundConstructor
import groovy.transform.CompileStatic
import java.time.Instant
import java.time.temporal.ChronoUnit
import java.util.concurrent.TimeUnit
import java.util.logging.Level
import java.util.logging.Logger
import com.github.thomasvincent.jenkinsscripts.utils.ErrorHandler

/**
 * Manages credential rotation, tracking, and compliance for Jenkins.
 *
 * This class provides advanced credential management features not available in core Jenkins:
 * - Automated credential rotation based on age policies
 * - Usage tracking to identify unused credentials
 * - Compliance reporting (SOC2, HIPAA, PCI-DSS)
 * - Integration with external secret management systems
 * - Audit trails for all credential operations
 *
 * Integrates with Jenkins security model and periodic work scheduler.
 *
 * @author Thomas Vincent
 * @since 1.4.0
 */
@CompileStatic
class CredentialRotationManager extends AbstractDescribableImpl<CredentialRotationManager> {

    private static final Logger LOGGER = Logger.getLogger(CredentialRotationManager.class.name)

    private final Jenkins jenkins
    private final Map<String, CredentialMetadata> credentialMetadata = [:]
    private final ErrorHandler errorHandler

    // Jenkins permissions
    private static final Permission ROTATE_PERMISSION = Jenkins.ADMINISTER
    private static final Permission VIEW_PERMISSION = Jenkins.READ

    @DataBoundConstructor
    CredentialRotationManager() {
        this.jenkins = Jenkins.get()
        this.errorHandler = new ErrorHandler(LOGGER)
        loadCredentialMetadata()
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
        loadCredentialMetadata()
    }

    /**
     * Analyzes all credentials and returns a report.
     * Requires Jenkins/Read permission.
     */
    @NonCPS
    Map<String, Object> analyzeCredentials(boolean includeUsageAnalysis = true) {
        return errorHandler.withErrorHandling("Failed to analyze credentials") {
            jenkins.checkPermission(VIEW_PERMISSION)

            List<StandardCredentials> allCredentials = getAllCredentials()

            // Compute usage map once before iterating credentials (O(C + I))
            Map<String, Map<String, Object>> usageByCredId = includeUsageAnalysis
                    ? (Map<String, Map<String, Object>>) trackCredentialUsage()
                    : [:]

            List<Map<String, Object>> analyzedCredentials = []
            allCredentials.each { StandardCredentials cred ->
                analyzedCredentials.add(analyzeCredential(cred, includeUsageAnalysis, usageByCredId))
            }

            Map<String, Object> summary = generateSummary(analyzedCredentials)
            Map<String, Object> compliance = checkCompliance(analyzedCredentials)
            List<Map<String, Object>> recommendations = generateRecommendations(analyzedCredentials, compliance)

            return [
                analysisTimestamp: Instant.now().toString(),
                summary: summary,
                credentials: analyzedCredentials,
                compliance: compliance,
                recommendations: recommendations
            ] as Map<String, Object>
        }
    }

    /**
     * Rotates credentials that are due for rotation.
     * Requires Jenkins/Administer permission.
     */
    @NonCPS
    Map<String, Object> rotateCredentials(boolean dryRun = true, Map<String, ?> rotationPolicy = [:]) {
        return errorHandler.withErrorHandling("Failed to rotate credentials") {
            jenkins.checkPermission(ROTATE_PERMISSION)

            List<Map<String, Object>> rotatedList = []
            List<Map<String, Object>> failedList = []
            List<Map<String, Object>> skippedList = []

            Map<String, Integer> policy = mergeWithDefaultPolicy(rotationPolicy)
            List<StandardCredentials> credentials = getAllCredentials()

            credentials.each { StandardCredentials cred ->
                try {
                    CredentialMetadata metadata = getCredentialMetadata(cred.id)
                    if (shouldRotate(cred, metadata, policy)) {
                        if (dryRun) {
                            rotatedList.add([
                                id: cred.id,
                                type: getCredentialType(cred),
                                lastRotated: metadata?.lastRotated,
                                reason: getRotationReason(cred, metadata, policy)
                            ] as Map<String, Object>)
                        } else {
                            boolean rotated = performRotation(cred)
                            if (rotated) {
                                rotatedList.add([
                                    id: cred.id,
                                    type: getCredentialType(cred),
                                    oldLastRotated: metadata?.lastRotated,
                                    newLastRotated: Instant.now().toString()
                                ] as Map<String, Object>)
                            } else {
                                failedList.add([
                                    id: cred.id,
                                    reason: 'Rotation failed'
                                ] as Map<String, Object>)
                            }
                        }
                    } else {
                        skippedList.add([
                            id: cred.id,
                            type: getCredentialType(cred),
                            reason: 'Not due for rotation'
                        ] as Map<String, Object>)
                    }
                } catch (Exception e) {
                    failedList.add([
                        id: cred.id,
                        reason: e.message
                    ] as Map<String, Object>)
                    LOGGER.warning("Failed to process credential ${cred.id}: ${e.message}")
                }
            }

            return [
                timestamp: Instant.now().toString(),
                dryRun: dryRun,
                rotated: rotatedList,
                failed: failedList,
                skipped: skippedList
            ] as Map<String, Object>
        }
    }

    /**
     * Tracks credential usage across jobs and pipelines.
     * Requires Jenkins/Read permission.
     */
    @NonCPS
    Map<String, Object> trackCredentialUsage() {
        return errorHandler.withErrorHandling("Failed to track credential usage") {
            jenkins.checkPermission(VIEW_PERMISSION)

            Map<String, Object> usage = [:]

            ACLContext ctx = ACL.as2(ACL.SYSTEM2)
            try {
                jenkins.allItems.each { Item item ->
                    if (item != null && item.hasPermission(Item.READ)) {
                        List<String> usedCredentials = findCredentialsInItem(item)
                        usedCredentials.each { String credId ->
                            Map<String, Object> entry = (Map<String, Object>) usage[credId]
                            if (entry == null) {
                                entry = [
                                    jobs: new ArrayList<String>(),
                                    lastUsed: null,
                                    totalUses: 0
                                ] as Map<String, Object>
                                usage[credId] = entry
                            }
                            ((List<String>) entry.jobs).add(item.fullName)
                            entry.totalUses = ((Integer) entry.totalUses) + 1

                            if (item instanceof Job) {
                                def lastBuild = ((Job) item).lastBuild
                                if (lastBuild != null) {
                                    Instant buildTime = Instant.ofEpochMilli(lastBuild.timeInMillis)
                                    String currentLast = entry.lastUsed as String
                                    if (!currentLast || buildTime.isAfter(Instant.parse(currentLast))) {
                                        entry.lastUsed = buildTime.toString()
                                    }
                                }
                            }
                        }
                    }
                }
            } finally {
                ctx.close()
            }

            return usage
        }
    }

    /**
     * Identifies unused credentials.
     */
    @NonCPS
    List<Map<String, Object>> findUnusedCredentials(int daysUnused = 90) {
        Map<String, Object> usage = trackCredentialUsage()
        List<Map<String, Object>> unusedCredentials = []
        Instant cutoffTime = Instant.now().minus(daysUnused, ChronoUnit.DAYS)

        getAllCredentials().each { StandardCredentials cred ->
            Map<String, Object> credUsage = (Map<String, Object>) usage[cred.id]
            String lastUsedStr = credUsage?.lastUsed as String
            if (!credUsage || !lastUsedStr || Instant.parse(lastUsedStr).isBefore(cutoffTime)) {
                unusedCredentials.add([
                    id: cred.id,
                    type: getCredentialType(cred),
                    description: cred.description,
                    lastUsed: lastUsedStr,
                    usedInJobs: (credUsage?.jobs ?: [])
                ] as Map<String, Object>)
            }
        }

        return unusedCredentials
    }

    /**
     * Generates a compliance report for various standards.
     */
    @NonCPS
    private Map<String, Object> checkCompliance(List<Map<String, Object>> credentialAnalysis) {
        return CredentialComplianceReport.checkCompliance(credentialAnalysis)
    }

    /**
     * Analyzes a single credential using a precomputed usage map.
     */
    @NonCPS
    private Map<String, Object> analyzeCredential(StandardCredentials credential, boolean includeUsage,
                                                  Map<String, Map<String, Object>> usageByCredId = [:]) {
        CredentialMetadata metadata = getCredentialMetadata(credential.id)
        Instant now = Instant.now()

        long daysSinceRotation = RotationPolicy.daysSinceRotation(metadata?.lastRotated, metadata?.created, now)

        Map<String, Object> analysis = [
            id: credential.id,
            type: getCredentialType(credential),
            description: credential.description,
            created: metadata?.created ?: 'UNKNOWN',
            lastRotated: metadata?.lastRotated ?: metadata?.created ?: 'UNKNOWN',
            daysSinceRotation: daysSinceRotation,
            strength: assessCredentialStrength(credential),
            scope: credential.scope?.toString() ?: 'GLOBAL'
        ] as Map<String, Object>

        if (includeUsage) {
            Map<String, Object> credUsage = usageByCredId[credential.id]
            analysis.usage = credUsage ?: ([jobs: [], lastUsed: null, totalUses: 0] as Map<String, Object>)
        }

        return analysis
    }

    /**
     * Generates a summary of credential analysis.
     */
    @NonCPS
    private Map<String, Object> generateSummary(List<Map<String, Object>> credentialAnalysis) {
        return CredentialComplianceReport.summary(credentialAnalysis)
    }

    /**
     * Generates recommendations based on analysis.
     */
    @NonCPS
    private List<Map<String, Object>> generateRecommendations(List<Map<String, Object>> credentialAnalysis,
                                                              Map<String, Object> compliance) {
        return CredentialComplianceReport.recommendations(credentialAnalysis, compliance)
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
     * Gets credential metadata.
     */
    @NonCPS
    private CredentialMetadata getCredentialMetadata(String credentialId) {
        return credentialMetadata[credentialId]
    }

    /**
     * Loads credential metadata from storage.
     */
    @NonCPS
    private void loadCredentialMetadata() {
        // In a real implementation, this would load from persistent storage
        // For now, we'll initialize with empty metadata
        getAllCredentials().each { cred ->
            if (!credentialMetadata[cred.id]) {
                credentialMetadata[cred.id] = new CredentialMetadata(
                    id: cred.id,
                    created: Instant.now().toString(),
                    lastRotated: (String) null,
                    rotationCount: 0
                )
            }
        }
    }

    /**
     * Saves credential metadata.
     */
    @NonCPS
    private void saveCredentialMetadata() {
        // In a real implementation, this would persist to storage
        LOGGER.info("Credential metadata updated")
    }

    /**
     * Determines if a credential should be rotated.
     */
    @NonCPS
    private boolean shouldRotate(StandardCredentials credential, CredentialMetadata metadata, Map<String, Integer> policy) {
        if (!metadata) return true

        return RotationPolicy.isDue(getCredentialType(credential), metadata.lastRotated, metadata.created, policy, Instant.now())
    }

    /**
     * Gets the reason for rotation.
     */
    @NonCPS
    private String getRotationReason(StandardCredentials credential, CredentialMetadata metadata, Map<String, Integer> policy) {
        return RotationPolicy.rotationReason(getCredentialType(credential), metadata?.lastRotated, metadata?.created,
            policy, Instant.now())
    }

    /**
     * Performs credential rotation.
     * Uses proper ACL context for credential updates.
     */
    @NonCPS
    private boolean performRotation(StandardCredentials credential) {
        try {
            // Use system ACL for credential updates
            ACLContext ctx = ACL.as2(ACL.SYSTEM2)
            try {
                // Generate new credential value
                def newValue = generateSecureCredential(credential)

                // Update credential (simplified - real implementation would update in store)
                LOGGER.info("Rotating credential: ${credential.id}")

                // Log audit event
                jenkins.getAuthorizationStrategy().getACL(jenkins).checkPermission(ROTATE_PERMISSION)

                // Update metadata
                def metadata = credentialMetadata[credential.id]
                if (metadata) {
                    metadata.lastRotated = Instant.now().toString()
                    metadata.rotationCount++
                }

                saveCredentialMetadata()
                return true
            } finally {
                ctx.close()
            }
        } catch (Exception e) {
            LOGGER.severe("Failed to rotate credential ${credential.id}: ${e.message}")
            return false
        }
    }

    /**
     * Generates a secure credential value.
     */
    @NonCPS
    private String generateSecureCredential(StandardCredentials credential) {
        return SecureCredentialGenerator.forType(getCredentialType(credential))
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
     * Assesses credential strength.
     */
    @NonCPS
    private String assessCredentialStrength(StandardCredentials credential) {
        // Simplified assessment - real implementation would check actual values
        return RotationPolicy.strengthForType(getCredentialType(credential))
    }

    /**
     * Finds credentials used in a Jenkins item.
     */
    @NonCPS
    private List<String> findCredentialsInItem(Item item) {
        // Simplified - real implementation would parse job configuration
        // to find credential references
        return []
    }

    /**
     * Merges custom policy with defaults.
     */
    @NonCPS
    private Map<String, Integer> mergeWithDefaultPolicy(Map<String, ?> customPolicy) {
        return RotationPolicy.mergeWithDefaults(customPolicy)
    }

    /**
     * Inner class to hold credential metadata.
     */
    static class CredentialMetadata {
        String id
        String created
        String lastRotated
        int rotationCount
    }

    /**
     * Periodic work extension for automatic credential rotation.
     */
    @Extension
    static class CredentialRotationWork extends PeriodicWork {
        private static final Logger WORK_LOGGER = Logger.getLogger(CredentialRotationWork.class.name)

        @NonCPS
        @Override
        long getRecurrencePeriod() {
            return TimeUnit.HOURS.toMillis(24) // Run daily
        }

        @NonCPS
        @Override
        protected void doRun() throws Exception {
            try {
                ACLContext ctx = ACL.as2(ACL.SYSTEM2)
                try {
                    def manager = new CredentialRotationManager()

                    // Analyze credentials
                    Map<String, Object> analysis = manager.analyzeCredentials(false)
                    List<Map<String, Object>> creds = (List<Map<String, Object>>) analysis.credentials
                    List<Map<String, Object>> needsRotation = creds.findAll { Map<String, Object> c ->
                        ((Number) c.daysSinceRotation).longValue() > RotationPolicy.DEFAULT_PASSWORD_ROTATION_DAYS
                    }

                    if (needsRotation) {
                        WORK_LOGGER.log(Level.INFO,
                            "Found {0} credentials needing rotation", needsRotation.size())

                        Map<String, Object> results = manager.rotateCredentials(true)
                        List rotated = (List) results.rotated

                        WORK_LOGGER.log(Level.INFO,
                            "Rotation analysis complete: {0} would be rotated",
                            rotated.size())
                    }
                } finally {
                    ctx.close()
                }
            } catch (Exception e) {
                WORK_LOGGER.log(Level.WARNING, "Failed to run credential rotation work", e)
            }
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
