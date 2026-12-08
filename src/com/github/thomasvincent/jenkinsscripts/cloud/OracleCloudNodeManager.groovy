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
import hudson.model.Node
import com.oracle.cloud.baremetal.jenkins.BaremetalCloud
import com.oracle.cloud.baremetal.jenkins.BaremetalCloudAgent
import com.oracle.cloud.baremetal.jenkins.BaremetalCloudAgentTemplate
import hudson.model.Computer
import hudson.model.Label

import java.util.concurrent.TimeUnit
import java.util.logging.Level
import java.util.logging.Logger

/**
 * Manages Oracle Cloud Infrastructure (OCI) based Jenkins agent nodes.
 *
 * <p>This class provides functionality for working with OCI instances
 * that serve as Jenkins agent nodes, through the Oracle Cloud Infrastructure Compute plugin.</p>
 *
 * @author Thomas Vincent
 * @since 1.3.0
 */
class OracleCloudNodeManager extends CloudNodesManager {
    private static final Logger LOGGER = Logger.getLogger(OracleCloudNodeManager.class.getName())

    /**
     * Cached reference to the Oracle Cloud configuration.
     * Set lazily on first access.
     */
    private List<BaremetalCloud> oracleClouds = null

    /**
     * Creates a new OracleCloudNodeManager.
     *
     * <p>Initializes the manager with the current Jenkins instance.</p>
     *
     * @param jenkins The Jenkins instance to use (defaults to Jenkins.get() if null)
     */
    OracleCloudNodeManager(Jenkins jenkins = null) {
        super(jenkins)
    }

    /**
     * Gets all Oracle Cloud configurations.
     *
     * <p>Returns all BaremetalCloud instances configured in Jenkins.</p>
     *
     * @return List of BaremetalCloud configurations, or empty list if none found
     */
    @NonCPS
    List<BaremetalCloud> getOracleClouds() {
        if (this.oracleClouds == null) {
            this.oracleClouds = ErrorHandler.withErrorHandling("retrieving Oracle clouds", {
                return jenkins.clouds.findAll { it instanceof BaremetalCloud } as List<BaremetalCloud>
            }, LOGGER, [])
        }
        return this.oracleClouds
    }

    /**
     * Checks if the Oracle Cloud plugin is installed and configured.
     *
     * <p>Verifies whether there are any Oracle Cloud configurations in Jenkins.</p>
     *
     * @return true if Oracle Cloud is configured, false otherwise
     */
    @NonCPS
    boolean isProviderConfigured() {
        return super.isCloudConfigured(BaremetalCloud.class)
    }

    /**
     * Gets all Oracle Cloud agent nodes.
     *
     * <p>Returns all nodes that are managed by Oracle Cloud.</p>
     *
     * @return List of Oracle Cloud agent nodes
     */
    @NonCPS
    List<Node> getManagedNodes() {
        return getOracleCloudNodes()
    }

    /**
     * Gets all Oracle Cloud agent nodes (specific implementation).
     *
     * @return List of Oracle Cloud agent nodes
     */
    @NonCPS
    List<Node> getOracleCloudNodes() {
        return ErrorHandler.withErrorHandling("retrieving Oracle Cloud nodes", {
            return jenkins.nodes.findAll { node ->
                node instanceof BaremetalCloudAgent
            }
        }, LOGGER, [])
    }

    /**
     * Gets detailed information about all Oracle Cloud agent nodes.
     *
     * <p>Returns comprehensive information including OCI-specific details
     * for all Oracle Cloud agent nodes.</p>
     *
     * @return List of maps containing detailed node information
     */
    @NonCPS
    List<Map<String, Object>> getOracleCloudNodesInfo() {
        return ErrorHandler.withErrorHandling("getting Oracle Cloud nodes info", {
            def nodes = getOracleCloudNodes()
            def result = []

            nodes.each { node ->
                def nodeInfo = extractOracleCloudNodeInfo(node)
                if (nodeInfo) {
                    result.add(nodeInfo)
                }
            }

            return result
        }, LOGGER, [])
    }

    /**
     * {@inheritDoc}
     * Extracts Oracle Cloud-specific information for a node.
     */
    @NonCPS
    public Map<String, Object> extractProviderSpecificNodeInfo(Node node) {
        return extractOracleCloudNodeInfo(node)
    }

    /**
     * Extracts detailed information about an Oracle Cloud agent node.
     *
     * <p>Retrieves basic node information and adds OCI-specific details.</p>
     *
     * @param node The node to extract information from
     * @return Map containing detailed node information
     */
    @NonCPS
    Map<String, Object> extractOracleCloudNodeInfo(Node node) {
        ValidationUtils.requireNonNull(node, "Node instance")

        def info = extractNodeInfo(node)

        // Add Oracle Cloud-specific information if available
        if (node instanceof BaremetalCloudAgent) {
            BaremetalCloudAgent agent = (BaremetalCloudAgent) node

            return ErrorHandler.withErrorHandling("extracting Oracle Cloud node information", {
                // The agent records only its instance and template. Placement and sizing
                // come from the template it was launched from, when that still exists.
                BaremetalCloudAgentTemplate template = agent.cloud?.templates?.find { it.templateId == agent.templateId }

                info.oci = [
                    instanceId: agent.instanceId,
                    instanceName: agent.nodeName,
                    cloudName: agent.cloudName,
                    templateId: agent.templateId,
                    compartmentId: template?.compartmentId,
                    availabilityDomain: template?.availableDomain,
                    vcnId: template?.vcnId,
                    subnetId: template?.subnetId,
                    shape: template?.shape,
                    ocpus: template?.numberOfOcpus,
                    memoryInGBs: template?.memoryInGBs
                ]
                return info
            }, LOGGER, info)
        }

        return info
    }

    /**
     * Gets all available Oracle Cloud templates.
     *
     * <p>Returns all agent templates configured across all Oracle Cloud configurations.</p>
     *
     * @return List of Oracle Cloud templates
     */
    @NonCPS
    List<BaremetalCloudAgentTemplate> getResourceTemplates() {
        return getOracleCloudTemplates()
    }

    /**
     * Gets all available Oracle Cloud templates (specific implementation).
     *
     * @return List of Oracle Cloud templates
     */
    @NonCPS
    List<BaremetalCloudAgentTemplate> getOracleCloudTemplates() {
        return ErrorHandler.withErrorHandling("retrieving Oracle Cloud templates", {
            def templates = []
            getOracleClouds().each { cloud ->
                templates.addAll(cloud.getTemplates())
            }
            return templates
        }, LOGGER, [])
    }

    /**
     * Gets template information for all Oracle Cloud templates.
     *
     * <p>Returns configuration details for all Oracle Cloud templates
     * configured in Jenkins.</p>
     *
     * @return List of maps containing template information
     */
    @NonCPS
    List<Map<String, Object>> getResourceTemplatesInfo() {
        return getOracleCloudTemplatesInfo()
    }

    /**
     * Gets template information for all Oracle Cloud templates (specific implementation).
     *
     * @return List of maps containing template information
     */
    @NonCPS
    List<Map<String, Object>> getOracleCloudTemplatesInfo() {
        return ErrorHandler.withErrorHandling("getting Oracle Cloud templates info", {
            def templates = getOracleCloudTemplates()
            def result = []

            templates.each { template ->
                def templateInfo = [
                    description: template.getDescription(),
                    templateId: template.getTemplateId(),
                    compartmentId: template.getCompartmentId(),
                    availabilityDomain: template.getAvailableDomain(),
                    vcnCompartmentId: template.getVcnCompartmentId(),
                    vcnId: template.vcnId,
                    subnetCompartmentId: template.getSubnetCompartmentId(),
                    subnetId: template.subnetId,
                    imageCompartmentId: template.getImageCompartmentId(),
                    imageId: template.getImageId(),
                    shape: template.getShape(),
                    ocpus: template.getNumberOfOcpus(),
                    memoryInGBs: template.getMemoryInGBs(),
                    sshCredentials: template.getSshCredentialsId() ? "(SSH credentials configured)" : "(None)",
                    labels: template.getLabelString(),
                    mode: template.getMode()?.toString(),
                    numExecutors: template.getNumExecutors(),
                    remoteFS: template.getRemoteFS(),
                    assignPublicIP: template.getAssignPublicIP(),
                    usePublicIP: template.getUsePublicIP(),
                    timeout: template.getStartTimeoutSeconds()
                ]

                result.add(templateInfo)
            }

            return result
        }, LOGGER, [])
    }

    /**
     * Provision a new Oracle Cloud instance.
     *
     * <p>Provisions a new Oracle Cloud instance based on a template.</p>
     *
     * @param templateId The id of the template to use
     * @param cloudName The name of the Oracle Cloud configuration to use (optional, if multiple are configured)
     * @return true if provisioning was initiated successfully, false otherwise
     */
    @NonCPS
    boolean provisionNewResource(String templateIdentifier, String cloudInstanceName = null) {
        return provisionNewInstance(templateIdentifier, cloudInstanceName)
    }

    /**
     * Provision a new Oracle Cloud instance (specific implementation).
     *
     * @param templateId The id of the template to use
     * @param cloudName The name of the Oracle Cloud configuration to use (optional, if multiple are configured)
     * @return true if provisioning was initiated successfully, false otherwise
     */
    @NonCPS
    boolean provisionNewInstance(String templateId, String cloudName = null) {
        ValidationUtils.requireNonEmpty(templateId, "Template ID")

        return ErrorHandler.withErrorHandling("provisioning new Oracle Cloud instance", {
            def clouds = cloudName ?
                getOracleClouds().findAll { it.name == cloudName } :
                getOracleClouds()

            if (clouds.isEmpty()) {
                LOGGER.warning("No Oracle Cloud configurations found${cloudName ? " with name '${cloudName}'" : ""}")
                return false
            }

            // Find template by ID
            for (cloud in clouds) {
                def template = cloud.getTemplates().find { String.valueOf(it.getTemplateId()) == templateId }
                if (template) {
                    // The plugin provisions by label, so make sure the label leads back to this template.
                    if (!template.labelAtoms) {
                        LOGGER.warning("Template ${templateId} has no label, so it cannot be provisioned on request")
                        return false
                    }
                    Label label = template.labelAtoms.first()
                    if (cloud.getTemplate(label)?.templateId != template.templateId) {
                        LOGGER.warning("Template ${templateId} cannot be selected by label; another template matches first")
                        return false
                    }

                    // Outside the node provisioner nobody registers the planned agents, so add each one when it is ready.
                    cloud.provision(label, 1).each { planned ->
                        Computer.threadPoolForRemoting.submit {
                            ErrorHandler.withErrorHandling("registering Oracle Cloud agent ${planned.displayName}", {
                                // Bounded wait, and no second registration if the plugin already added the agent.
                                def agent = planned.future.get(30, TimeUnit.MINUTES)
                                if (jenkins.getNode(agent.nodeName) == null) {
                                    jenkins.addNode(agent)
                                }
                            }, LOGGER, null)
                        }
                    }
                    LOGGER.info("Provisioning initiated for new Oracle Cloud instance from template: ${templateId}")
                    return true
                }
            }

            LOGGER.warning("No Oracle Cloud template found with ID: ${templateId}")
            return false
        }, LOGGER, false)
    }

    /**
     * Terminates an Oracle Cloud instance.
     *
     * <p>Terminates the specified Oracle Cloud instance and removes it from Jenkins.</p>
     *
     * @param instanceId The instance ID to terminate
     * @return true if termination was initiated successfully, false otherwise
     */
    @NonCPS
    boolean terminateResource(String resourceIdentifier, String nodeNameHint = null) {
        return terminateInstance(resourceIdentifier)
    }

    /**
     * Terminates an Oracle Cloud instance (specific implementation).
     *
     * @param instanceId The instance ID to terminate
     * @return true if termination was initiated successfully, false otherwise
     */
    @NonCPS
    boolean terminateInstance(String instanceId) {
        ValidationUtils.requireNonEmpty(instanceId, "Instance ID")

        return ErrorHandler.withErrorHandling("terminating Oracle Cloud instance", {
            // Find node by instance ID
            def nodes = getOracleCloudNodesInfo()
            def nodeInfo = nodes.find { it.oci?.instanceId == instanceId }

            if (!nodeInfo) {
                LOGGER.warning("No Oracle Cloud instance found with ID: ${instanceId}")
                return false
            }

            // Get the node and its computer
            def node = jenkins.getNode(nodeInfo.name as String)
            if (!(node instanceof BaremetalCloudAgent)) {
                LOGGER.warning("Node not found or not an Oracle Cloud node: ${nodeInfo.name}")
                return false
            }

            // Terminating the agent stops the instance and removes the node from Jenkins.
            ((BaremetalCloudAgent) node).terminate()

            LOGGER.info("Oracle Cloud instance termination initiated for: ${instanceId}")
            return true
        }, LOGGER, false)
    }

    /**
     * Formats Oracle Cloud node information for display.
     *
     * <p>Creates a human-readable representation of Oracle Cloud node details.</p>
     *
     * @param nodeInfo The node information map to format
     * @return Formatted string with Oracle Cloud node details
     */
    @NonCPS
    String formatProviderNodeInfo(Map<String, Object> nodeInfo) {
        if (nodeInfo == null || nodeInfo.isEmpty()) {
            return "No information available"
        }

        StringBuilder builder = new StringBuilder()
        builder.append("Oracle Cloud Node: ${nodeInfo.name}\n")

        // Basic node information
        builder.append("Status: ${nodeInfo.offline ? 'OFFLINE' : 'ONLINE'}\n")
        if (nodeInfo.offline && nodeInfo.offlineCause) {
            builder.append("Offline Cause: ${nodeInfo.offlineCause}\n")
        }
        builder.append("Executors: ${nodeInfo.numExecutors}\n")
        builder.append("Labels: ${nodeInfo.labels}\n")

        // OCI-specific information
        if (nodeInfo.oci) {
            builder.append("\nOracle Cloud Details:\n")
            builder.append("  Instance ID: ${nodeInfo.oci.instanceId}\n")
            builder.append("  Availability Domain: ${nodeInfo.oci.availabilityDomain}\n")
            builder.append("  Compartment ID: ${nodeInfo.oci.compartmentId}\n")
            builder.append("  Shape: ${nodeInfo.oci.shape}\n")
            if (nodeInfo.oci.ocpus) {
                builder.append("  OCPUs: ${nodeInfo.oci.ocpus}\n")
            }
            if (nodeInfo.oci.memoryInGBs) {
                builder.append("  Memory (GB): ${nodeInfo.oci.memoryInGBs}\n")
            }
            builder.append("  Template ID: ${nodeInfo.oci.templateId}\n")
        }

        return builder.toString()
    }

    /**
     * Formats node information with the Oracle Cloud details included.
     *
     * @param nodeInfo The node information map to format
     * @return Formatted string with Oracle Cloud node details
     */
    @Override
    @NonCPS
    String formatNodeInfo(Map<String, Object> nodeInfo) {
        return formatProviderNodeInfo(nodeInfo)
    }

    /**
     * Gets Oracle Cloud nodes if the specified cloud class matches BaremetalCloud.
     *
     * <p>Overrides the base implementation to provide specific node retrieval
     * for Oracle Cloud.</p>
     *
     * @param cloudClassToCheck The specific cloud class type to check against.
     * @return List of Oracle Cloud nodes if cloudClassToCheck is BaremetalCloud, otherwise an empty list.
     */
    @Override
    @NonCPS
    protected List<Node> getCloudNodes(Class cloudClassToCheck) {
        if (BaremetalCloud.class.isAssignableFrom(cloudClassToCheck)) {
            // Delegate to the method that specifically gets Oracle Cloud nodes
            return getOracleCloudNodes()
        }
        // This manager specifically handles Oracle Cloud, so return empty for other types
        return []
    }
}
