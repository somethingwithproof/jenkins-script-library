// SPDX-FileCopyrightText: 2026 Thomas Vincent
// SPDX-License-Identifier: MIT
package com.github.thomasvincent.jenkinsscripts.credentials

import com.cloudbees.groovy.cps.NonCPS
import groovy.json.JsonOutput
import groovy.json.JsonSlurperClassic
import groovy.transform.CompileStatic
import hudson.util.AtomicFileWriter
import jenkins.model.Jenkins

import java.nio.charset.StandardCharsets

/**
 * Remembers when this library last rotated each credential, in a JSON file in JENKINS_HOME.
 *
 * Jenkins keeps no such date. The file holds credential IDs, dates and a mark, never a secret. The
 * mark is a keyed hash made with a key from the controller's own secret store. It shows whether the
 * credential still holds the secret that the rotation gave it.
 */
@CompileStatic
final class CredentialHistory {

    private final File file

    CredentialHistory() {
        CredentialGuard.requireAdministrator()
        this.file = new File(Jenkins.get().rootDir, 'jenkins-script-library/credential-rotations.json')
    }

    /**
     * @return per credential ID: rotatedAt, mark, and lastUsedBefore (the last use of the old secret)
     * @throws IllegalStateException when the file cannot be read, rather than report no history
     */
    @NonCPS
    Map<String, Map<String, String>> read() {
        if (!file.exists()) {
            return [:]
        }
        try {
            return (Map<String, Map<String, String>>) new JsonSlurperClassic().parseText(file.getText('UTF-8'))
        } catch (Exception e) {
            throw new IllegalStateException("The credential rotation history cannot be read: ${file}", e)
        }
    }

    @NonCPS
    void record(String id, String rotatedAt, String lastUsedBefore, String mark) {
        Map<String, Map<String, String>> entries = read()
        entries[id] = [rotatedAt: rotatedAt, lastUsedBefore: lastUsedBefore, mark: mark]
        file.parentFile.mkdirs()
        AtomicFileWriter writer = new AtomicFileWriter(file.toPath(), StandardCharsets.UTF_8)
        try {
            writer.write(JsonOutput.prettyPrint(JsonOutput.toJson(entries)))
            writer.commit()
        } finally {
            writer.abort()
        }
    }
}
