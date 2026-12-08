// SPDX-FileCopyrightText: 2026 Thomas Vincent
// SPDX-License-Identifier: MIT
package com.github.thomasvincent.jenkinsscripts.live

import spock.lang.Specification
import spock.lang.Stepwise

/**
 * Runs AzureNodeManager against a controller with an Azure cloud, a template and an agent built
 * from the plugin's own classes. There is no emulator of Azure's compute API, so the cloud has
 * no account behind it. The read paths are fully exercised. Provisioning and clean-up are only
 * followed to the point where the plugin asks for its Azure client, and have to fail there.
 */
@Stepwise
class AzureCloudSpec extends Specification {

    private static final String MANAGER = "library('cloud.AzureNodeManager').newInstance(Jenkins.get())"

    def setupSpec() {
        LiveJenkins.run("""
            import com.azure.resourcemanager.compute.models.OperatingSystemTypes
            import com.microsoft.azure.vmagent.AzureVMAgent
            import com.microsoft.azure.vmagent.AzureVMAgentTemplate
            import com.microsoft.azure.vmagent.AzureVMCloud
            import com.microsoft.azure.vmagent.AzureVMCloudRetensionStrategy
            import com.microsoft.azure.vmagent.availability.NoAvailabilityRequired
            import com.microsoft.azure.vmagent.launcher.AzureSSHLauncher
            import com.microsoft.azure.vmagent.remote.AzureVMAgentSSHLauncher
            import hudson.model.Node
            import jenkins.model.Jenkins

            def image = new AzureVMAgentTemplate.ImageReferenceTypeClass(
                null, null, 'Canonical', 'ubuntu-24_04-lts', 'server', 'latest', null, null, null, null, null)
            def template = new AzureVMAgentTemplate('jsl-template', 'test template', 'azure-agent', 'eastus',
                new NoAvailabilityRequired(), 'Standard_B2s', 'new', 'Standard_LRS', 'jslstorage', '', 'managed', '1',
                Node.Mode.NORMAL, 'Linux', 'advanced', image, new AzureSSHLauncher(), '', '', 'vm-admin', '', '', '', '',
                '/home/agent', '', new AzureVMCloudRetensionStrategy(30), false, false)
            Jenkins.get().clouds.add(
                new AzureVMCloud('azure-test', 'no-such-credentials', '2', '1200', 'new', 'jsl-rg', '', [template]))
            Jenkins.get().addNode(new AzureVMAgent('jsl-vm-1', 'jsl-template', 'test agent', OperatingSystemTypes.LINUX,
                '/home/agent', 1, Node.Mode.NORMAL, 'azure-agent', new AzureVMAgentSSHLauncher(),
                new AzureVMCloudRetensionStrategy(30), 'jsl-vm-1.example.invalid', 'azure-test', 'vm-admin', null, null, null,
                '', false, false, 'jsl-deployment', 30, '', '', 'no-such-credentials', null, 'SSH', null, null, 'jsl-rg',
                false, false, false, false, false, false, null, null, null, false, template))
        """)
    }

    def cleanupSpec() {
        LiveJenkins.run("""
            import jenkins.model.Jenkins
            def j = Jenkins.get()
            j.nodes.findAll { it.class.name.startsWith('com.microsoft.azure.') }.each { j.removeNode(it) }
            j.clouds.removeAll { it.name == 'azure-test' }
            assert !j.clouds.any { it.name == 'azure-test' }
        """)
    }

    def "the manager sees the cloud and its template"() {
        expect:
        LiveJenkins.evaluate("${MANAGER}.isAzureCloudConfigured()") == true
        LiveJenkins.evaluate("${MANAGER}.getAzureClouds()*.name") == ['azure-test']

        and:
        List templates = LiveJenkins.evaluate("${MANAGER}.getAzureTemplatesInfo()")
        templates.size() == 1
        templates[0].templateName == 'jsl-template'
        templates[0].location == 'eastus'
        templates[0].vmSize == 'Standard_B2s'
        templates[0].labels == 'azure-agent'
    }

    def "the manager describes an Azure agent"() {
        when:
        List nodes = LiveJenkins.evaluate("${MANAGER}.getAzureNodesInfo()")

        then:
        nodes.size() == 1
        nodes[0].name == 'jsl-vm-1'
        nodes[0].azure.resourceGroupName == 'jsl-rg'
        nodes[0].azure.templateName == 'jsl-template'
        nodes[0].azure.vmSize == 'Standard_B2s'
        nodes[0].azure.osType == 'Linux'

        and:
        String text = LiveJenkins.evaluate("${MANAGER}.formatNodeInfo(${MANAGER}.getAzureNodesInfo().first())")
        text.contains('Azure VM Node: jsl-vm-1')
        text.contains('Resource Group: jsl-rg')
    }

    def "the agent shows up in the cross-cloud view and the listing script"() {
        expect:
        LiveJenkins.evaluate("library('cloud.CloudNodesManager').newInstance(Jenkins.get()).getAllCloudNodes().values()*.size().sum()") == 1

        and:
        String listing = LiveJenkins.evaluate("""
            def output = new StringWriter()
            def binding = new Binding(args: ['--azure'] as String[], out: new PrintWriter(output))
            new GroovyShell(loader, binding).evaluate(new File('/tmp/lib/src/com/github/thomasvincent/jenkinsscripts/scripts/ListCloudNodes.groovy'))
            output.toString()
        """)
        listing.contains('jsl-vm-1')
    }

    def "an unknown template or agent changes nothing"() {
        expect:
        LiveJenkins.evaluate("${MANAGER}.provisionNewVM('no-such-template', 'azure-test')") == false
        LiveJenkins.evaluate("${MANAGER}.provisionNewVM('jsl-template', 'no-such-cloud')") == false
        LiveJenkins.evaluate("${MANAGER}.cleanupVM('no-such-agent')") == false
    }

    def "provisioning gets as far as the Azure client and reports failure"() {
        when:
        Map outcome = attempt("provisionNewVM('jsl-template', 'azure-test')")

        then:
        outcome.result == false
        outcome.log.contains('the azure client is null')
    }

    def "clean-up gets as far as the Azure client and reports failure"() {
        when:
        Map outcome = attempt("cleanupVM('jsl-vm-1')")

        then:
        outcome.result == false
        outcome.log.contains('the azure client is null')
    }

    /**
     * Calls the manager and returns its answer together with what was logged meanwhile. The
     * manager turns every exception into false, so the log is what tells a failure at the
     * provider's client apart from a failure anywhere before it.
     */
    private static Map attempt(String call) {
        return LiveJenkins.evaluate("""
            def records = []
            def handler = new java.util.logging.Handler() {
                void publish(java.util.logging.LogRecord record) { records << record.message + ' ' + record.thrown }
                void flush() { }
                void close() { }
            }
            def root = java.util.logging.Logger.getLogger('')
            root.addHandler(handler)
            try {
                [result: ${MANAGER}.${call}, log: records.join(' | ')]
            } finally {
                root.removeHandler(handler)
            }
        """) as Map
    }
}
