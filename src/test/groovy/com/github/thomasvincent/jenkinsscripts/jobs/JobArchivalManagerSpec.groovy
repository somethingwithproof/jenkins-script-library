// SPDX-FileCopyrightText: 2026 Thomas Vincent <thomasvincent@gmail.com>
// SPDX-License-Identifier: MIT

package com.github.thomasvincent.jenkinsscripts.jobs

import groovy.json.JsonSlurperClassic
import hudson.model.Job
import hudson.model.Run
import java.nio.file.Files
import java.util.zip.ZipEntry
import java.util.zip.ZipFile
import java.util.zip.ZipOutputStream
import jenkins.model.Jenkins
import org.mockito.MockedStatic
import org.mockito.Mockito
import spock.lang.Specification

class JobArchivalManagerSpec extends Specification {

    private File archiveDir
    private TimeZone originalZone
    private MockedStatic<Jenkins> controller

    def setup() {
        controller = Mockito.mockStatic(Jenkins)
        controller.when { Jenkins.get() }.thenReturn(Mockito.mock(Jenkins))
        archiveDir = Files.createTempDirectory('job-archives-').toFile()
        // A zone with a non-zero offset, so the offset and wall-clock fields are really exercised.
        originalZone = TimeZone.getDefault()
        TimeZone.setDefault(TimeZone.getTimeZone('America/New_York'))
    }

    def cleanup() {
        controller.close()
        TimeZone.setDefault(originalZone)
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

    def "archiveJob names the file and stamps metadata in the legacy local-time formats"() {
        given:
        Jenkins jenkins = Mock(Jenkins)
        Job job = Mock(Job)
        job.getFullName() >> 'legacy'
        job.writeConfigDotXml(_) >> { OutputStream out -> out.write('<project/>'.getBytes('UTF-8')) }
        jenkins.getItemByFullName('legacy', Job) >> job
        def manager = new JobArchivalManager(jenkins, archiveDir)
        Date before = new Date(System.currentTimeMillis() - 1000L)

        when:
        JobArchive archive = manager.archiveJob('legacy', 'done')
        Map metadata = readMetadata(new File(archive.archivePath))

        then: "file name is yyyy-MM-dd_HH-mm-ss in the default zone"
        new File(archive.archivePath).name ==~ /legacy_\d{4}-\d{2}-\d{2}_\d{2}-\d{2}-\d{2}\.zip/

        and: "metadata timestamp is yyyy-MM-dd'T'HH:mm:ssZ with an RFC 822 offset such as -0500"
        metadata.timestamp ==~ /\d{4}-\d{2}-\d{2}T\d{2}:\d{2}:\d{2}-0[45]00/

        and: "listArchives reads that timestamp back to the same instant (whole seconds)"
        Date parsed = manager.listArchives()[0].timestamp
        parsed.time >= before.time - 1000L
        parsed.time <= System.currentTimeMillis() + 1000L
    }

    def "listArchives falls back to the legacy Date.toString format and then to now"() {
        given:
        writeArchive('old_a.zip', '{"jobName":"a","timestamp":"Thu Dec 10 12:30:00 UTC 2026"}')
        writeArchive('old_b.zip', '{"jobName":"b","timestamp":"not a date"}')
        def manager = new JobArchivalManager(Mock(Jenkins), archiveDir)

        when:
        Map<String, Date> byJob = manager.listArchives().collectEntries { [(it.jobName): it.timestamp] }

        then:
        byJob.a == Date.from(java.time.Instant.parse('2026-12-10T12:30:00Z'))
        byJob.b.time > System.currentTimeMillis() - 60_000L
    }

    def "findInactiveJobs compares last build dates against whole calendar days"() {
        given:
        Jenkins jenkins = Mock(Jenkins)
        Job stale = Mock(Job)
        Job fresh = Mock(Job)
        Job never = Mock(Job)
        stale.getFullName() >> 'stale'
        fresh.getFullName() >> 'fresh'
        never.getFullName() >> 'never'
        stale.getLastBuild() >> mockBuild(40)
        fresh.getLastBuild() >> mockBuild(5)
        never.getLastBuild() >> null
        jenkins.getAllItems(Job) >> [stale, fresh, never]
        def manager = new JobArchivalManager(jenkins, archiveDir)

        expect:
        manager.findInactiveJobs(30).keySet() == ['stale', 'never'] as Set
        manager.findInactiveJobs(50).keySet() == ['never'] as Set
    }

    private Run mockBuild(int daysAgo) {
        Run run = Mock(Run)
        run.getTime() >> new Date(System.currentTimeMillis() - daysAgo * 86_400_000L)
        return run
    }

    private static Map readMetadata(File archive) {
        ZipFile zip = new ZipFile(archive)
        try {
            return new JsonSlurperClassic().parse(zip.getInputStream(zip.getEntry('metadata.json')).newReader('UTF-8')) as Map
        } finally {
            zip.close()
        }
    }
}
