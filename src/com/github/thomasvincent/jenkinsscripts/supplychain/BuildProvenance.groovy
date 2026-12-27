// SPDX-FileCopyrightText: 2026 Thomas Vincent
// SPDX-License-Identifier: MIT
package com.github.thomasvincent.jenkinsscripts.supplychain

import com.cloudbees.groovy.cps.NonCPS

import hudson.model.ParametersAction
import hudson.model.Run
import java.security.MessageDigest
import java.time.Instant
import java.time.temporal.ChronoUnit
import jenkins.model.Jenkins
import jenkins.util.VirtualFile

/**
 * SLSA v1 build provenance for the archived artifacts of a build, as an unsigned in-toto statement.
 *
 * The controller computes the digests from its archive, so an agent cannot misstate them.
 * https://slsa.dev/spec/v1.2/build-provenance
 */
class BuildProvenance {

    static final String STATEMENT_TYPE = 'https://in-toto.io/Statement/v1'
    static final String PREDICATE_TYPE = 'https://slsa.dev/provenance/v1'
    static final String BUILD_TYPE =
        'https://github.com/somethingwithproof/jenkins-script-library/blob/main/docs/supply-chain.md#build-type-v1'
    private static final int BUFFER_SIZE = 65536

    /**
     * Describe how a build produced its archived artifacts.
     *
     * @param options includes and excludes (Ant patterns over the archive), sourceUri and
     *        sourceCommit (the Git source, given together)
     */
    @NonCPS
    static Map generate(Run run, Map options = [:]) {
        String rootUrl = Jenkins.get().rootUrl
        if (!rootUrl) {
            throw new IllegalStateException('Set the Jenkins URL: it identifies the builder in the provenance')
        }
        def subjects = digests(run.artifactManager.root(), (options.includes ?: '**') as String,
            options.excludes as String)
        if (subjects.empty) {
            throw new IllegalArgumentException('No archived artifacts match. Archive them before generating provenance')
        }
        def source = gitSource(options.sourceUri as String, options.sourceCommit as String)
        def metadata = [invocationId: rootUrl + run.url, startedOn: timestamp(run.startTimeInMillis)]
        if (!run.building) {
            metadata.finishedOn = timestamp(run.startTimeInMillis + run.duration)
        }
        def external = [job: run.parent.fullName] + parameters(run)
        if (source) {
            external.source = source.uri
        }
        return [
            _type: STATEMENT_TYPE,
            subject: subjects,
            predicateType: PREDICATE_TYPE,
            predicate: [
                buildDefinition: [
                    buildType: BUILD_TYPE,
                    externalParameters: external,
                    internalParameters: [buildNumber: run.number],
                    resolvedDependencies: source ? [source] : []
                ],
                runDetails: [
                    builder: [id: rootUrl, version: [jenkins: Jenkins.VERSION]],
                    metadata: metadata
                ]
            ]
        ]
    }

    /** SHA-256 of every matching file below the archive root, ordered by path. */
    @NonCPS
    static List<Map> digests(VirtualFile root, String includes, String excludes) {
        return root.list(includes, excludes, true).sort(false).collect { path ->
            [name: path, digest: [sha256: sha256(root.child(path))]]
        }
    }

    /**
     * Git source as an in-toto resource descriptor, or null when neither value is known.
     * Credentials, query and fragment never reach the statement, because it is meant to be shared.
     */
    @NonCPS
    static Map gitSource(String uri, String commit) {
        if (!uri && !commit) {
            return null
        }
        if (!uri || !(commit ==~ /[0-9a-f]{40}|[0-9a-f]{64}/)) {
            throw new IllegalArgumentException('sourceUri and a full sourceCommit hash must be given together')
        }
        return [uri: 'git+' + publicUri(uri), digest: [gitCommit: commit]]
    }

    @NonCPS
    private static String publicUri(String uri) {
        String address = withoutCredentials(uri)
        if (address == null) {
            // Do not quote the address or keep the cause: either can contain a password.
            throw new IllegalArgumentException('sourceUri is not a valid Git address')
        }
        return address
    }

    /** The address without user, password, query and fragment, or null if they cannot be told apart. */
    @NonCPS
    private static String withoutCredentials(String uri) {
        // Git also accepts host:path and user@host:path, which are SSH locations. Brackets hold an
        // IPv6 address, or a host with an optional user and port; only the address keeps them in a URL.
        def scp = uri.replaceFirst(/^\[[^\/@:\[\]]+@/, '[') =~ /^(?:[^\/@:]+@)?(\[(?=[^\]]*:)[0-9A-Fa-f:.]+(?:%[\w.-]+)?\]|\[[\w.-]+(?::\d+)?\]|[^\/@:\[\]]+):(?!\/\/)([^@]+)$/
        if (scp.matches()) {
            String host = scp.group(1).replaceFirst(/^\[([\w.-]+(?::\d+)?)\]$/, '$1')
            if (host.startsWith('[') && !validAddress(host)) {
                return null
            }
            // A URL writes the % before an IPv6 zone as %25 (RFC 6874).
            host = host.replace('%', '%25')
            return "ssh://${host}/${scp.group(2).replaceFirst('^/+', '').replaceFirst(/[?#].*/, '')}".toString()
        }
        URI parsed
        try {
            parsed = new URI(uri)
        } catch (URISyntaxException ignored) {
            return null
        }
        if (parsed.scheme == 'file' || uri.startsWith('/') || (parsed.scheme == null && !uri.contains('@'))) {
            return 'file://' + parsed.rawPath
        }
        // URI.host is null for a name with an underscore, which Git and container networks accept.
        String authority = (parsed.rawAuthority ?: '').replaceFirst(/^.*@/, '')
        boolean valid = parsed.scheme && authority ==~ /(?:[\w.-]+|\[[0-9A-Fa-f:.]+\])(?::\d+)?/
        return valid ? "${parsed.scheme}://${authority}${parsed.rawPath ?: ''}".toString() : null
    }

    /** Whether the brackets hold a well-formed IPv6 address, with or without a zone. */
    @NonCPS
    private static boolean validAddress(String host) {
        try {
            // java.net.URI refuses a hyphen in the zone, but interface names such as br-1a2b have one.
            return new URI("ssh://${host.replaceFirst(/%[\w.-]+\]$/, ']')}/").host != null
        } catch (URISyntaxException ignored) {
            return false
        }
    }

    /** Build parameters. Only the names of sensitive ones are recorded. */
    @NonCPS
    private static Map parameters(Run run) {
        def values = [:]
        def withheld = []
        run.getActions(ParametersAction).each { action ->
            action.parameters.each { parameter ->
                if (parameter.sensitive) {
                    withheld << parameter.name
                } else {
                    def value = parameter.value
                    values[parameter.name] = value instanceof Boolean || value instanceof Number ? value : value?.toString()
                }
            }
        }
        return withheld ? [parameters: values, withheldParameters: withheld] : [parameters: values]
    }

    @NonCPS
    private static String sha256(VirtualFile file) {
        MessageDigest digest = MessageDigest.getInstance('SHA-256')
        file.open().withStream { stream ->
            byte[] buffer = new byte[BUFFER_SIZE]
            int count = stream.read(buffer)
            while (count != -1) {
                digest.update(buffer, 0, count)
                count = stream.read(buffer)
            }
        }
        return digest.digest().encodeHex().toString()
    }

    @NonCPS
    private static String timestamp(long millis) {
        return Instant.ofEpochMilli(millis).truncatedTo(ChronoUnit.SECONDS).toString()
    }

}
