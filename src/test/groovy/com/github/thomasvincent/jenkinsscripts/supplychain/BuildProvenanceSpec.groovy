// SPDX-FileCopyrightText: 2026 Thomas Vincent
// SPDX-License-Identifier: MIT
package com.github.thomasvincent.jenkinsscripts.supplychain

import java.nio.file.Path
import jenkins.util.VirtualFile
import spock.lang.Specification
import spock.lang.TempDir

class BuildProvenanceSpec extends Specification {

    private static final String COMMIT = 'a' * 40

    @TempDir
    Path archive

    def "hashes matching files below the archive root"() {
        given:
        archive.resolve('dist').toFile().mkdirs()
        archive.resolve('dist/b.txt').toFile().text = 'abc'
        archive.resolve('dist/a.txt').toFile().text = ''
        archive.resolve('notes.txt').toFile().text = 'ignored'

        expect:
        BuildProvenance.digests(VirtualFile.forFile(archive.toFile()), '**', 'notes.txt') == [
            [name: 'dist/a.txt', digest: [sha256: 'e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855']], // pragma: allowlist secret
            [name: 'dist/b.txt', digest: [sha256: 'ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad']] // pragma: allowlist secret
        ]
    }

    def "records #address as #expected"() {
        expect:
        BuildProvenance.gitSource(address, COMMIT) == [uri: expected, digest: [gitCommit: COMMIT]]

        where:
        address                                         || expected
        'https://example.org/team/app.git'              || 'git+https://example.org/team/app.git'
        'https://user:s3cr%40t@example.org:8443/a.git'  || 'git+https://example.org:8443/a.git' // pragma: allowlist secret
        'https://example.org/a.git?access=s3cret#x'     || 'git+https://example.org/a.git'
        'git@example.org:team/app.git'                  || 'git+ssh://example.org/team/app.git'
        'ssh://git@example.org/team/app.git'            || 'git+ssh://example.org/team/app.git'
        'https://user:s3cret@git_server:3000/a.git'     || 'git+https://git_server:3000/a.git' // pragma: allowlist secret
        'https://[2001:db8::1]:8443/a.git'              || 'git+https://[2001:db8::1]:8443/a.git'
        'example.org:team/app.git?access=s3cret'        || 'git+ssh://example.org/team/app.git'
        'git@[::1]:repo'                                || 'git+ssh://[::1]/repo'
        '[2001:db8::1]:/srv/app.git'                    || 'git+ssh://[2001:db8::1]/srv/app.git'
        'git@[fe80::1%eth0]:repo'                       || 'git+ssh://[fe80::1%25eth0]/repo'
        'git@[fe80::1%br-1a2b]:repo'                    || 'git+ssh://[fe80::1%25br-1a2b]/repo'
        'git@[example.org:2222]:team/app.git'           || 'git+ssh://example.org:2222/team/app.git'
        'git@[git_server]:team/app.git'                 || 'git+ssh://git_server/team/app.git'
        '[git@example.org:2222]:team/app.git'           || 'git+ssh://example.org:2222/team/app.git'
        '/srv/git/app.git'                              || 'git+file:///srv/git/app.git'
        'file:///srv/git/app.git'                       || 'git+file:///srv/git/app.git'
    }

    def "a malformed address is rejected without repeating it"() {
        when:
        BuildProvenance.gitSource(address, COMMIT)

        then:
        def error = thrown(IllegalArgumentException)
        !error.message.contains('s3cret')

        where:
        address << ['https://user:s3cret/x@example.org/a.git', 'https://user:s3cret%@example.org/a.git', // pragma: allowlist secret
                    'https://user:s3cret @example.org/a.git', 'user:s3cret@example.org/a.git', // pragma: allowlist secret
                    'user:s3cret#1@example.org/a.git', 's3cret@example.org/a.git', // pragma: allowlist secret
                    'git@[s3cret:a.git', 'git@[:::]:repo', 'git@[dead:beef]:repo', '[user:s3cret@example.org]:a.git'] // pragma: allowlist secret
    }

    def "a source needs both an address and a full commit hash"() {
        expect:
        BuildProvenance.gitSource(null, null) == null

        when:
        BuildProvenance.gitSource(address, commit)

        then:
        thrown(IllegalArgumentException)

        where:
        address                     | commit
        'https://example.org/a.git' | null
        null                        | COMMIT
        'https://example.org/a.git' | 'main'
        'https://example.org/a.git' | 'abc1234'
    }
}
