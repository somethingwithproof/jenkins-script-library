// SPDX-FileCopyrightText: 2026 Thomas Vincent
// SPDX-License-Identifier: MIT
package com.github.thomasvincent.jenkinsscripts.credentials

import com.cloudbees.groovy.cps.NonCPS
import com.cloudbees.plugins.credentials.Credentials
import com.cloudbees.plugins.credentials.CredentialsProvider
import com.cloudbees.plugins.credentials.fingerprints.ItemCredentialsFingerprintFacet
import com.cloudbees.plugins.credentials.fingerprints.NodeCredentialsFingerprintFacet
import groovy.transform.CompileStatic
import hudson.model.Fingerprint
import hudson.model.Job
import hudson.model.Run
import jenkins.model.FingerprintFacet
import jenkins.model.Jenkins

import java.time.Instant

/**
 * Reads the uses of a credential that Jenkins has recorded.
 *
 * Plugins report a use to the Credentials plugin, which keeps it in a fingerprint. A missing or old
 * record does not prove that nothing uses the credential:
 * <ul>
 * <li>some plugins report nothing, and an administrator can turn the records off;</li>
 * <li>Jenkins cleans up records daily once the builds in them are gone, which includes the records
 *     of agent connections;</li>
 * <li>the record belongs to the stored form of the credential, so changing the credential, reloading
 *     it from configuration as code or updating its plugin can start a new one.</li>
 * </ul>
 * Callers run this as the system user, because it reads jobs of any owner.
 */
@CompileStatic
final class CredentialUsage {

    /** Goes with every result, so that nobody deletes credentials on this evidence alone. */
    static final String NOTE = 'Jenkins loses usage records when old builds are deleted and when a credential or its ' +
        'plugin changes, and some plugins record nothing. Review each credential before you delete it'

    private CredentialUsage() {
    }

    /**
     * @return lastUsed (ISO-8601, or null without a record) and usedBy (jobs, items and nodes)
     */
    @NonCPS
    static Map<String, Object> of(Credentials credential, Jenkins jenkins) {
        return read(CredentialsProvider.getFingerprintOf(credential), jenkins)
    }

    @NonCPS
    static Map<String, Object> read(Fingerprint fingerprint, Jenkins jenkins) {
        if (fingerprint == null) {
            return [lastUsed: null, usedBy: []] as Map<String, Object>
        }
        Set<String> usedBy = new TreeSet<String>()
        // The record starts with the first use, so its date holds even when the build is gone.
        long last = fingerprint.timestamp.time

        // clone() holds the table's lock, so a build that records a use meanwhile does no harm.
        Map<String, Fingerprint.RangeSet> usages = (Map<String, Fingerprint.RangeSet>) fingerprint.usages.clone()
        for (Map.Entry<String, Fingerprint.RangeSet> usage : usages.entrySet()) {
            usedBy.add(usage.key)
            last = Math.max(last, newestBuild(jenkins.getItemByFullName(usage.key, Job), usage.value))
        }
        for (FingerprintFacet facet : fingerprint.facets) {
            if (facet instanceof ItemCredentialsFingerprintFacet) {
                usedBy.add(((ItemCredentialsFingerprintFacet) facet).itemFullName)
                last = Math.max(last, facet.timestamp)
            } else if (facet instanceof NodeCredentialsFingerprintFacet) {
                usedBy.add('node ' + (((NodeCredentialsFingerprintFacet) facet).nodeName ?: 'built-in'))
                last = Math.max(last, facet.timestamp)
            }
        }
        return [lastUsed: Instant.ofEpochMilli(last).toString(), usedBy: new ArrayList<String>(usedBy)] as Map<String, Object>
    }

    /** Start time of the newest recorded build that still exists, or 0. */
    @NonCPS
    private static long newestBuild(Job job, Fingerprint.RangeSet builds) {
        if (job == null) {
            return 0L
        }
        for (Integer number : builds.listNumbersReverse()) {
            Run run = job.getBuildByNumber(number)
            if (run != null) {
                return run.startTimeInMillis
            }
        }
        return 0L
    }
}
