// SPDX-FileCopyrightText: 2025-2026 Thomas Vincent <thomasvincent@gmail.com>
// SPDX-License-Identifier: MIT

package com.github.thomasvincent.jenkinsscripts.credentials

import com.cloudbees.groovy.cps.NonCPS
import groovy.transform.CompileStatic

import java.security.SecureRandom

/**
 * Generates replacement secret values for {@link CredentialRotationManager}.
 */
@CompileStatic
final class SecureCredentialGenerator {

    private static final SecureRandom SECURE_RANDOM = new SecureRandom()
    static final String PASSWORD_CHARS = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789!@#\$%^&*()_+-="

    private SecureCredentialGenerator() {
    }

    /**
     * Returns a new value suited to the credential type.
     */
    @NonCPS
    static String forType(String type) {
        switch (type) {
            case 'PASSWORD':
                return securePassword()
            case 'API_KEY':
                return apiKey()
            case 'SECRET':
                return secret()
            default:
                return secret()
        }
    }

    /**
     * A 32-character password drawn from letters, digits and symbols.
     */
    @NonCPS
    static String securePassword() {
        def length = 32
        def chars = PASSWORD_CHARS
        def password = new StringBuilder()

        length.times {
            password.append(chars.charAt(SECURE_RANDOM.nextInt(chars.length())))
        }

        return password.toString()
    }

    /**
     * 32 random bytes, Base64-encoded with non-alphanumerics removed.
     */
    @NonCPS
    static String apiKey() {
        def bytes = new byte[32]
        SECURE_RANDOM.nextBytes(bytes)
        return bytes.encodeBase64().toString().replaceAll("[^A-Za-z0-9]", "")
    }

    @NonCPS
    static String secret() {
        return apiKey()
    }
}
