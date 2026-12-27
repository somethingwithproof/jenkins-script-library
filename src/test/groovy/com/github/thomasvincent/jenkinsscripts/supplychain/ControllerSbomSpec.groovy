// SPDX-FileCopyrightText: 2026 Thomas Vincent
// SPDX-License-Identifier: MIT
package com.github.thomasvincent.jenkinsscripts.supplychain

import spock.lang.Specification

class ControllerSbomSpec extends Specification {

    private static Map plugin(Map values) {
        return [group: 'org.jenkins-ci.plugins', version: '1.0', title: null, active: true, licenses: [],
                website: null, scm: null, dependencies: []] + values
    }

    def "links components, dependencies and warnings by reference"() {
        given:
        def plugins = [
            plugin(id: 'git', version: '5.0+a', title: 'Git plugin', dependencies: ['mailer', 'absent', 'credentials'],
                licenses: [[name: 'MIT', url: 'https://opensource.org/licenses/MIT'], [name: 'Other', url: null]],
                website: 'https://example.org/git', scm: 'https://example.org/git.git'),
            plugin(id: 'credentials'),
            plugin(id: 'mailer', group: null, active: false)
        ]
        def security = [available: true, warnings: [
            [id: 'SECURITY-1', component: 'core', core: true, message: 'core flaw', url: 'https://example.org/1', hidden: false],
            [id: 'SECURITY-2', component: 'git', core: false, message: 'git flaw', url: 'https://example.org/2', hidden: true]
        ]]

        when:
        def sbom = ControllerSbom.document('2.580.3', plugins, security)

        then:
        sbom.specVersion == '1.7'
        sbom.metadata.component.purl == 'pkg:maven/org.jenkins-ci.main/jenkins-war@2.580.3'
        sbom.metadata.properties == [[name: 'jenkins:security-warnings:available', value: 'true']]
        sbom.components*.name == ['credentials', 'git', 'mailer']
        sbom.components[1].purl == 'pkg:maven/org.jenkins-ci.plugins/git@5.0%2Ba'
        sbom.components[1].licenses == [
            [license: [name: 'MIT', url: 'https://opensource.org/licenses/MIT']], [license: [name: 'Other']]]
        sbom.components[1].externalReferences*.type == ['website', 'vcs']
        !sbom.components[2].containsKey('purl')
        sbom.components[2].properties[0].value == 'false'
        sbom.dependencies.find { it.ref == 'jenkins-plugin:git' }.dependsOn ==
            ['jenkins-plugin:credentials', 'jenkins-plugin:mailer']
        sbom.vulnerabilities*.affects == [[[ref: 'jenkins-core']], [[ref: 'jenkins-plugin:git']]]
        sbom.vulnerabilities*.properties*.value.flatten() == ['false', 'true']
    }

    def "states when no warning data was available"() {
        expect:
        ControllerSbom.document('2.580.3', [], [available: false, warnings: []]).metadata.properties[0].value == 'false'
    }

    def "accepts only the CycloneDX versions it can write"() {
        when:
        def sbom = ControllerSbom.document('2.580.3', [], [available: true, warnings: []], [specVersion: '1.6'])

        then:
        sbom.specVersion == '1.6'

        when:
        ControllerSbom.document('2.580.3', [], [available: true, warnings: []], [specVersion: '1.4'])

        then:
        thrown(IllegalArgumentException)
    }
}
