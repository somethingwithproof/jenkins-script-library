// SPDX-FileCopyrightText: 2026 Thomas Vincent
// SPDX-License-Identifier: MIT
import com.cloudbees.groovy.cps.NonCPS
import com.github.thomasvincent.jenkinsscripts.supplychain.BuildProvenance
import groovy.json.JsonOutput

/** Write SLSA provenance for artifacts this build has archived, e.g. buildProvenance(includes: 'dist/**'). */
def call(Map args = [:]) {
    String file = args.file ?: 'provenance.intoto.json'
    // A statement cannot describe itself, so leave out a copy archived by an earlier call.
    Map options = [
        includes: args.includes,
        excludes: [args.excludes, file].findAll { it }.join(','),
        sourceUri: args.containsKey('sourceUri') ? args.sourceUri : env.GIT_URL,
        sourceCommit: args.containsKey('sourceCommit') ? args.sourceCommit : env.GIT_COMMIT
    ]
    if (!options.sourceUri && !options.sourceCommit) {
        echo '[buildProvenance] No Git source is known. Pass sourceUri and sourceCommit to record it'
    }
    Map result = generate(options)
    writeFile file: file, text: result.json, encoding: 'UTF-8'
    if (args.archive != false) {
        archiveArtifacts artifacts: file, fingerprint: true
    }
    return [file: file, subjects: result.subjects]
}

@NonCPS
private Map generate(Map options) {
    Map statement = BuildProvenance.generate(currentBuild.rawBuild, options)
    return [
        json: JsonOutput.prettyPrint(JsonOutput.toJson(statement)),
        subjects: statement.subject.collect { subject -> [name: subject.name, sha256: subject.digest.sha256] }
    ]
}
