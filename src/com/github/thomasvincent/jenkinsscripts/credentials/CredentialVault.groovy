// SPDX-FileCopyrightText: 2026 Thomas Vincent
// SPDX-License-Identifier: MIT
package com.github.thomasvincent.jenkinsscripts.credentials

import com.cloudbees.groovy.cps.NonCPS
import com.cloudbees.plugins.credentials.Credentials
import com.cloudbees.plugins.credentials.CredentialsProvider
import com.cloudbees.plugins.credentials.CredentialsScope
import com.cloudbees.plugins.credentials.CredentialsStore
import com.cloudbees.plugins.credentials.SystemCredentialsProvider
import com.cloudbees.plugins.credentials.common.StandardCredentials
import com.cloudbees.plugins.credentials.domains.Domain
import com.cloudbees.plugins.credentials.impl.UsernamePasswordCredentialsImpl
import groovy.transform.CompileStatic
import hudson.security.ACL
import hudson.security.ACLContext
import jenkins.model.Jenkins
import org.jenkinsci.plugins.plaincredentials.impl.StringCredentialsImpl

import java.time.Instant
import java.util.logging.Level
import java.util.logging.Logger

/**
 * The only class that reads or changes the system credentials in the global domain.
 *
 * Any Pipeline can call any method of a trusted library, private ones included. Two rules follow.
 * A method that starts work checks the caller itself, before it switches to the system user. And no
 * method returns or stores a credential or a credential store: they return names, dates and hashes.
 * A method that takes a credential needs no check, because a sandboxed job has none to pass.
 */
@CompileStatic
final class CredentialVault {

    private static final Logger LOGGER = Logger.getLogger(CredentialVault.name)

    private CredentialVault() {
    }

    /**
     * @param includeUsage add lastRotated, lastUsed and usedBy, which only administrators may see
     * @throws IllegalStateException without a system store, since an empty list could pass a check
     */
    @NonCPS
    static List<Map<String, Object>> list(boolean includeUsage) {
        Map<String, Map<String, String>> history = [:]
        if (includeUsage) {
            CredentialGuard.requireAdministrator()
            history = new CredentialHistory().read()
        } else {
            Jenkins.get().checkPermission(CredentialsProvider.VIEW)
        }

        ACLContext ctx = ACL.as2(ACL.SYSTEM2)
        try {
            for (CredentialsStore store : CredentialsProvider.lookupStores(Jenkins.get())) {
                if (!(store.provider instanceof SystemCredentialsProvider.ProviderImpl)) {
                    continue
                }
                List<Map<String, Object>> described = []
                for (Credentials credential : store.getCredentials(Domain.global())) {
                    if (credential instanceof StandardCredentials) {
                        described.add(describe((StandardCredentials) credential, includeUsage, history))
                    }
                }
                return described
            }
        } finally {
            ctx.close()
        }
        throw new IllegalStateException('Jenkins has no system credential store')
    }

    /** See {@link CredentialRotationManager#rotateCredential}. */
    @NonCPS
    static Map<String, Object> rotate(String id, String sourceId, boolean dryRun) {
        CredentialGuard.requireAdministrator()
        boolean build = CredentialGuard.runsAsSystem()
        CredentialHistory history = new CredentialHistory()
        if (!id || !sourceId || id == sourceId) {
            throw new IllegalArgumentException('Name two different credentials: the one to rotate and the source')
        }

        ACLContext ctx = ACL.as2(ACL.SYSTEM2)
        try {
            // The provider is one object for the whole controller. A class here is not: every build
            // loads its own copy of the library.
            synchronized (SystemCredentialsProvider.instance) {
                CredentialsStore store = null
                for (CredentialsStore candidate : CredentialsProvider.lookupStores(Jenkins.get())) {
                    if (candidate.provider instanceof SystemCredentialsProvider.ProviderImpl) {
                        store = candidate
                    }
                }
                StandardCredentials current = null
                StandardCredentials source = null
                for (Credentials credential : store?.getCredentials(Domain.global())) {
                    if (credential instanceof StandardCredentials) {
                        String name = ((StandardCredentials) credential).id
                        current = name == id ? (StandardCredentials) credential : current
                        source = name == sourceId ? (StandardCredentials) credential : source
                    }
                }
                if (current == null || source == null) {
                    String missing = current == null ? id : sourceId
                    throw new IllegalArgumentException("No system credential '${missing}' in the global domain")
                }
                // Jobs cannot read these, so a job must not decide where their secrets go.
                if (build && (current.scope == CredentialsScope.SYSTEM || source.scope == CredentialsScope.SYSTEM)) {
                    throw new SecurityException('A build cannot rotate credentials with system scope. Use the script console')
                }
                return replace(store, current, source, history, dryRun)
            }
        } finally {
            ctx.close()
        }
    }

    @NonCPS
    private static Map<String, Object> replace(CredentialsStore store, StandardCredentials current,
                                               StandardCredentials source, CredentialHistory history, boolean dryRun) {
        StandardCredentials replacement = CredentialReplacement.of(current, source)
        Map<String, Object> result = [
            id: current.id,
            from: source.id,
            type: typeOf(current),
            dryRun: dryRun,
            usernameChanged: CredentialReplacement.usernameDiffers(current, source),
            rotated: false
        ] as Map<String, Object>
        // Read first: a history that cannot be read also stops the preview.
        String lastUsed = lastUse(CredentialUsage.of(current, Jenkins.get()), history.read()[current.id])
        if (dryRun) {
            return result
        }

        save(store, current, replacement)
        String now = Instant.now().toString()
        result.rotated = true
        result.rotatedAt = now
        LOGGER.info("Rotated credential ${current.id} from ${source.id}")
        try {
            history.record(current.id, now, lastUsed, CredentialReplacement.mark(replacement))
        } catch (Exception e) {
            // The secret has changed, so this must not look like a failed rotation.
            LOGGER.log(Level.WARNING, "Rotated credential ${current.id}, but could not save the date", e)
            result.historySaved = false
        }
        return result
    }

    @NonCPS
    private static void save(CredentialsStore store, StandardCredentials current, StandardCredentials replacement) {
        try {
            if (store.updateCredentials(Domain.global(), current, replacement)) {
                return
            }
        } catch (Exception e) {
            // Jenkins changes its memory before it saves. Jobs must not go on with a secret that the
            // next restart would take back.
            restore(store, current, replacement)
            throw new IllegalStateException("Jenkins could not save credential ${current.id}. It keeps the old secret", e)
        }
        throw new IllegalStateException("Jenkins did not update credential ${current.id}")
    }

    @NonCPS
    private static void restore(CredentialsStore store, StandardCredentials current, StandardCredentials replacement) {
        try {
            store.updateCredentials(Domain.global(), replacement, current)
        } catch (Exception e) {
            // Expected while the disk refuses writes. The memory holds the old secret again.
            LOGGER.log(Level.FINE, "Could not save credential ${current.id} after restoring it", e)
        }
        for (Credentials credential : store.getCredentials(Domain.global())) {
            if (credential.is(current)) {
                return
            }
        }
        throw new IllegalStateException("Jenkins could not save credential ${current.id} and still uses the new " +
            'secret until it restarts')
    }

    @NonCPS
    private static Map<String, Object> describe(StandardCredentials credential, boolean includeUsage,
                                                Map<String, Map<String, String>> history) {
        Map<String, Object> entry = [
            id: credential.id,
            type: typeOf(credential),
            description: credential.description,
            scope: credential.scope?.toString() ?: 'GLOBAL'
        ] as Map<String, Object>
        if (includeUsage) {
            Map<String, String> past = history[credential.id]
            Map<String, Object> usage = CredentialUsage.of(credential, Jenkins.get())
            boolean unchanged = past?.mark && past.mark == CredentialReplacement.mark(credential)
            entry.lastRotated = unchanged ? past.rotatedAt : null
            entry.lastUsed = lastUse(usage, past)
            entry.usedBy = usage.usedBy
        }
        return entry
    }

    /**
     * Jenkins files uses under the content of a credential, so a rotation starts a new record, and going
     * back to an old secret brings back its old one. The later date counts.
     */
    @NonCPS
    private static String lastUse(Map<String, Object> usage, Map<String, String> past) {
        String recorded = usage.lastUsed as String
        String before = past?.lastUsedBefore
        if (!recorded || !before) {
            return recorded ?: before
        }
        return Instant.parse(before).isAfter(Instant.parse(recorded)) ? before : recorded
    }

    @NonCPS
    private static String typeOf(StandardCredentials credential) {
        if (credential instanceof UsernamePasswordCredentialsImpl) {
            return 'PASSWORD'
        } else if (credential instanceof StringCredentialsImpl) {
            return 'SECRET'
        } else if (credential.class.name.contains('SSH')) {
            return 'SSH_KEY'
        } else if (credential.class.name.contains('Certificate')) {
            return 'CERTIFICATE'
        }
        return 'OTHER'
    }
}
