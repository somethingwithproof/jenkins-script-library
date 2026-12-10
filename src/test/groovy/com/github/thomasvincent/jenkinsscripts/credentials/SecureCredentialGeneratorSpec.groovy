// SPDX-FileCopyrightText: 2026 Thomas Vincent <thomasvincent@gmail.com>
// SPDX-License-Identifier: MIT

package com.github.thomasvincent.jenkinsscripts.credentials

import spock.lang.Specification

class SecureCredentialGeneratorSpec extends Specification {

    def "passwords are 32 characters from the allowed set"() {
        when:
        String password = SecureCredentialGenerator.securePassword()

        then:
        password.length() == 32
        password.every { SecureCredentialGenerator.PASSWORD_CHARS.contains(it) }
    }

    def "api keys and secrets are alphanumeric Base64 of 32 bytes"() {
        expect:
        [SecureCredentialGenerator.apiKey(), SecureCredentialGenerator.secret()].every { String key ->
            key ==~ /[A-Za-z0-9]+/ && key.length() > 20 && key.length() <= 43
        }
    }

    def "forType picks a password for PASSWORD and a key otherwise"() {
        expect:
        SecureCredentialGenerator.forType('PASSWORD').length() == 32
        SecureCredentialGenerator.forType('API_KEY') ==~ /[A-Za-z0-9]+/
        SecureCredentialGenerator.forType('SSH_KEY') ==~ /[A-Za-z0-9]+/
    }

    def "successive values differ"() {
        expect:
        SecureCredentialGenerator.securePassword() != SecureCredentialGenerator.securePassword()
        SecureCredentialGenerator.apiKey() != SecureCredentialGenerator.apiKey()
    }
}
