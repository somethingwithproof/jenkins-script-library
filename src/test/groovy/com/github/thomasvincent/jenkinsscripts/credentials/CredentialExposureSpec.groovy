// SPDX-FileCopyrightText: 2026 Thomas Vincent
// SPDX-License-Identifier: MIT
package com.github.thomasvincent.jenkinsscripts.credentials

import com.cloudbees.plugins.credentials.Credentials
import com.cloudbees.plugins.credentials.CredentialsStore
import hudson.util.Secret
import spock.lang.Specification

import java.lang.reflect.Modifier

/** A Pipeline can call every method here, private ones included, so none may hand out a credential. */
class CredentialExposureSpec extends Specification {

    def "#type.simpleName is final and gives no credential to a caller who has none"() {
        expect:
        Modifier.isFinal(type.modifiers)
        type.declaredMethods.findAll { exposes(it.genericReturnType) && !it.parameterTypes.any { exposes(it) } }*.name == []
        type.declaredFields.findAll { exposes(it.genericType) }*.name == []

        where:
        type << [CredentialGuard, CredentialHistory, CredentialPolicy, CredentialReplacement, CredentialRotationManager,
                 CredentialUsage, CredentialVault]
    }

    private static boolean exposes(java.lang.reflect.Type type) {
        if (type instanceof Class) {
            return [Credentials, CredentialsStore, Secret].any { it.isAssignableFrom(type) }
        }
        return type instanceof java.lang.reflect.ParameterizedType && type.actualTypeArguments.any { exposes(it) }
    }
}
