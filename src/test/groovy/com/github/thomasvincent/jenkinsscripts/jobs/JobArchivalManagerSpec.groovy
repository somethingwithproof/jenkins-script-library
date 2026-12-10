// SPDX-FileCopyrightText: 2026 Thomas Vincent <thomasvincent@gmail.com>
// SPDX-License-Identifier: MIT

package com.github.thomasvincent.jenkinsscripts.jobs

import java.nio.file.Files
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream
import jenkins.model.Jenkins
import spock.lang.Specification

class JobArchivalManagerSpec extends Specification {

    private File archiveDir

    def setup() {
        archiveDir = Files.createTempDirectory('job-archives-').toFile()
    }

    def cleanup() {
        archiveDir.deleteDir()
    }

    private File writeArchive(String name, String metadataJson) {
        File file = new File(archiveDir, name)
        ZipOutputStream zip = new ZipOutputStream(new FileOutputStream(file))
        try {
            zip.putNextEntry(new ZipEntry('job.xml'))
            zip.write('<project/>'.getBytes('UTF-8'))
            zip.closeEntry()
            zip.putNextEntry(new ZipEntry('metadata.json'))
            zip.write(metadataJson.getBytes('UTF-8'))
            zip.closeEntry()
        } finally {
            zip.close()
        }
        return file
    }

    private static Object roundTrip(Object value) {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream()
        new ObjectOutputStream(bytes).withCloseable { it.writeObject(value) }
        return new ObjectInputStream(new ByteArrayInputStream(bytes.toByteArray())).withCloseable { it.readObject() }
    }

    def "listArchives returns metadata as plain serializable maps, not LazyMap"() {
        given:
        writeArchive('legacy_2026-12-10_12-30-00.zip', '''{
            "jobName": "legacy",
            "timestamp": "2026-12-10T12:30:00+0000",
            "reason": "done",
            "additionalMetadata": {"owner": "alice", "tags": "a,b"}
        }''')
        def manager = new JobArchivalManager(Mock(Jenkins), archiveDir)

        when:
        List<JobArchive> archives = manager.listArchives()

        then:
        archives.size() == 1
        archives[0].jobName == 'legacy'
        archives[0].reason == 'done'
        archives[0].metadata == [owner: 'alice', tags: 'a,b']
        archives[0].metadata.getClass().name.startsWith('java.util.')
        roundTrip(archives[0].metadata) == [owner: 'alice', tags: 'a,b']
    }
}
