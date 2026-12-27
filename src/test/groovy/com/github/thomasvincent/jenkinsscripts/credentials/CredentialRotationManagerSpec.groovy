/*
 * MIT License
 *
 * Copyright (c) 2023-2026 Thomas Vincent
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

import com.cloudbees.plugins.credentials.CredentialsProvider
import com.cloudbees.plugins.credentials.CredentialsScope
import com.cloudbees.plugins.credentials.common.StandardCredentials
import hudson.security.AccessDeniedException3
import jenkins.model.Jenkins
import org.springframework.security.authentication.TestingAuthenticationToken
import spock.lang.Specification

class CredentialRotationManagerSpec extends Specification {

    static class TestableCredentialRotationManager extends CredentialRotationManager {
        List<StandardCredentials> stubCredentials
        boolean storeRead = false

        TestableCredentialRotationManager(Jenkins jenkins, List<StandardCredentials> creds) {
            super(jenkins)
            this.stubCredentials = creds
        }

        @Override
        protected List<StandardCredentials> getAllCredentials() {
            storeRead = true
            return stubCredentials
        }
    }

    private StandardCredentials credential(String credentialId) {
        return Mock(StandardCredentials) {
            getId() >> credentialId
            getDescription() >> "Test credential ${credentialId}"
            getScope() >> CredentialsScope.SYSTEM
        }
    }

    def "an empty store gives an empty inventory"() {
        when:
        Map<String, Object> analysis = new TestableCredentialRotationManager(Mock(Jenkins), []).analyzeCredentials()

        then:
        analysis.summary == [totalCredentials: 0, byType: [:]]
        analysis.credentials == []
    }

    def "the inventory lists known facts and no age, usage or compliance verdict"() {
        given:
        def manager = new TestableCredentialRotationManager(Mock(Jenkins), [credential('a'), credential('b')])

        when:
        Map<String, Object> analysis = manager.analyzeCredentials()

        then:
        analysis.keySet() == ['analysisTimestamp', 'summary', 'credentials'] as Set
        analysis.summary == [totalCredentials: 2, byType: [OTHER: 2]]
        analysis.credentials[0] == [id: 'a', type: 'OTHER', description: 'Test credential a', scope: 'SYSTEM']
        analysis.credentials*.id == ['a', 'b']
    }

    def "listing is refused without the credential view permission"() {
        given:
        Jenkins jenkins = Mock(Jenkins) {
            checkPermission(CredentialsProvider.VIEW) >> {
                throw new AccessDeniedException3(new TestingAuthenticationToken('reader', ''), CredentialsProvider.VIEW)
            }
        }
        def manager = new TestableCredentialRotationManager(jenkins, [credential('a')])

        when:
        manager.analyzeCredentials()

        then:
        RuntimeException e = thrown()
        e.cause instanceof AccessDeniedException3
        !manager.storeRead
    }

    def "#feature throws instead of reporting a result"() {
        given:
        def manager = new TestableCredentialRotationManager(Mock(Jenkins), [credential('a')])

        when:
        action.call(manager)

        then:
        UnsupportedOperationException e = thrown()
        e.message.contains('not implemented')

        where:
        feature            | action
        'rotation'         | { it.rotateCredentials(false) }
        'rotation preview' | { it.rotateCredentials(true, [PASSWORD: 1]) }
        'unused search'    | { it.findUnusedCredentials(30) }
        'usage tracking'   | { it.trackCredentialUsage() }
        'usage analysis'   | { it.analyzeCredentials(true) }
    }
}
