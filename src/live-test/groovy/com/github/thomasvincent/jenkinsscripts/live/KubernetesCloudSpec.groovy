// SPDX-FileCopyrightText: 2026 Thomas Vincent
// SPDX-License-Identifier: MIT
package com.github.thomasvincent.jenkinsscripts.live

import java.time.Duration
import org.testcontainers.k3s.K3sContainer
import org.testcontainers.utility.DockerImageName
import spock.lang.Shared
import spock.lang.Specification
import spock.lang.Stepwise

/**
 * Drives KubernetesNodeManager against a real cluster: a K3s container the controller is
 * configured to use as a cloud. The agent the library provisions is a real pod that connects
 * back to the controller, and terminating it removes the pod from the cluster.
 */
@Stepwise
class KubernetesCloudSpec extends Specification {

    private static final String MANAGER = "library('cloud.KubernetesNodeManager').newInstance(Jenkins.get())"

    @Shared
    K3sContainer cluster = LiveJenkins.loopbackOnly(
        new K3sContainer(DockerImageName.parse('rancher/k3s:v1.37.3-k3s1'))
            .withNetwork(LiveJenkins.NETWORK)
            .withNetworkAliases('k3s'))

    @Shared
    String podName

    def setupSpec() {
        LiveJenkins.container()
        cluster.start()
        kubectl('create', 'serviceaccount', 'jenkins')
        kubectl('create', 'clusterrolebinding', 'jenkins', '--clusterrole=cluster-admin', '--serviceaccount=default:jenkins')
        // A short-lived token for a cluster that only exists during this spec.
        LiveJenkins.writeFile('/var/jenkins_home/k3s-token', kubectl('create', 'token', 'jenkins', '--duration=2h').trim())
        LiveJenkins.run("""
            import com.cloudbees.plugins.credentials.CredentialsScope
            import com.cloudbees.plugins.credentials.SystemCredentialsProvider
            import com.cloudbees.plugins.credentials.domains.Domain
            import hudson.util.Secret
            import jenkins.model.Jenkins
            import org.csanchez.jenkins.plugins.kubernetes.KubernetesCloud
            import org.csanchez.jenkins.plugins.kubernetes.PodTemplate
            import org.jenkinsci.plugins.plaincredentials.impl.StringCredentialsImpl

            File token = new File('/var/jenkins_home/k3s-token')
            SystemCredentialsProvider.instance.store.addCredentials(Domain.global(),
                new StringCredentialsImpl(CredentialsScope.GLOBAL, 'k3s-token', 'k3s', Secret.fromString(token.text)))
            // The home directory, not /tmp: the copy belongs to root, and /tmp is sticky.
            assert token.delete()
            def cloud = new KubernetesCloud('k3s')
            cloud.serverUrl = 'https://k3s:6443'
            // The cluster's certificate does not name the alias the controller reaches it by.
            cloud.skipTlsVerify = true
            cloud.namespace = 'default'
            cloud.credentialsId = 'k3s-token'
            // Pods cannot resolve Docker network aliases, so they get the controller's address.
            cloud.jenkinsUrl = 'http://${LiveJenkins.networkAddress()}:8080'
            cloud.webSocket = true
            def template = new PodTemplate()
            template.name = 'k3s-agent'
            template.label = 'k3s-agent'
            cloud.addTemplate(template)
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
            j.nodes.findAll { it.class.name.contains('Kubernetes') }.each { j.removeNode(it) }
            j.clouds.removeAll { it.name == 'k3s' }
            def store = SystemCredentialsProvider.instance.store
            store.getCredentials(Domain.global()).findAll { it.id == 'k3s-token' }.each { store.removeCredentials(Domain.global(), it) }
            assert !j.clouds.any { it.name == 'k3s' }
            assert !store.getCredentials(Domain.global()).any { it.id == 'k3s-token' }
            """)
        } finally {
            cluster.stop()
        }
    }

    def "the manager sees the cloud and its pod template"() {
        expect:
        LiveJenkins.evaluate("${MANAGER}.isKubernetesCloudConfigured()") == true
        LiveJenkins.evaluate("${MANAGER}.getKubernetesClouds()*.name") == ['k3s']
        LiveJenkins.evaluate("${MANAGER}.getPodTemplatesInfo()*.label") == ['k3s-agent']
        LiveJenkins.evaluate("${MANAGER}.getKubernetesNodes().size()") == 0
    }

    def "an unknown template or cloud provisions nothing"() {
        expect:
        LiveJenkins.evaluate("${MANAGER}.provisionNewPod('no-such-template', 'k3s')") == false
        LiveJenkins.evaluate("${MANAGER}.provisionNewPod('k3s-agent', 'no-such-cloud')") == false
        LiveJenkins.evaluate("${MANAGER}.terminatePod('no-such-pod')") == false

        and: "the cluster agrees"
        kubectl('get', 'pods', '-n', 'default', '-o', 'name').trim() == ''
        LiveJenkins.evaluate("${MANAGER}.getKubernetesNodes().size()") == 0
    }

    def "provisioning starts a pod whose agent connects to the controller"() {
        when:
        boolean started = LiveJenkins.evaluate("${MANAGER}.provisionNewPod('k3s-agent', 'k3s')")
        // The cluster pulls the agent image first, which can take a few minutes.
        LiveJenkins.await(Duration.ofMinutes(10), 'the pod agent to come online',
            "${MANAGER}.getKubernetesNodes().any { it.toComputer()?.online }")
        Map info = LiveJenkins.evaluate("${MANAGER}.getKubernetesNodesInfo().first()")
        podName = info.kubernetes.podName

        then:
        started
        info.name
        info.offline == false
        info.kubernetes.namespace == 'default'
        info.kubernetes.cloudName == 'k3s'
        info.kubernetes.template == 'k3s-agent'
        podName
        kubectl('get', 'pods', '-n', 'default', '-o', 'name').readLines().contains("pod/${podName}".toString())
    }

    def "the agent shows up in the cross-cloud view and the listing script"() {
        expect:
        LiveJenkins.evaluate("library('cloud.CloudNodesManager').newInstance(Jenkins.get()).getAllCloudNodes().collectEntries { k, v -> [k, v.size()] }")
            .values().sum() == 1

        and:
        String listing = LiveJenkins.evaluate("""
            def output = new StringWriter()
            def binding = new Binding(args: ['--kubernetes'] as String[], out: new PrintWriter(output))
            new GroovyShell(loader, binding).evaluate(new File('/tmp/lib/src/com/github/thomasvincent/jenkinsscripts/scripts/ListCloudNodes.groovy'))
            output.toString()
        """)
        listing.contains(podName)
    }

    def "terminating the pod removes it from the cluster and from Jenkins"() {
        when:
        boolean terminated = LiveJenkins.evaluate("${MANAGER}.terminatePod('${podName}')")
        LiveJenkins.await(Duration.ofMinutes(3), 'the agent to be removed', "${MANAGER}.getKubernetesNodes().empty")

        then:
        terminated
        awaitNoPod(podName)
    }

    private String kubectl(String... arguments) {
        def result = cluster.execInContainer(['kubectl'] + (arguments as List) as String[])
        assert result.exitCode == 0, result.stderr
        return result.stdout
    }

    private boolean awaitNoPod(String name) {
        long deadline = System.nanoTime() + Duration.ofMinutes(3).toNanos()
        while (System.nanoTime() < deadline) {
            if (!kubectl('get', 'pods', '-n', 'default', '-o', 'name').readLines().contains("pod/${name}".toString())) {
                return true
            }
            Thread.sleep(3000)
        }
        return false
    }
}
