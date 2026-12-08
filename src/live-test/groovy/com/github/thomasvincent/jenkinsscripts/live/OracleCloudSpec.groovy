// SPDX-FileCopyrightText: 2026 Thomas Vincent
// SPDX-License-Identifier: MIT
package com.github.thomasvincent.jenkinsscripts.live

import spock.lang.Specification
import spock.lang.Stepwise

/**
 * Runs OracleCloudNodeManager against a controller with an Oracle cloud, a template and an
 * agent built from the plugin's own classes. There is no emulator of Oracle's compute API, so
 * the cloud has no account behind it. The read paths are fully exercised. Termination is only
 * followed to the point where the plugin asks for its Oracle client, and has to fail there.
 */
@Stepwise
class OracleCloudSpec extends Specification {

    private static final String MANAGER = "library('cloud.OracleCloudNodeManager').newInstance(Jenkins.get())"
    // The plugin prefixes the name the cloud was created with.
    private static final String CLOUD = 'oci-compute-oci-test'
    private static final String INSTANCE = 'ocid1.instance.oc1..test'

    def setupSpec() {
        LiveJenkins.run("""
            import com.oracle.cloud.baremetal.jenkins.BaremetalCloud
            import com.oracle.cloud.baremetal.jenkins.BaremetalCloudAgent
            import com.oracle.cloud.baremetal.jenkins.BaremetalCloudAgentTemplate
            import hudson.model.Node
            import jenkins.model.Jenkins

            String compartment = 'ocid1.compartment.oc1..test'
            def template = new BaremetalCloudAgentTemplate(compartment, 'AD-1', compartment, 'ocid1.vcn.oc1..test',
                compartment, 'ocid1.subnet.oc1..test', [], compartment, 'ocid1.image.oc1..test', 'VM.Standard.E4.Flex',
                'oci-ssh', 'jsl-template', '/home/opc', false, false, '1', Node.Mode.NORMAL, 'oci-agent', '30', 1, 'opc',
                '', '', '', false, '30', false, '300', '120', '2', '1', false, false, [], 'jsl', '8', false, '5', false, -1)
            def cloud = new BaremetalCloud('oci-test', 'no-such-credentials', '2', '5', 2, [template])
            Jenkins.get().clouds.add(cloud)
            Jenkins.get().addNode(new BaremetalCloudAgent('jsl-oci-1', 'test agent', '/home/opc', 'oci-ssh', false, true, 1,
                Node.Mode.NORMAL, 'oci-agent', '30', [], cloud.name, 30000, false, '${INSTANCE}', 'opc', '', '', '', 120,
                '10.0.0.5', 1, -1))
        """)
    }

    def cleanupSpec() {
        LiveJenkins.run("""
            import jenkins.model.Jenkins
            def j = Jenkins.get()
            j.nodes.findAll { it.class.name.startsWith('com.oracle.cloud.') }.each { j.removeNode(it) }
            j.clouds.removeAll { it.name == '${CLOUD}' }
            assert !j.clouds.any { it.name == '${CLOUD}' }
        """)
    }

    def "the manager sees the cloud and its template"() {
        expect:
        LiveJenkins.evaluate("${MANAGER}.isProviderConfigured()") == true
        LiveJenkins.evaluate("${MANAGER}.getOracleClouds()*.name") == [CLOUD]

        and:
        List templates = LiveJenkins.evaluate("${MANAGER}.getOracleCloudTemplatesInfo()")
        templates.size() == 1
        templates[0].description == 'jsl-template'
        templates[0].shape == 'VM.Standard.E4.Flex'
        templates[0].availabilityDomain == 'AD-1'
        templates[0].labels == 'oci-agent'
    }

    def "the manager describes an Oracle agent"() {
        when:
        List nodes = LiveJenkins.evaluate("${MANAGER}.getOracleCloudNodesInfo()")

        then:
        nodes.size() == 1
        nodes[0].name == 'jsl-oci-1'
        nodes[0].oci.instanceId == INSTANCE
        nodes[0].oci.cloudName == CLOUD
        nodes[0].oci.shape == 'VM.Standard.E4.Flex'

        and:
        String text = LiveJenkins.evaluate("${MANAGER}.formatNodeInfo(${MANAGER}.getOracleCloudNodesInfo().first())")
        text.contains('Oracle Cloud Node: jsl-oci-1')
        text.contains("Instance ID: ${INSTANCE}")
    }

    def "the agent shows up in the cross-cloud view and the listing script"() {
        expect:
        LiveJenkins.evaluate("library('cloud.CloudNodesManager').newInstance(Jenkins.get()).getAllCloudNodes().values()*.size().sum()") == 1

        and:
        String listing = LiveJenkins.evaluate("""
            def output = new StringWriter()
            def binding = new Binding(args: ['--oracle'] as String[], out: new PrintWriter(output))
            new GroovyShell(loader, binding).evaluate(new File('/tmp/lib/src/com/github/thomasvincent/jenkinsscripts/scripts/ListCloudNodes.groovy'))
            output.toString()
        """)
        listing.contains('jsl-oci-1')
    }

    def "an unknown template or instance changes nothing"() {
        expect:
        LiveJenkins.evaluate("${MANAGER}.provisionNewInstance('no-such-template', '${CLOUD}')") == false
        LiveJenkins.evaluate("${MANAGER}.provisionNewInstance('1', 'no-such-cloud')") == false
        LiveJenkins.evaluate("${MANAGER}.terminateInstance('ocid1.instance.oc1..unknown')") == false
        LiveJenkins.evaluate("${MANAGER}.getOracleCloudNodes().size()") == 1
    }

    def "terminating gets as far as the Oracle client and reports failure"() {
        when:
        Map outcome = attempt("terminateInstance('${INSTANCE}')")

        then:
        outcome.result == false
        outcome.log.contains('BaremetalCloudClient.terminateInstance')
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
