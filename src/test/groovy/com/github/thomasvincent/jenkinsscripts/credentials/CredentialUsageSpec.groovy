// SPDX-FileCopyrightText: 2026 Thomas Vincent
// SPDX-License-Identifier: MIT
package com.github.thomasvincent.jenkinsscripts.credentials

import com.cloudbees.plugins.credentials.fingerprints.ItemCredentialsFingerprintFacet
import com.cloudbees.plugins.credentials.fingerprints.NodeCredentialsFingerprintFacet
import hudson.model.Fingerprint
import hudson.model.Job
import hudson.model.Run
import jenkins.model.Jenkins
import spock.lang.Specification

import java.time.Instant

class CredentialUsageSpec extends Specification {

    private static final Instant FIRST = Instant.parse('2027-01-01T00:00:00Z')
    private static final Instant LATER = Instant.parse('2027-05-01T00:00:00Z')

    private static Fingerprint.RangeSet builds(int... numbers) {
        Fingerprint.RangeSet set = new Fingerprint.RangeSet()
        numbers.each { set.add(it) }
        return set
    }

    private Fingerprint fingerprint(Map<String, Fingerprint.RangeSet> usages, List facets = []) {
        return Stub(Fingerprint) {
            getTimestamp() >> Date.from(FIRST)
            getUsages() >> new Hashtable(usages)
            getFacets() >> facets
        }
    }

    def "the later of the Jenkins record and the saved date counts"() {
        expect:
        CredentialVault.lastUse([lastUsed: recorded], [lastUsedBefore: saved]) == result

        where:
        recorded                   | saved                  || result
        '2027-01-01T00:00:00Z'     | '2027-05-01T00:00:00Z' || '2027-05-01T00:00:00Z'
        '2027-05-01T00:00:00Z'     | '2027-01-01T00:00:00Z' || '2027-05-01T00:00:00Z'
        '2027-05-01T00:00:00.500Z' | '2027-05-01T00:00:00Z' || '2027-05-01T00:00:00.500Z'
        null                       | '2027-01-01T00:00:00Z' || '2027-01-01T00:00:00Z'
        '2027-01-01T00:00:00Z'     | null                   || '2027-01-01T00:00:00Z'
        null                       | null                   || null
    }

    def "no record gives no date"() {
        expect:
        CredentialUsage.read(null, Stub(Jenkins)) == [lastUsed: null, usedBy: []]
    }

    def "a job in a folder counts with its newest build that still exists"() {
        given:
        Job job = Stub(Job) {
            getBuildByNumber(3) >> null
            getBuildByNumber(2) >> Stub(Run) { getStartTimeInMillis() >> LATER.toEpochMilli() }
        }
        Jenkins jenkins = Stub(Jenkins) { getItemByFullName('team/app', Job) >> job }

        expect:
        CredentialUsage.read(fingerprint(['team/app': builds(1, 2, 3)]), jenkins) ==
            [lastUsed: LATER.toString(), usedBy: ['team/app']]
    }

    def "a deleted job leaves its name and the date of the first use"() {
        given:
        Jenkins jenkins = Stub(Jenkins) { getItemByFullName(_, _) >> null }

        expect:
        CredentialUsage.read(fingerprint(['gone': builds(1)]), jenkins) ==
            [lastUsed: FIRST.toString(), usedBy: ['gone']]
    }

    def "items and nodes count with the time of their record"() {
        given:
        def item = Stub(ItemCredentialsFingerprintFacet) {
            getItemFullName() >> 'team/scan'
            getTimestamp() >> FIRST.toEpochMilli()
        }
        def node = Stub(NodeCredentialsFingerprintFacet) {
            getNodeName() >> 'linux-1'
            getTimestamp() >> LATER.toEpochMilli()
        }

        expect:
        CredentialUsage.read(fingerprint([:], [item, node]), Stub(Jenkins)) ==
            [lastUsed: LATER.toString(), usedBy: ['node linux-1', 'team/scan']]
    }
}
