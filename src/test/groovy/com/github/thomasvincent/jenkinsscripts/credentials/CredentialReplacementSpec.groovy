// SPDX-FileCopyrightText: 2026 Thomas Vincent
// SPDX-License-Identifier: MIT
package com.github.thomasvincent.jenkinsscripts.credentials

import com.cloudbees.plugins.credentials.CredentialsScope
import com.cloudbees.plugins.credentials.common.StandardCredentials
import com.cloudbees.plugins.credentials.impl.UsernamePasswordCredentialsImpl
import hudson.util.Secret
import org.jenkinsci.plugins.plaincredentials.impl.StringCredentialsImpl
import spock.lang.Specification

class CredentialReplacementSpec extends Specification {

    private static UsernamePasswordCredentialsImpl login(String id, String value, String username = 'app',
                                                         CredentialsScope scope = CredentialsScope.GLOBAL) {
        return new UsernamePasswordCredentialsImpl(scope, id, "about ${id}", username, value)
    }

    private static StringCredentialsImpl text(String id, String value, CredentialsScope scope = CredentialsScope.GLOBAL) {
        return new StringCredentialsImpl(scope, id, "about ${id}", Secret.fromString(value))
    }

    def "a login takes the new name and value and keeps everything else"() {
        given:
        UsernamePasswordCredentialsImpl current = login('a', 'one')
        current.usernameSecret = true
        UsernamePasswordCredentialsImpl source = login('b', 'two', 'app2')

        when:
        UsernamePasswordCredentialsImpl replacement = CredentialReplacement.of(current, source) as UsernamePasswordCredentialsImpl

        then:
        replacement.id == 'a'
        replacement.description == 'about a'
        replacement.scope == CredentialsScope.GLOBAL
        replacement.username == 'app2'
        replacement.password.plainText == 'two'
        replacement.usernameSecret
        CredentialReplacement.usernameDiffers(current, source)
    }

    def "secret text takes the new value and keeps everything else"() {
        when:
        StringCredentialsImpl replacement = CredentialReplacement.of(text('a', 'one'), text('b', 'two')) as StringCredentialsImpl

        then:
        [replacement.id, replacement.description, replacement.secret.plainText] == ['a', 'about a', 'two']
    }

    def "a system secret goes only into a system credential"() {
        expect:
        CredentialReplacement.of(text('a', 'one', CredentialsScope.SYSTEM), text('b', 'two', CredentialsScope.SYSTEM)).scope ==
            CredentialsScope.SYSTEM

        when:
        CredentialReplacement.of(text('a', 'one'), text('b', 'two', CredentialsScope.SYSTEM))

        then:
        IllegalArgumentException e = thrown()
        e.message.contains('system scope')
    }

    def "refuses #problem without repeating a secret"() {
        when:
        CredentialReplacement.of(current, source)

        then:
        IllegalArgumentException e = thrown()
        !e.message.contains('one-value')

        where:
        problem             | current                       | source
        'different types'   | login('a', 'one-value')       | text('b', 'two')
        'the same secret'   | login('a', 'one-value')       | login('b', 'one-value')
        'an empty secret'   | text('a', 'one-value')        | text('b', '')
        'other types'       | Stub(StandardCredentials)     | current
    }
}
