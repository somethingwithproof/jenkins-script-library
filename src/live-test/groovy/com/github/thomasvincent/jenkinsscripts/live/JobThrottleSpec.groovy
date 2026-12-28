// SPDX-FileCopyrightText: 2026 Thomas Vincent
// SPDX-License-Identifier: MIT
package com.github.thomasvincent.jenkinsscripts.live

import java.time.Duration
import spock.lang.Specification
import spock.lang.Stepwise

/**
 * Throttles on a controller that loads the library from source. Pipeline builds run outside the
 * numbered executors, and a restart ends every throttle that no startup script sets again.
 */
@Stepwise
class JobThrottleSpec extends Specification {

    private static final Duration LIMIT = Duration.ofMinutes(2)
    private static final String STARTUP = '/var/jenkins_home/init.groovy.d/throttles.groovy'

    def setupSpec() {
        LiveJenkins.run('''
            import jenkins.model.Jenkins
            import org.jenkinsci.plugins.workflow.cps.CpsFlowDefinition
            import org.jenkinsci.plugins.workflow.job.WorkflowJob
            ['throttled', 'on-label'].each { name ->
                def job = Jenkins.get().createProject(WorkflowJob, name)
                job.definition = new CpsFlowDefinition("node { echo 'HAS NODE'; sleep 900 }", true)
                job.save()
            }
        ''')
    }

    def cleanupSpec() {
        LiveJenkins.exec('rm', '-f', STARTUP)
        script('--remove-all-throttles')
        LiveJenkins.run('''
            def j = jenkins.model.Jenkins.get()
            ['throttled', 'on-label', 'sets-limit'].each { name ->
                def job = j.getItem(name)
                if (job != null) {
                    j.queue.getItems(job).each { j.queue.cancel(it) }
                    job.builds.findAll { it.building }.each { it.doKill() }
                    job.delete()
                }
            }
        ''')
    }

    /** Runs OptimizeJobScheduling in the script console, the way docs/throttles.md shows. */
    private static String script(String... options) {
        return LiveJenkins.run("""
            def library = '/tmp/lib/src'
            def loader = new GroovyClassLoader(getClass().classLoader)
            loader.addClasspath(library)
            new GroovyShell(loader, binding)
                .run(new File("\${library}/com/github/thomasvincent/jenkinsscripts/scripts/OptimizeJobScheduling.groovy"),
                    ${options.collect { "'${it}'" }})
        """)
    }

    private static void schedule(String job, int count) {
        // Different parameters keep the queue from merging the builds.
        LiveJenkins.run("""
            import hudson.model.*
            def job = jenkins.model.Jenkins.get().getItem('${job}')
            ${count}.times { n ->
                job.scheduleBuild2(0, new ParametersAction([new StringParameterValue('n', UUID.randomUUID().toString())], ['n']))
            }
        """)
    }

    /** Waits until so many builds run and wait, and sees that this stays so for a few queue runs. */
    private static void settles(String job, int running, int queued) {
        String reached = """
            def job = jenkins.model.Jenkins.get().getItem('${job}')
            def reached = { job.builds.count { it.building } == ${running} && Jenkins.get().queue.getItems(job).size() == ${queued} }
        """
        try {
            LiveJenkins.await(LIMIT, "${job}: ${running} running, ${queued} queued", reached + 'reached()')
        } catch (IllegalStateException e) {
            throw new IllegalStateException(e.message + '\n' + LiveJenkins.evaluate("""
                def job = jenkins.model.Jenkins.get().getItem('${job}')
                (job.builds.collect { "#\${it.number} building: \${it.building}, log: \${it.getLog(25).join(' | ')}" } +
                    Jenkins.get().queue.items.collect { "queued: \${it.task.name}: \${it.why}" }).join('\\n')
            """), e)
        }
        assert LiveJenkins.evaluate(reached + '(1..6).every { Jenkins.get().queue.maintain(); Thread.sleep(500); reached() }')
    }

    private static String reason(String job) {
        return LiveJenkins.evaluate("Jenkins.get().queue.getItems(Jenkins.get().getItem('${job}'))[0].why")
    }

    def "a limit from the console script holds Pipeline builds"() {
        when:
        String output = script('--throttle-job', 'throttled', '--max', '1')
        schedule('throttled', 3)

        then:
        output.contains('Successfully set throttle for job throttled')
        settles('throttled', 1, 2)
        reason('throttled') == 'Throttled for this job: max 1 concurrent'
        script('--list-throttles') =~ /- throttled\s*: max 1 concurrent/

        and: "the queue on the web page shows the reason"
        LiveJenkins.uri('/').toURL().text.contains('Throttled for this job')
    }

    def "a new limit replaces the old one"() {
        when:
        script('--throttle-job', 'throttled', '--max', '2')

        then:
        settles('throttled', 2, 1)
        script('--list-throttles') =~ /- throttled\s*: max 2 concurrent/
    }

    def "a label limit counts node blocks, not Pipeline builds"() {
        when: "the two running builds hold two of the four executors of the controller"
        script('--throttle-label', 'built-in', '--max', '3')
        schedule('on-label', 2)
        settles('on-label', 2, 0)

        then:
        String nodes = "Jenkins.get().getItem('on-label').builds.count { it.log.contains('HAS NODE') }"
        LiveJenkins.await(LIMIT, 'one build with a node', "${nodes} == 1")
        LiveJenkins.evaluate("(1..6).every { Jenkins.get().queue.maintain(); Thread.sleep(500); ${nodes} == 1 }")
        LiveJenkins.evaluate('Jenkins.get().queue.items*.why.join(" ")').contains('agents with the label built-in: max 3 concurrent')

        when:
        script('--remove-throttle-label', 'built-in')

        then:
        LiveJenkins.await(LIMIT, 'both builds with a node', "${nodes} == 2")
    }

    def "a limit outlives the build of an administrator that set it"() {
        when:
        LiveJenkins.run('''
            import org.jenkinsci.plugins.workflow.cps.CpsFlowDefinition
            import org.jenkinsci.plugins.workflow.job.WorkflowJob
            def job = jenkins.model.Jenkins.get().createProject(WorkflowJob, 'sets-limit')
            // Stands for a build that Jenkins is configured to run as an administrator.
            job.definition = new CpsFlowDefinition("""
                @Library('jenkins-script-library') _
                import com.github.thomasvincent.jenkinsscripts.jobs.JobScheduler
                import com.cloudbees.groovy.cps.NonCPS
                import jenkins.model.Jenkins
                @NonCPS
                void limit() {
                    def context = hudson.security.ACL.as2(Jenkins.ANONYMOUS2)
                    try {
                        assert new JobScheduler(Jenkins.get()).setJobThrottle('throttled', 2, 0)
                    } finally {
                        context.close()
                    }
                }
                limit()
            """, false)
            job.save()
            job.scheduleBuild2(0)
        ''')
        Map<String, Object> build = LiveJenkins.awaitResult('sets-limit', LIMIT)
        LiveJenkins.run('3.times { System.gc(); Thread.sleep(300) }')

        then:
        assert build.result == 'SUCCESS', build.log
        settles('throttled', 2, 1)
        script('--list-throttles') =~ /- throttled\s*: max 2 concurrent/
    }

    def "a startup script sets the limit again after a restart"() {
        given: "the script from docs/throttles.md"
        String example = (new File(LiveJenkins.REPO, 'docs/throttles.md').text =~ /(?s)```groovy\n(\/\/ init\.groovy\.d.*?)```/)[0][1]
        LiveJenkins.exec('mkdir', '-p', '/var/jenkins_home/init.groovy.d')
        LiveJenkins.writeFile(STARTUP, example
            .replace('/path/on/controller/jenkins-script-library/src', '/tmp/lib/src')
            .replace("scheduler.setJobThrottle('team/deploy', 2)",
                "scheduler.setJobThrottle('throttled', 2); scheduler.setLabelThrottle('built-in', 1)") + '''
            // One more build as soon as Jenkins is up, when the running builds may not be back yet.
            Thread.start {
                while (controller.initLevel != hudson.init.InitMilestone.COMPLETED) { Thread.sleep(10) }
                controller.getItem('throttled').scheduleBuild2(0)
            }
        ''')
        and: "no build in the queue, because one could start before the script runs"
        LiveJenkins.run("""
            def queue = jenkins.model.Jenkins.get().queue
            queue.getItems(jenkins.model.Jenkins.get().getItem('throttled')).each { queue.cancel(it) }
        """)

        when:
        LiveJenkins.restart()

        then: "the resumed builds count, and the queue still holds the third"
        settles('throttled', 2, 1)
        reason('throttled') == 'Throttled for this job: max 2 concurrent'
        LiveJenkins.evaluate("Jenkins.get().getItem('throttled').builds.findAll { it.building }*.number.sort()") == [1, 2]

        and: "every node block goes on, although the label limit is lower"
        LiveJenkins.await(LIMIT, 'four busy executors', 'Jenkins.get().toComputer().countBusy() == 4')

        when:
        script('--remove-all-throttles')

        then:
        settles('throttled', 3, 0)
        script('--list-throttles').contains('No throttle settings configured')
    }
}
