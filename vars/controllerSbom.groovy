// SPDX-FileCopyrightText: 2026 Thomas Vincent
// SPDX-License-Identifier: MIT
import com.cloudbees.groovy.cps.NonCPS
import com.github.thomasvincent.jenkinsscripts.supplychain.ControllerSbom
import groovy.json.JsonOutput
import jenkins.model.Jenkins

/** Write a CycloneDX SBOM of the controller, e.g. controllerSbom(file: 'jenkins.cdx.json'). */
def call(Map args = [:]) {
    String file = args.file ?: 'jenkins-controller.cdx.json'
    Map result = generate(args.specVersion as String)
    writeFile file: file, text: result.json, encoding: 'UTF-8'
    if (args.archive != false) {
        archiveArtifacts artifacts: file, fingerprint: true
    }
    if (!result.warningsAvailable) {
        echo '[controllerSbom] Update site data is missing, so the SBOM may omit known vulnerabilities'
    }
    return [file: file, components: result.components, vulnerabilities: result.vulnerabilities,
        warningsAvailable: result.warningsAvailable]
}

@NonCPS
private Map generate(String specVersion) {
    Map sbom = ControllerSbom.generate(Jenkins.get(), [specVersion: specVersion])
    return [
        json: JsonOutput.prettyPrint(JsonOutput.toJson(sbom)),
        components: sbom.components.size(),
        vulnerabilities: sbom.vulnerabilities.collect { entry -> entry.id }.unique(),
        warningsAvailable: sbom.metadata.properties[0].value == 'true'
    ]
}
