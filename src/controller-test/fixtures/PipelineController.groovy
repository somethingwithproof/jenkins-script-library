// SPDX-FileCopyrightText: 2026 Thomas Vincent
// SPDX-License-Identifier: MIT
import groovy.json.JsonSlurper
import hudson.model.ParametersAction
import hudson.model.ParametersDefinitionProperty
import hudson.model.PasswordParameterDefinition
import hudson.model.PasswordParameterValue
import hudson.model.StringParameterDefinition
import hudson.model.StringParameterValue
import jenkins.plugins.git.GitSCMSource
import org.jenkinsci.plugins.pipeline.modeldefinition.parser.Converter
import org.jenkinsci.plugins.workflow.cps.CpsFlowDefinition
import org.jenkinsci.plugins.workflow.job.WorkflowJob
import org.jenkinsci.plugins.workflow.libs.GlobalLibraries
import org.jenkinsci.plugins.workflow.libs.LibraryConfiguration
import org.jenkinsci.plugins.workflow.libs.SCMSourceRetriever
import org.jenkinsci.plugins.workflow.support.steps.input.InputAction

void beforeRestart() {
    def library = new LibraryConfiguration('jenkins-script-library', new SCMSourceRetriever(new GitSCMSource(libraryRepo)))
    library.defaultVersion = 'main'
    GlobalLibraries.get().libraries = [library]

    ['Jenkinsfile', 'templates/basic-pipeline.jenkinsfile', 'examples/advanced-pipeline.jenkinsfile', 'examples/Jenkinsfile'].each { name ->
        assert Converter.scriptToPipelineDef(new File(project, name).getText('UTF-8')) != null : name
    }

    // This is valid Groovy but invalid Declarative syntax.
    try {
        Converter.scriptToPipelineDef('pipeline { agent any; unsupportedDirective(); stages {} }')
        throw new AssertionError('The Declarative validator accepted an invalid directive')
    } catch (org.codehaus.groovy.control.MultipleCompilationErrorsException expected) {
        assert expected.message.contains('unsupportedDirective')
    }

    rule.jenkins.numExecutors = 0
    rule.createOnlineSlave()
    def environment = new hudson.slaves.EnvironmentVariablesNodeProperty()
    environment.envVars.put('BACKUP_ROOT', new File(rule.jenkins.rootDir, 'backups').canonicalPath)
    rule.jenkins.globalNodeProperties.add(environment)
    def job = rule.jenkins.createProject(WorkflowJob, 'operations')
    job.definition = new CpsFlowDefinition('''
        @Library('jenkins-script-library') _
        def report
        def runtimes
        def sbom
        node {
            def spot = provisionSpot(provider: 'aws', requestId: 'preview', region: 'us-east-1',
                spec: [LaunchTemplate: [LaunchTemplateId: 'lt-fixture', Version: '1']])
            assert spot == [provider: 'aws', target: 'us-east-1/preview', status: 'planned']
            assert cloudInventory().agents.isEmpty()
            assert optimizeCloudCosts.optimize(dryRun: false).counts.applied == 0
            report = auditPlugins(expected: 'absent-fixture:latest')
            assert report.installed.any { it.id == 'workflow-job' }
            runtimes = auditJavaRuntimes(asOf: '2026-12-27')
            assert runtimes.runtimes.size() == 2
            assert runtimes.counts.unknown == 0
            writeFile file: 'dist/app.txt', text: 'abc'
            archiveArtifacts 'dist/**'
            def provenance = buildProvenance(includes: 'dist/**', sourceUri: 'https://user:fixture@example.org/app.git', // pragma: allowlist secret
                sourceCommit: '0123456789abcdef0123456789abcdef01234567') // pragma: allowlist secret
            assert provenance.subjects == [[name: 'dist/app.txt',
                sha256: 'ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad']] // pragma: allowlist secret
            sbom = controllerSbom(file: 'controller.cdx.json')
            assert sbom.components == report.installed.size()
            def zip = backupJenkinsConfig(destination: env.BACKUP_ROOT + '/named.zip',
                includeJobs: false, includeNodes: false, includePlugins: false, archive: true)
            assert zip == env.BACKUP_ROOT + '/named.zip'
            def tree = backupJenkinsConfig(destination: env.BACKUP_ROOT + '/named-tree', compress: false,
                includeJobs: false, includeNodes: false, includePlugins: false, archive: true)
            assert tree == env.BACKUP_ROOT + '/named-tree'
            for (def archive : [zip, tree]) {
                assert backupJenkinsConfig.restore(backupFile: archive, files: ['config.xml'], dryRun: true) == ['config.xml']
            }
            assert !fileExists('named.zip')
            assert !fileExists('named-tree/config.xml')
        }
        input id: 'Resume', message: 'Continue after controller restart'
        assert report.missing == ['absent-fixture']
        assert report.installed.any { it.id == 'workflow-job' }
        assert runtimes.runtimes[0].node == '(controller)'
        assert sbom.file == 'controller.cdx.json'
        echo 'Inventory survived restart'
    ''', true)
    job.addProperty(new ParametersDefinitionProperty(new StringParameterDefinition('CHANNEL', 'stable'),
        new PasswordParameterDefinition('SIGNING', 'fixture-value', '')))
    def run = job.scheduleBuild2(0, new ParametersAction(new StringParameterValue('CHANNEL', 'beta'),
        new PasswordParameterValue('SIGNING', 'fixture-value'))).waitForStart()
    rule.waitForMessage('Proceed or Abort', run)
    def artifacts = run.artifactManager.root()
    assert artifacts.child('named.zip').length() > 0
    assert artifacts.child('named-tree/config.xml').length() > 0
    String text = artifacts.child('provenance.intoto.json').open().getText('UTF-8')
    assert !text.contains('fixture-value') && !text.contains('user:fixture')
    def definition = new JsonSlurper().parseText(text).predicate.buildDefinition
    assert definition.externalParameters.parameters == [CHANNEL: 'beta']
    assert definition.externalParameters.withheldParameters == ['SIGNING']
    assert definition.resolvedDependencies[0].uri == 'git+https://example.org/app.git'
    def bom = new JsonSlurper().parseText(artifacts.child('controller.cdx.json').open().getText('UTF-8'))
    assert bom.metadata.component.version == jenkins.model.Jenkins.VERSION
    assert bom.components.find { it.name == 'workflow-job' }.purl.startsWith('pkg:maven/org.jenkins-ci.plugins.workflow/workflow-job@')
}

void afterRestart() {
    def run = rule.jenkins.getItemByFullName('operations', WorkflowJob).getBuildByNumber(1)
    assert run.isBuilding()
    run.getAction(InputAction).getExecution('Resume').proceed(null)
    rule.assertBuildStatusSuccess(rule.waitForCompletion(run))
    rule.assertLogContains('Inventory survived restart', run)
    def shell = new GroovyShell(rule.jenkins.pluginManager.uberClassLoader, binding)
    shell.evaluate(new File(project, 'src/controller-test/fixtures/SpotScheduling.groovy'))
    shell.evaluate(new File(project, 'src/controller-test/fixtures/CloudOwnership.groovy'))
}
