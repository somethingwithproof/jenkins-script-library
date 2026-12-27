// SPDX-FileCopyrightText: 2026 Thomas Vincent
// SPDX-License-Identifier: MIT
package com.github.thomasvincent.jenkinsscripts.credentials

import com.cloudbees.plugins.credentials.CredentialsProvider
import com.cloudbees.plugins.credentials.CredentialsScope
import com.cloudbees.plugins.credentials.SystemCredentialsProvider
import com.cloudbees.plugins.credentials.domains.Domain
import hudson.FilePath
import hudson.model.User
import hudson.security.ACL
import hudson.security.AccessDeniedException3
import hudson.util.RemotingDiagnostics
import hudson.util.Secret
import jenkins.model.Jenkins
import org.jenkinsci.plugins.plaincredentials.impl.StringCredentialsImpl
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.jvnet.hudson.test.JenkinsRule
import org.jvnet.hudson.test.MockAuthorizationStrategy

import java.time.Instant
import java.time.temporal.ChronoUnit

import static org.junit.Assert.*

/** The credential tools against a real credential store, real permissions and the real system user. */
class CredentialToolsTest {
    @Rule public JenkinsRule controller = new JenkinsRule()

    private final CredentialRotationManager manager = new CredentialRotationManager()

    @Before void addCredentials() {
        controller.jenkins.securityRealm = controller.createDummySecurityRealm()
        controller.jenkins.authorizationStrategy = new MockAuthorizationStrategy()
            .grant(Jenkins.ADMINISTER).everywhere().to('admin')
            .grant(Jenkins.READ, CredentialsProvider.VIEW).everywhere().to('viewer')
            .grant(Jenkins.READ).everywhere().to('reader')
        add('a', 'one')
        add('b', 'two')
        add('hidden', 'three', CredentialsScope.SYSTEM)
        add('hidden-next', 'five', CredentialsScope.SYSTEM)
    }

    @After void closeOptIn() {
        System.clearProperty(CredentialGuard.BUILD_OPT_IN)
    }

    private static StringCredentialsImpl text(String id, String value, CredentialsScope scope) {
        return new StringCredentialsImpl(scope, id, "about ${id}", Secret.fromString(value))
    }

    private static void add(String id, String value, CredentialsScope scope = CredentialsScope.GLOBAL) {
        SystemCredentialsProvider.instance.credentials.add(text(id, value, scope))
    }

    private static StringCredentialsImpl stored(String id) {
        return SystemCredentialsProvider.instance.credentials.find { it.id == id } as StringCredentialsImpl
    }

    private static String secret(String id) {
        return stored(id).secret.plainText
    }

    private static <T> T as(String user, Closure<T> work) {
        def ctx = user == 'SYSTEM' ? ACL.as2(ACL.SYSTEM2) : ACL.as(User.getById(user, true))
        try {
            return work.call()
        } finally {
            ctx.close()
        }
    }

    private Map<String, Closure> guarded() {
        return [
            usage: { manager.analyzeCredentials(true) },
            unused: { manager.findUnusedCredentials(1) },
            policy: { manager.checkPolicy([maxAgeDays: 1]) },
            preview: { manager.rotateCredential('a', 'b') },
            rotation: { manager.rotateCredential('a', 'b', false) },
            history: { new CredentialHistory() }
        ]
    }

    @Test void plainListNeedsViewPermissionAndNamesOnlyKnownFacts() {
        Map analysis = as('viewer') { manager.analyzeCredentials() }
        assertEquals([totalCredentials: 4, byType: [SECRET: 4]], analysis.summary)
        assertEquals([id: 'a', type: 'SECRET', description: 'about a', scope: 'GLOBAL'], analysis.credentials[0])
        def refusal = assertThrows(RuntimeException) { as('reader') { manager.analyzeCredentials() } }
        assertTrue(refusal.cause instanceof AccessDeniedException3)
    }

    @Test void everythingElseNeedsAnAdministratorAndRefusesTheSystemUser() {
        guarded().each { name, call ->
            def denied = assertThrows(name, RuntimeException) { as('viewer', call) }
            assertTrue(name, denied instanceof AccessDeniedException3 || denied.cause instanceof AccessDeniedException3)
            def refused = assertThrows(name, SecurityException) { as('SYSTEM', call) }
            assertTrue(name, refused.message.contains(CredentialGuard.BUILD_OPT_IN))
        }
        assertEquals('one', secret('a'))
    }

    @Test void optInLetsBuildsRotateGlobalCredentialsOnly() {
        System.setProperty(CredentialGuard.BUILD_OPT_IN, 'true')
        as('SYSTEM') {
            [['a', 'hidden'], ['hidden', 'a'], ['hidden', 'hidden-next']].each { pair ->
                def refused = assertThrows(SecurityException) { manager.rotateCredential(pair[0], pair[1], false) }
                assertTrue(refused.message.contains('system scope'))
            }
            assertTrue(manager.rotateCredential('a', 'b', false).rotated as boolean)
        }
        assertEquals(['two', 'three'], [secret('a'), secret('hidden')])
    }

    @Test void resultsHoldOnlyPlainValues() {
        as('admin') {
            [manager.analyzeCredentials(true), manager.findUnusedCredentials(0), manager.checkPolicy([maxAgeDays: 1]),
             manager.rotateCredential('a', 'b'), manager.rotateCredential('a', 'b', false)].each { assertPlain(it) }
        }
    }

    private static void assertPlain(Object value) {
        if (value instanceof Map) {
            value.each { key, inner -> assertPlain(key); assertPlain(inner) }
        } else if (value instanceof List) {
            value.each { assertPlain(it) }
        } else {
            assertTrue("${value?.class}", value == null || value.class in [String, Integer, Boolean])
            assertFalse(value in ['one', 'two', 'three', 'five'])
        }
    }

    @Test void rotationChangesTheSecretKeepsTheRestAndSurvivesAReload() {
        as('admin') {
            Map preview = manager.rotateCredential('a', 'b')
            assertFalse(preview.rotated as boolean)
            assertEquals('one', secret('a'))
            assertNull(manager.analyzeCredentials(true).credentials[0].lastRotated)

            Map result = manager.rotateCredential('a', 'b', false)
            assertEquals(result.rotatedAt, manager.analyzeCredentials(true).credentials[0].lastRotated)
            assertEquals([pass: 1, fail: 0, unknown: 3], manager.checkPolicy([maxAgeDays: 1]).summary)
        }
        def reloaded = SystemCredentialsProvider.configFile.read().credentials.find { it.id == 'a' }
        assertEquals(['two', 'about a', CredentialsScope.GLOBAL],
            [reloaded.secret.plainText, reloaded.description, reloaded.scope])

        // Another change to the secret makes the age unknown again.
        SystemCredentialsProvider.instance.store.updateCredentials(Domain.global(), stored('a'),
            text('a', 'four', CredentialsScope.GLOBAL))
        assertNull(as('admin') { manager.analyzeCredentials(true).credentials[0].lastRotated })
    }

    @Test void useOfTheOldSecretStaysOnRecordAfterARotation() {
        def job = controller.createFreeStyleProject('uses-a')
        CredentialsProvider.track(controller.buildAndAssertSuccess(job), stored('a'))
        as('admin') {
            assertEquals(['b', 'hidden', 'hidden-next'], manager.findUnusedCredentials(1)*.id)
            assertEquals(['uses-a'], manager.analyzeCredentials(true).credentials[0].usedBy)
            manager.rotateCredential('a', 'b', false)
            assertEquals(['b', 'hidden', 'hidden-next'], manager.findUnusedCredentials(1)*.id)
        }
    }

    @Test void failedSaveGoesBackToTheOldSecret() {
        SystemCredentialsProvider.instance.save()
        File file = SystemCredentialsProvider.configFile.file
        assertTrue(file.delete() && file.mkdir() && new File(file, 'blocks-the-save').createNewFile())
        def failure = as('admin') { assertThrows(RuntimeException) { manager.rotateCredential('a', 'b', false) } }
        assertTrue(failure.message, failure.message.contains('keeps the old secret'))
        assertEquals('one', secret('a'))
        assertTrue(as('admin') { new CredentialHistory().read().isEmpty() })
    }

    @Test void historyThatCannotBeSavedIsReportedAndOneThatCannotBeReadStopsTheRotation() {
        File directory = new File(controller.jenkins.rootDir, 'jenkins-script-library')
        directory.text = 'in the way'
        Map result = as('admin') { manager.rotateCredential('a', 'b', false) }
        assertEquals([true, false], [result.rotated, result.historySaved])

        assertTrue(directory.delete() && directory.mkdir())
        new File(directory, 'credential-rotations.json').text = '{broken'
        [true, false].each { dryRun ->
            def refusal = assertThrows(RuntimeException) { as('admin') { manager.rotateCredential('hidden', 'b', dryRun) } }
            assertTrue(refusal.message, refusal.message.contains('history cannot be read'))
        }
        assertEquals(['two', 'three'], [secret('b'), secret('hidden')])
        assertThrows(RuntimeException) { as('admin') { manager.checkPolicy([maxAgeDays: 1]) } }
    }

    /** Runs the examples of docs/credentials.md and the call that the README shows for scripts with options. */
    @Test void documentedConsoleExamplesWork() {
        add('deploy', 'old')
        add('deploy-next', 'new')
        def console = { String script ->
            as('admin') { RemotingDiagnostics.executeGroovy(script, FilePath.localChannel) }
        }
        String library = new File('src').absolutePath
        def blocks = { String file -> (new File(file).text =~ /(?s)```groovy\n(.*?)```/).collect { it[1].stripIndent() as String } }
        List<String> guide = blocks('docs/credentials.md')*.replace('/path/on/controller/jenkins-script-library/src', library)
        String setup = guide.find { it.contains('CredentialRotationManager') }
        List<String> examples = guide.findAll { it.startsWith('println credentials.') }
        assertEquals(3, examples.size())
        examples.each { example ->
            String output = console(setup + example)
            assertTrue(output, output.contains('deploy'))
            assertFalse(output, output.contains('Exception'))
        }
        assertEquals('old', secret('deploy'))

        String call = blocks('README.md').find { it.contains('new GroovyShell(loader, binding)') }
            .replace('/path/on/controller/jenkins-script-library/src', library)
            .replace('AuditPlugins.groovy', 'ManageCredentials.groovy')
            .replace("['--format', 'json']", "['rotate', '--id', 'deploy', '--from', 'deploy-next', '--apply']")
        String output = console(call)
        assertFalse(output, output.contains('Exception'))
        assertEquals('new', secret('deploy'))
    }

    @Test void historyKeepsOneEntryPerCredential() {
        as('admin') {
            String now = Instant.now().truncatedTo(ChronoUnit.SECONDS).toString()
            new CredentialHistory().record('a', '2027-01-01T00:00:00Z', null, 'm1')
            new CredentialHistory().record('b', now, '2027-01-01T00:00:00Z', 'm2')
            new CredentialHistory().record('a', now, null, 'm3')
            assertEquals([a: [rotatedAt: now, lastUsedBefore: null, mark: 'm3'],
                          b: [rotatedAt: now, lastUsedBefore: '2027-01-01T00:00:00Z', mark: 'm2']],
                new CredentialHistory().read())
        }
    }
}
