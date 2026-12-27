// SPDX-FileCopyrightText: 2026 Thomas Vincent
// SPDX-License-Identifier: MIT
package com.github.thomasvincent.jenkinsscripts.util

import com.github.thomasvincent.jenkinsscripts.config.BackupRestore
import com.github.thomasvincent.jenkinsscripts.config.JenkinsConfigBackup
import com.github.thomasvincent.jenkinsscripts.jobs.JobArchivalManager
import com.github.thomasvincent.jenkinsscripts.jobs.JobConfigAuditor
import com.github.thomasvincent.jenkinsscripts.jobs.JobParameterManager
import com.github.thomasvincent.jenkinsscripts.jobs.JobTemplate
import groovy.io.FileType
import hudson.model.User
import hudson.security.ACL
import hudson.security.AccessDeniedException3
import jenkins.model.Jenkins
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.jvnet.hudson.test.JenkinsRule
import org.jvnet.hudson.test.MockAuthorizationStrategy

import static org.junit.Assert.*

/** Who may use the classes that touch controller files, with real permissions and the system user. */
class ControllerFileAccessTest {
    @Rule public JenkinsRule controller = new JenkinsRule()
    @Rule public TemporaryFolder folder = new TemporaryFolder()

    @Before void restrictAccess() {
        controller.jenkins.securityRealm = controller.createDummySecurityRealm()
        controller.jenkins.authorizationStrategy = new MockAuthorizationStrategy()
            .grant(Jenkins.ADMINISTER).everywhere().to('admin')
            .grant(Jenkins.READ).everywhere().to('reader')
    }

    @Before void addJob() {
        controller.createFreeStyleProject('example')
    }

    @After void closeOptIn() {
        System.clearProperty(ControllerFileAccess.BUILD_OPT_IN)
    }

    private static <T> T as(String user, Closure<T> work) {
        def ctx = user == 'SYSTEM' ? ACL.as2(ACL.SYSTEM2) : ACL.as(User.getById(user, true))
        try {
            return work.call()
        } finally {
            ctx.close()
        }
    }

    private Map<String, Closure> tools() {
        def jenkins = controller.jenkins
        File archives = new File(folder.root, 'archives')
        return [
            backup: { new JenkinsConfigBackup(jenkins) },
            restore: { BackupRestore.restore(jenkins.rootDir.toPath(), folder.root.toPath(), [], true) },
            template: { new JobTemplate(jenkins, '<project/>') },
            archive: { new JobArchivalManager(jenkins, archives) },
            rename: { new JobParameterManager(jenkins).renameParameter('OLD', 'NEW') + 1 },
            audit: { new JobConfigAuditor(jenkins).auditJob('example') },
            file: { ControllerFileAccess.file('example.txt') }
        ]
    }

    @Test void onlyAdministratorsUseControllerFiles() {
        tools().each { name, use ->
            assertThrows(name, AccessDeniedException3) { as('reader', use) }
            def refusal = assertThrows(name, SecurityException) { as('SYSTEM', use) }
            assertTrue(refusal.message.contains(ControllerFileAccess.BUILD_OPT_IN))
        }
        assertFalse(new File(folder.root, 'archives').exists())
        tools().each { name, use -> assertNotNull(name, as('admin', use)) }
    }

    @Test void optInAdmitsTheSystemUserAndNobodyElse() {
        System.setProperty(ControllerFileAccess.BUILD_OPT_IN, 'true')
        tools().each { name, use ->
            assertNotNull(name, as('SYSTEM', use))
            assertThrows(name, AccessDeniedException3) { as('reader', use) }
        }
    }

    @Test void refusedScriptsEndWithTheRefusal() {
        [ManageJobParameters: ['--standards-file', 'none.json', '--inventory'],
         CreateJobFromTemplate: ['--template-file', 'none.xml', '--job', 'new-job']].each { name, arguments ->
            def run = {
                new GroovyShell(getClass().classLoader, new Binding(args: arguments as String[], out: new PrintWriter(new StringWriter())))
                    .evaluate(new File("src/com/github/thomasvincent/jenkinsscripts/scripts/${name}.groovy"))
            }
            def refusal = assertThrows(name, SecurityException) { as('SYSTEM', run) }
            assertTrue(refusal.message.contains(ControllerFileAccess.BUILD_OPT_IN))
            as('admin', run)
        }
    }

    @Test void consoleScriptsOpenFilesOnlyThroughTheCheck() {
        def scripts = []
        new File('src/com/github/thomasvincent/jenkinsscripts/scripts').eachFileRecurse(FileType.FILES) { scripts << it }
        assertTrue(scripts.size() > 20)
        def direct = scripts.findAll { script ->
            script.readLines().any { it =~ /new File\((?!archive\.archivePath)|Paths\.get|new File(Writer|Reader|OutputStream|InputStream)/ }
        }
        assertEquals([], direct*.name)
    }
}
