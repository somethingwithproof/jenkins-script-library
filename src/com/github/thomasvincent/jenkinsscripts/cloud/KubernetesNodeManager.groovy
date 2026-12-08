// SPDX-FileCopyrightText: 2025-2026 Thomas Vincent <thomasvincent@gmail.com>
// SPDX-License-Identifier: MIT

/*
 * MIT License
 *
 * Copyright (c) 2023-2025 Thomas Vincent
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

package com.github.thomasvincent.jenkinsscripts.cloud

import com.cloudbees.groovy.cps.NonCPS
import com.github.thomasvincent.jenkinsscripts.util.ValidationUtils
import com.github.thomasvincent.jenkinsscripts.util.ErrorHandler

import jenkins.model.Jenkins
import hudson.model.Computer
import hudson.model.Label
import hudson.model.Node
import hudson.slaves.Cloud
import org.csanchez.jenkins.plugins.kubernetes.KubernetesCloud
import org.csanchez.jenkins.plugins.kubernetes.KubernetesSlave
import org.csanchez.jenkins.plugins.kubernetes.PodTemplate

import java.util.concurrent.TimeUnit
import java.util.logging.Level
import java.util.logging.Logger

/**
 * Manages Kubernetes-based Jenkins agent nodes.
 *
 * <p>This class provides functionality for working with Kubernetes pods
 * that serve as Jenkins agent nodes, through the Kubernetes Plugin.</p>
 *
 * @author Thomas Vincent
 * @since 1.1.0
 */
class KubernetesNodeManager extends CloudNodesManager {
    private static final Logger LOGGER = Logger.getLogger(KubernetesNodeManager.class.getName())

    /**
     * Cached reference to the Kubernetes cloud configuration.
     * Set lazily on first access.
     */
    private List<KubernetesCloud> kubeClouds = null

    /**
     * Creates a new KubernetesNodeManager.
     *
     * <p>Initializes the manager with the current Jenkins instance.</p>
     *
     * @param jenkins The Jenkins instance to use (defaults to Jenkins.get() if null)
     */
    KubernetesNodeManager(Jenkins jenkins = null) {
        super(jenkins)
    }

    /**
     * Gets all Kubernetes cloud configurations.
     *
     * <p>Returns all KubernetesCloud instances configured in Jenkins.</p>
     *
     * @return List of KubernetesCloud configurations, or empty list if none found
     */
    @NonCPS
    List<KubernetesCloud> getKubernetesClouds() {
        if (kubeClouds == null) {
            kubeClouds = ErrorHandler.withErrorHandling("retrieving Kubernetes clouds", {
                return jenkins.clouds.findAll { it instanceof KubernetesCloud } as List<KubernetesCloud>
            }, LOGGER, [])
        }
        return kubeClouds
    }

    /**
     * Checks if the Kubernetes cloud plugin is installed and configured.
     *
     * <p>Verifies whether there are any Kubernetes clouds configured in Jenkins.</p>
     *
     * @return true if Kubernetes cloud is configured, false otherwise
     */
    @NonCPS
    boolean isKubernetesCloudConfigured() {
        return !getKubernetesClouds().isEmpty()
    }

    /**
     * Gets all Kubernetes agent nodes.
     *
     * <p>Returns all nodes that are managed by Kubernetes clouds.</p>
     *
     * @return List of Kubernetes agent nodes
     */
    @NonCPS
    List<Node> getKubernetesNodes() {
        return ErrorHandler.withErrorHandling("retrieving Kubernetes nodes", {
            // Find nodes that are instances of KubernetesSlave
            return jenkins.nodes.findAll { node ->
                node instanceof KubernetesSlave
            }
        }, LOGGER, [])
    }

    /**
     * Gets detailed information about all Kubernetes agent nodes.
     *
     * <p>Returns comprehensive information including Kubernetes-specific details
     * for all Kubernetes agent nodes.</p>
     *
     * @return List of maps containing detailed node information
     */
    @NonCPS
    List<Map<String, Object>> getKubernetesNodesInfo() {
        return ErrorHandler.withErrorHandling("getting Kubernetes nodes info", {
            def nodes = getKubernetesNodes()
            def result = []

            nodes.each { node ->
                def nodeInfo = extractKubernetesNodeInfo(node)
                if (nodeInfo) {
                    result.add(nodeInfo)
                }
            }

            return result
        }, LOGGER, [])
    }

    /**
     * Extracts detailed information about a Kubernetes agent node.
     *
     * <p>Retrieves basic node information and adds Kubernetes-specific details.</p>
     *
     * @param node The node to extract information from
     * @return Map containing detailed node information
     */
    @NonCPS
    Map<String, Object> extractKubernetesNodeInfo(Node node) {
        ValidationUtils.requireNonNull(node, "Node instance")

        def info = extractNodeInfo(node)

        // Add Kubernetes-specific information if available
        if (node instanceof KubernetesSlave) {
            def kubeSlave = node as KubernetesSlave

            return ErrorHandler.withErrorHandling("extracting Kubernetes node information", {
                info.kubernetes = [
                    podName: kubeSlave.getPodName(),
                    namespace: kubeSlave.getNamespace(),
                    cloudName: kubeSlave.getCloudName(),
                    template: kubeSlave.getTemplateOrNull()?.label,
                    containers: extractContainerInfo(kubeSlave)
                ]

                return info
            }, LOGGER, info)
        }

        return info
    }

    /**
     * Extracts container information from a Kubernetes slave.
     *
     * <p>Attempts to retrieve container specifications from the pod template.</p>
     *
     * @param kubeSlave The KubernetesSlave to extract container info from
     * @return List of container information maps
     */
    @NonCPS
    private List<Map<String, Object>> extractContainerInfo(KubernetesSlave kubeSlave) {
        return ErrorHandler.withErrorHandling("extracting container information", {
            def result = []
            // The agent keeps the template it was created from; null once the template is deleted.
            if (kubeSlave != null) {
                def template = kubeSlave.getTemplateOrNull()
                if (template) {
                    template.getContainers().each { container ->
                        result.add([
                            name: container.name,
                            image: container.image,
                            resourceLimitCpu: container.resourceLimitCpu,
                            resourceLimitMemory: container.resourceLimitMemory,
                            resourceRequestCpu: container.resourceRequestCpu,
                            resourceRequestMemory: container.resourceRequestMemory,
                            workingDir: container.workingDir,
                            ports: container.ports?.collect { it.toString() }
                        ])
                    }
                }
            }

            return result
        }, LOGGER, [])
    }

    /**
     * Gets all available Kubernetes pod templates.
     *
     * <p>Returns all pod templates configured across all Kubernetes clouds.</p>
     *
     * @return List of pod templates
     */
    @NonCPS
    List<PodTemplate> getPodTemplates() {
        return ErrorHandler.withErrorHandling("retrieving pod templates", {
            def templates = []
            getKubernetesClouds().each { cloud ->
                templates.addAll(cloud.getTemplates())
            }
            return templates
        }, LOGGER, [])
    }

    /**
     * Gets template information for all pod templates.
     *
     * <p>Returns configuration details for all pod templates
     * configured in Jenkins.</p>
     *
     * @return List of maps containing template information
     */
    @NonCPS
    List<Map<String, Object>> getPodTemplatesInfo() {
        return ErrorHandler.withErrorHandling("getting pod templates info", {
            def templates = getPodTemplates()
            def result = []

            templates.each { template ->
                def templateInfo = [
                    name: template.name,
                    label: template.label,
                    namespace: template.namespace,
                    nodeUsageMode: template.nodeUsageMode?.toString(),
                    serviceAccount: template.serviceAccount,
                    idleMinutes: template.idleMinutes,
                    slaveConnectTimeout: template.slaveConnectTimeout,
                    containers: template.containers?.collect { container ->
                        [
                            name: container.name,
                            image: container.image,
                            workingDir: container.workingDir,
                            command: container.command,
                            args: container.args
                        ]
                    }
                ]

                result.add(templateInfo)
            }

            return result
        }, LOGGER, [])
    }

    /**
     * Provision a new Kubernetes pod.
     *
     * <p>Provisions a new Kubernetes pod based on a template.</p>
     *
     * @param templateLabel The label of the template to use
     * @param cloudName The name of the Kubernetes cloud to use (optional, if multiple are configured)
     * @return true if provisioning was initiated successfully, false otherwise
     */
    @NonCPS
    boolean provisionNewPod(String templateLabel, String cloudName = null) {
        ValidationUtils.requireNonEmpty(templateLabel, "Template label")

        return ErrorHandler.withErrorHandling("provisioning new Kubernetes pod", {
            def clouds = cloudName ?
                getKubernetesClouds().findAll { it.name == cloudName } :
                getKubernetesClouds()

            if (clouds.isEmpty()) {
                LOGGER.warning("No Kubernetes clouds found${cloudName ? " with name '${cloudName}'" : ""}")
                return false
            }

            // Find template by label
            for (cloud in clouds) {
                def template = cloud.getTemplates().find { it.label == templateLabel }
                if (template) {
                    // The plugin provisions by label, so make sure the label leads back to this template.
                    // A pod template's label field can hold several labels; any one of them selects it.
                    Label label = Label.get(templateLabel.tokenize().first())
                    if (!cloud.getTemplate(label)?.is(template)) {
                        LOGGER.warning("Template ${templateLabel} cannot be selected by label; another template matches first")
                        return false
                    }

                    // Outside the node provisioner nobody registers the planned agents, so add each one when it is ready.
                    cloud.provision(new Cloud.CloudState(label, 0), 1).each { planned ->
                        Computer.threadPoolForRemoting.submit {
                            ErrorHandler.withErrorHandling("registering Kubernetes agent ${planned.displayName}", {
                                // Bounded wait, and no second registration if the plugin already added the agent.
                                def agent = planned.future.get(30, TimeUnit.MINUTES)
                                if (jenkins.getNode(agent.nodeName) == null) {
                                    jenkins.addNode(agent)
                                }
                            }, LOGGER, null)
                        }
                    }
                    LOGGER.info("Provisioning initiated for new Kubernetes pod from template: ${templateLabel}")
                    return true
                }
            }

            LOGGER.warning("No Kubernetes template found with label: ${templateLabel}")
            return false
        }, LOGGER, false)
    }

    /**
     * Terminates a Kubernetes pod.
     *
     * <p>Terminates the specified Kubernetes pod and removes it from Jenkins.</p>
     *
     * @param podName The pod name to terminate
     * @return true if termination was initiated successfully, false otherwise
     */
    @NonCPS
    boolean terminatePod(String podName) {
        ValidationUtils.requireNonEmpty(podName, "Pod name")

        return ErrorHandler.withErrorHandling("terminating Kubernetes pod", {
            def node = jenkins.nodes.find { it instanceof KubernetesSlave && it.podName == podName }
            if (!node) {
                LOGGER.warning("No Kubernetes pod found with name: ${podName}")
                return false
            }

            // Terminate the pod
            node.terminate()

            LOGGER.info("Kubernetes pod termination initiated for: ${podName}")
            return true
        }, LOGGER, false)
    }

    /**
     * Formats Kubernetes node information for display.
     *
     * <p>Creates a human-readable representation of Kubernetes node details.</p>
     *
     * @param nodeInfo The node information map to format
     * @return Formatted string with Kubernetes node details
     */
    @Override
    @NonCPS
    String formatNodeInfo(Map<String, Object> nodeInfo) {
        if (!nodeInfo) {
            return "No information available"
        }

        StringBuilder builder = new StringBuilder()
        builder.append("Kubernetes Node: ${nodeInfo.name}\n")

        // Basic node information
        builder.append("Status: ${nodeInfo.offline ? 'OFFLINE' : 'ONLINE'}\n")
        if (nodeInfo.offline && nodeInfo.offlineCause) {
            builder.append("Offline Cause: ${nodeInfo.offlineCause}\n")
        }
        builder.append("Executors: ${nodeInfo.numExecutors}\n")
        builder.append("Labels: ${nodeInfo.labels}\n")

        // Kubernetes-specific information
        if (nodeInfo.kubernetes) {
            builder.append("\nKubernetes Details:\n")
            builder.append("  Pod Name: ${nodeInfo.kubernetes.podName}\n")
            builder.append("  Namespace: ${nodeInfo.kubernetes.namespace}\n")
            builder.append("  Cloud: ${nodeInfo.kubernetes.cloudName}\n")
            builder.append("  Template: ${nodeInfo.kubernetes.template}\n")

            if (nodeInfo.kubernetes.containers) {
                builder.append("\n  Containers:\n")
                nodeInfo.kubernetes.containers.each { container ->
                    builder.append("    Name: ${container.name}\n")
                    builder.append("    Image: ${container.image}\n")
                    if (container.resourceLimitCpu) {
                        builder.append("    CPU Limit: ${container.resourceLimitCpu}\n")
                    }
                    if (container.resourceLimitMemory) {
                        builder.append("    Memory Limit: ${container.resourceLimitMemory}\n")
                    }
                    if (container.workingDir) {
                        builder.append("    Working Dir: ${container.workingDir}\n")
                    }
                    if (container.ports) {
                        builder.append("    Ports: ${container.ports.join(', ')}\n")
                    }
                    builder.append("\n")
                }
            }
        }

        return builder.toString()
    }
}
