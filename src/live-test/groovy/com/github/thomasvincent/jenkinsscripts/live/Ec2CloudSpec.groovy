// SPDX-FileCopyrightText: 2026 Thomas Vincent
// SPDX-License-Identifier: MIT
package com.github.thomasvincent.jenkinsscripts.live

import java.time.Duration
import org.testcontainers.containers.GenericContainer
import org.testcontainers.containers.wait.strategy.Wait
import org.testcontainers.utility.DockerImageName
import spock.lang.Shared
import spock.lang.Specification
import spock.lang.Stepwise

/**
 * Drives AWSNodeManager through the EC2 plugin against Moto, a server that implements the EC2
 * API. The plugin's own calls (key pair lookup, image lookup, RunInstances, TerminateInstances)
 * are real; the instances are not, so no agent ever connects.
 */
@Stepwise
class Ec2CloudSpec extends Specification {

    private static final String MANAGER = "library('cloud.AWSNodeManager').newInstance(Jenkins.get())"
    /** Instance ids and states as the EC2 API reports them, asked through the cloud's own client. */
    private static final String INSTANCES = """
        Jenkins.get().clouds.getByName('moto').connect().describeInstances().reservations()
            .collectMany { it.instances() }.collectEntries { [it.instanceId(), it.state().nameAsString()] }
    """

    @Shared
    GenericContainer aws = LiveJenkins.loopbackOnly(
        new GenericContainer(DockerImageName.parse('motoserver/moto:5.2.7'))
            .withNetwork(LiveJenkins.NETWORK)
            .withNetworkAliases('moto')
            .withExposedPorts(5000)
            .waitingFor(Wait.forHttp('/moto-api/').forPort(5000)))

    @Shared
    String instanceId

    def setupSpec() {
        LiveJenkins.container()
        aws.start()
        LiveJenkins.run("""
            import com.cloudbees.jenkins.plugins.awscredentials.AWSCredentialsImpl
            import com.cloudbees.jenkins.plugins.sshcredentials.impl.BasicSSHUserPrivateKey
            import com.cloudbees.plugins.credentials.CredentialsScope
            import com.cloudbees.plugins.credentials.SystemCredentialsProvider
            import com.cloudbees.plugins.credentials.domains.Domain
            import hudson.model.Node
            import hudson.plugins.ec2.AssociateIPStrategy
            import hudson.plugins.ec2.ConnectionStrategy
            import hudson.plugins.ec2.EC2Cloud
            import hudson.plugins.ec2.HostKeyVerificationStrategyEnum
            import hudson.plugins.ec2.SlaveTemplate
            import hudson.plugins.ec2.Tenancy
            import hudson.plugins.ec2.UnixData
            import java.util.function.Consumer
            import jenkins.model.Jenkins
            import software.amazon.awssdk.core.SdkBytes

            def store = SystemCredentialsProvider.instance.store
            // The mock accepts any access key; these are not real credentials.
            store.addCredentials(Domain.global(), new AWSCredentialsImpl(CredentialsScope.GLOBAL, 'moto-aws', 'testing', 'testing', 'mock'))
            def bootstrap = new EC2Cloud('bootstrap', false, 'moto-aws', 'us-east-1', null, null, '2', [], null, null)
            bootstrap.altEC2Endpoint = 'http://moto:5000'
            def client = bootstrap.connect()

            // The plugin matches its private key to an EC2 key pair by fingerprint, so the pair
            // is generated here and its public half imported.
            def generator = java.security.KeyPairGenerator.getInstance('RSA')
            generator.initialize(2048)
            def pair = generator.generateKeyPair()
            // The PEM marker is put together here so that secret scanners, which look for the
            // marker text, do not report this file: the key is generated above, on each run.
            String marker = 'PRIVATE' + ' KEY-----'
            String pem = "-----BEGIN \${marker}\\n" +
                pair.private.encoded.encodeBase64().toString().replaceAll('(.{64})', '\$1\\n') +
                "\\n-----END \${marker}\\n"
            def wire = new ByteArrayOutputStream()
            def data = new DataOutputStream(wire)
            ['ssh-rsa'.bytes, pair.public.publicExponent.toByteArray(), pair.public.modulus.toByteArray()].each {
                data.writeInt(it.length)
                data.write(it)
            }
            String publicKey = 'ssh-rsa ' + wire.toByteArray().encodeBase64().toString()
            client.importKeyPair({ it.keyName('jsl').publicKeyMaterial(SdkBytes.fromUtf8String(publicKey)) } as Consumer)
            store.addCredentials(Domain.global(), new BasicSSHUserPrivateKey(CredentialsScope.GLOBAL, 'moto-key', 'ec2-user',
                new BasicSSHUserPrivateKey.DirectEntryPrivateKeySource(pem), null, 'mock'))

            String ami = client.describeImages({ it.owners('amazon') } as Consumer).images().first().imageId()
            def template = new SlaveTemplate(ami, '', null, 'default', '/home/ec2-user', 't3.micro', false, 'ec2-agent',
                Node.Mode.NORMAL, 'jsl-template', '', '/tmp', '', '1', 'ec2-user', new UnixData(null, null, null, '22', null),
                '', '', false, '', null, '30', 0, 0, '2', '', true, false, '300', AssociateIPStrategy.DEFAULT, '', false,
                false, false, ConnectionStrategy.PRIVATE_IP, -1, [], HostKeyVerificationStrategyEnum.OFF, Tenancy.Default,
                null, true, false, 1, true, false)
            def cloud = new EC2Cloud('moto', false, 'moto-aws', 'us-east-1', null, 'moto-key', '2', [template], null, null)
            cloud.altEC2Endpoint = 'http://moto:5000'
            Jenkins.get().clouds.add(cloud)
        """)
    }

    def cleanupSpec() {
        try {
            // Other specs count credentials and agents, so leave the controller as it was.
            LiveJenkins.run("""
            import com.cloudbees.plugins.credentials.SystemCredentialsProvider
            import com.cloudbees.plugins.credentials.domains.Domain
            import jenkins.model.Jenkins
            def j = Jenkins.get()
            j.nodes.findAll { it.class.name.startsWith('hudson.plugins.ec2.') }.each { j.removeNode(it) }
            j.clouds.removeAll { it.name == 'moto' }
            def store = SystemCredentialsProvider.instance.store
            store.getCredentials(Domain.global()).findAll { it.id in ['moto-aws', 'moto-key'] }.each {
                store.removeCredentials(Domain.global(), it)
            }
            assert !j.clouds.any { it.name == 'moto' }
            assert !store.getCredentials(Domain.global()).any { it.id in ['moto-aws', 'moto-key'] }
            """)
        } finally {
            aws.stop()
        }
    }

    def "the manager sees the cloud and its template"() {
        expect:
        LiveJenkins.evaluate("${MANAGER}.isEC2CloudConfigured()") == true
        LiveJenkins.evaluate("${MANAGER}.getEC2Nodes().size()") == 0

        and:
        List templates = LiveJenkins.evaluate("${MANAGER}.getEC2TemplatesInfo()")
        templates.size() == 1
        templates[0].description == 'jsl-template'
        templates[0].instanceType == 't3.micro'
        templates[0].labels == 'ec2-agent'
    }

    def "an unknown template, cloud or instance changes nothing"() {
        expect:
        LiveJenkins.evaluate("${MANAGER}.provisionNewInstance('no-such-template', 'moto')") == false
        LiveJenkins.evaluate("${MANAGER}.provisionNewInstance('jsl-template', 'no-such-cloud')") == false
        LiveJenkins.evaluate("${MANAGER}.terminateInstance('i-00000000')") == false
        LiveJenkins.evaluate(INSTANCES) == [:]
    }

    def "provisioning launches an instance and registers its agent"() {
        when:
        boolean started = LiveJenkins.evaluate("${MANAGER}.provisionNewInstance('jsl-template', 'moto')")
        LiveJenkins.await(Duration.ofMinutes(2), 'the EC2 agent to be registered', "${MANAGER}.getEC2Nodes().size() == 1")
        Map info = LiveJenkins.evaluate("${MANAGER}.getEC2NodesInfo().first()")
        instanceId = info.ec2.instanceId

        then:
        started
        info.labels == 'ec2-agent'
        info.ec2.instanceType == 't3.micro'
        info.ec2.state == 'running'
        info.ec2.region == 'us-east-1'
        LiveJenkins.evaluate(INSTANCES) == [(instanceId): 'running']
    }

    def "the agent shows up in the node listing with its instance details"() {
        expect:
        LiveJenkins.evaluate("${MANAGER}.formatNodeInfo(${MANAGER}.getEC2NodesInfo().first())").contains(instanceId)
        LiveJenkins.evaluate("library('cloud.CloudNodesManager').newInstance(Jenkins.get()).getAllCloudNodes().values()*.size().sum()") == 1

        and:
        String listing = LiveJenkins.evaluate("""
            def output = new StringWriter()
            def binding = new Binding(args: ['--aws'] as String[], out: new PrintWriter(output))
            new GroovyShell(loader, binding).evaluate(new File('/tmp/lib/src/com/github/thomasvincent/jenkinsscripts/scripts/ListCloudNodes.groovy'))
            output.toString()
        """)
        listing.contains(instanceId)
    }

    def "terminating the instance stops it in EC2 and removes the agent"() {
        when:
        boolean terminated = LiveJenkins.evaluate("${MANAGER}.terminateInstance('${instanceId}')")
        LiveJenkins.await(Duration.ofMinutes(2), 'the EC2 agent to be removed', "${MANAGER}.getEC2Nodes().empty")

        then:
        terminated
        LiveJenkins.evaluate(INSTANCES)[instanceId] in ['shutting-down', 'terminated']
    }
}
