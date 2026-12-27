// SPDX-FileCopyrightText: 2026 Thomas Vincent
// SPDX-License-Identifier: MIT
package com.github.thomasvincent.jenkinsscripts.credentials

import com.cloudbees.groovy.cps.NonCPS
import com.cloudbees.plugins.credentials.CredentialsScope
import com.cloudbees.plugins.credentials.common.StandardCredentials
import com.cloudbees.plugins.credentials.impl.UsernamePasswordCredentialsImpl
import groovy.transform.CompileStatic
import jenkins.security.HMACConfidentialKey
import org.jenkinsci.plugins.plaincredentials.impl.StringCredentialsImpl

/**
 * Builds the credential that a rotation stores: the ID, description and scope of the current one
 * with the secret of the source.
 */
@CompileStatic
final class CredentialReplacement {

    private CredentialReplacement() {
    }

    /**
     * @throws IllegalArgumentException when the types differ or are not supported, the secret is
     *         unchanged, or the copy would open a system-only secret to jobs
     */
    @NonCPS
    static StandardCredentials of(StandardCredentials current, StandardCredentials source) {
        if (current.class != source.class) {
            throw new IllegalArgumentException("'${current.id}' and '${source.id}' are not the same type of credential")
        }
        // Jobs cannot read a SYSTEM credential. Copied into a GLOBAL one, any job could.
        if (source.scope == CredentialsScope.SYSTEM && current.scope != CredentialsScope.SYSTEM) {
            throw new IllegalArgumentException("'${source.id}' has system scope, so its secret cannot go into '${current.id}'")
        }
        // Exact classes only: rebuilding a subclass as its parent would drop fields.
        if (current.class == UsernamePasswordCredentialsImpl) {
            UsernamePasswordCredentialsImpl old = (UsernamePasswordCredentialsImpl) current
            UsernamePasswordCredentialsImpl fresh = (UsernamePasswordCredentialsImpl) source
            requireNewSecret(old.password.plainText, fresh.password.plainText, current.id, source.id)
            UsernamePasswordCredentialsImpl replacement = new UsernamePasswordCredentialsImpl(
                old.scope, old.id, old.description, fresh.username, fresh.password.plainText)
            // Keep the name hidden when either side hides it.
            replacement.usernameSecret = old.usernameSecret || fresh.usernameSecret
            return replacement
        }
        if (current.class == StringCredentialsImpl) {
            StringCredentialsImpl old = (StringCredentialsImpl) current
            StringCredentialsImpl fresh = (StringCredentialsImpl) source
            requireNewSecret(old.secret.plainText, fresh.secret.plainText, current.id, source.id)
            return new StringCredentialsImpl(old.scope, old.id, old.description, fresh.secret)
        }
        throw new IllegalArgumentException("Only passwords and secret text can be rotated, not '${current.id}'")
    }

    /**
     * Keyed hash that tells whether a credential still holds the same user name and secret. The key
     * stays on the controller. Null for a type that cannot be rotated.
     */
    @NonCPS
    static String mark(StandardCredentials credential) {
        HMACConfidentialKey key = new HMACConfidentialKey(CredentialHistory, 'mark')
        if (credential instanceof UsernamePasswordCredentialsImpl) {
            UsernamePasswordCredentialsImpl login = (UsernamePasswordCredentialsImpl) credential
            return key.mac("${login.username.length()}:${login.username}:${login.password.plainText}".toString())
        }
        return credential instanceof StringCredentialsImpl ?
            key.mac(((StringCredentialsImpl) credential).secret.plainText) : null
    }

    @NonCPS
    static boolean usernameDiffers(StandardCredentials current, StandardCredentials source) {
        return current instanceof UsernamePasswordCredentialsImpl && source instanceof UsernamePasswordCredentialsImpl &&
            ((UsernamePasswordCredentialsImpl) current).username != ((UsernamePasswordCredentialsImpl) source).username
    }

    @NonCPS
    private static void requireNewSecret(String old, String fresh, String id, String sourceId) {
        if (!fresh) {
            throw new IllegalArgumentException("'${sourceId}' holds no secret")
        }
        if (old == fresh) {
            throw new IllegalArgumentException("'${id}' already holds the secret of '${sourceId}'")
        }
    }
}
