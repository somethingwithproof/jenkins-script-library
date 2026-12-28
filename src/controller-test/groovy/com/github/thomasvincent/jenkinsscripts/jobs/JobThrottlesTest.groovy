// SPDX-FileCopyrightText: 2026 Thomas Vincent
// SPDX-License-Identifier: MIT
package com.github.thomasvincent.jenkinsscripts.jobs

import hudson.init.InitMilestone
import hudson.model.Action
import hudson.model.FreeStyleBuild
import hudson.model.FreeStyleProject
import hudson.model.InvisibleAction
import hudson.model.Label
import hudson.model.Queue
import hudson.model.User
import hudson.model.queue.QueueListener
import hudson.model.queue.QueueTaskDispatcher
import hudson.security.ACL
import hudson.security.AccessDeniedException3
import hudson.slaves.DumbSlave
import jenkins.model.Jenkins
import org.jenkinsci.plugins.workflow.flow.FlowExecutionList
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.jvnet.hudson.test.JenkinsRule
import org.jvnet.hudson.test.MockAuthorizationStrategy
import org.jvnet.hudson.test.SleepBuilder

import java.util.concurrent.ConcurrentHashMap

import static org.junit.Assert.*

/** Throttles against a real queue, real executors, real permissions and the real system user. */
class JobThrottlesTest {
    @Rule public JenkinsRule controller = new JenkinsRule()
    @Rule public TemporaryFolder files = new TemporaryFolder()

    private JobScheduler scheduler
    private FreeStyleProject job

    /** Keeps the queue from merging builds of the same job. */
    static class Separate extends InvisibleAction implements Queue.QueueAction {
        @Override
        boolean shouldSchedule(List<Action> actions) {
            return true
        }
    }

    @Before void createJob() {
        controller.jenkins.securityRealm = controller.createDummySecurityRealm()
        controller.jenkins.authorizationStrategy = new MockAuthorizationStrategy()
            .grant(Jenkins.ADMINISTER).everywhere().to('admin')
            .grant(Jenkins.READ).everywhere().to('reader')
        controller.jenkins.numExecutors = 8
        scheduler = new JobScheduler(controller.jenkins)
        job = project('long', 600_000)
    }

    @After void stopBuilds() {
        controller.jenkins.queue.clear()
        controller.jenkins.computers*.executors.flatten().findAll { it.busy }*.interrupt()
        controller.waitUntilNoActivity()
    }

    private FreeStyleProject project(String name, long millis) {
        FreeStyleProject created = controller.createFreeStyleProject(name)
        created.concurrentBuild = true
        created.buildersList.add(new SleepBuilder(millis))
        return created
    }

    private static void schedule(FreeStyleProject project, int count) {
        count.times { assertNotNull(project.scheduleBuild2(0, new Separate())) }
    }

    private static <T> T as(String user, Closure<T> work) {
        def ctx = user == 'SYSTEM' ? ACL.as2(ACL.SYSTEM2) : ACL.as(User.getById(user, true))
        try {
            return work.call()
        } finally {
            ctx.close()
        }
    }

    private void await(String what, Closure<Boolean> condition) {
        long deadline = System.currentTimeMillis() + 30_000
        while (!condition.call()) {
            assertTrue("Timed out: ${what}. Waiting: ${controller.jenkins.queue.items*.why}, running: " +
                "${controller.jenkins.computers.collectEntries { [it.name, it.executors*.currentExecutable] }}",
                System.currentTimeMillis() < deadline)
            Thread.sleep(50)
        }
    }

    /** Waits for the counts, then runs the queue again to see that they stay. */
    private void settles(FreeStyleProject project, int running, int queued) {
        def reached = { project.builds.count { it.building } == running && controller.jenkins.queue.getItems(project).size() == queued }
        await("${project.name} with ${running} running and ${queued} queued", reached)
        controller.jenkins.queue.maintain()
        Thread.sleep(300)
        assertTrue(reached.call())
    }

    private String reason(FreeStyleProject project) {
        return controller.jenkins.queue.getItems(project)[0].why
    }

    private static List registered() {
        return (QueueTaskDispatcher.all() + QueueListener.all()).findAll { it.class.name.startsWith(JobThrottles.package.name) }
    }

    @Test void jobLimitHoldsBuildsUntilItChanges() {
        as('admin') { assertTrue(scheduler.setJobThrottle('long', 2)) }
        schedule(job, 5)
        settles(job, 2, 3)
        assertEquals('Throttled for this job: max 2 concurrent', reason(job))
        as('admin') { scheduler.setJobThrottle('long', 3) }
        settles(job, 3, 2)
        job.builds.first().executor.interrupt()
        settles(job, 3, 1)
        as('admin') {
            assertTrue(scheduler.removeJobThrottle('long'))
            assertFalse(scheduler.removeJobThrottle('long'))
        }
        settles(job, 4, 0)
        assertEquals([], registered())
    }

    @Test void otherJobsAreNotHeld() {
        as('admin') { scheduler.setJobThrottle('long', 1) }
        FreeStyleProject other = project('other', 600_000)
        schedule(job, 2)
        schedule(other, 2)
        settles(job, 1, 1)
        settles(other, 2, 0)
    }

    @Test void periodCountsStartsAndSurvivesANewLimit() {
        FreeStyleProject quick = project('quick', 0)
        as('admin') { scheduler.setJobThrottle('quick', 2, 3600) }
        schedule(quick, 4)
        settles(quick, 0, 2)
        assertEquals(2, quick.builds.size())
        assertEquals('Throttled for this job: max 2 concurrent, max 2 per 3600s', reason(quick))
        as('admin') { scheduler.setJobThrottle('quick', 3, 3600) }
        settles(quick, 0, 1)
        // The next start is due when the earlier ones leave the period.
        as('admin') { scheduler.setJobThrottle('quick', 1, 1) }
        await('the period to end') { quick.builds.size() == 4 }
    }

    @Test void labelLimitCountsEverythingOnThoseAgents() {
        DumbSlave agent = new DumbSlave('db', files.root.path, controller.createComputerLauncher(null))
        agent.labelString = 'database'
        agent.numExecutors = 4
        controller.jenkins.addNode(agent)
        controller.waitOnline(agent)
        FreeStyleProject expression = project('expression', 600_000)
        job.assignedLabel = Label.get('database')
        expression.assignedLabel = Label.parseExpression('database && !other')
        as('admin') { assertTrue(scheduler.setLabelThrottle('database', 2)) }
        schedule(job, 1)
        settles(job, 1, 0)
        schedule(expression, 2)
        settles(expression, 1, 1)
        schedule(job, 1)
        settles(job, 1, 1)
        // Blocked rather than waiting for an agent, so that no cloud starts one.
        assertTrue(controller.jenkins.queue.getItems(job)[0].blocked)
        assertEquals('Throttled for agents with the label database: max 2 concurrent', reason(job))
        as('admin') { assertTrue(scheduler.removeLabelThrottle('database')) }
        settles(job, 2, 0)
        settles(expression, 2, 0)
    }

    @Test void onlyAdministratorsChangeLimitsAndTheSystemUserIsRefused() {
        def limits = new ConcurrentHashMap<String, Map<String, Object>>()
        Map<String, Closure> guarded = [
            job: { scheduler.setJobThrottle('long', 1) },
            missing: { scheduler.setJobThrottle('no-such-job', 1) },
            label: { scheduler.setLabelThrottle('x', 1) },
            removeJob: { scheduler.removeJobThrottle('long') },
            removeLabel: { scheduler.removeLabelThrottle('x') },
            removeAll: { scheduler.removeAllThrottles() },
            auto: { scheduler.autoOptimizeThrottling() },
            set: { JobThrottles.set(JobThrottles.JOB, 'long', new ThrottleConfig(1, 0)) },
            dispatcher: { JobThrottles.dispatcher() },
            registered: { JobThrottles.registered() },
            register: { JobThrottles.register(limits) },
            replace: { JobThrottles.replace(QueueTaskDispatcher.all(), 'x', null) }
        ]
        as('admin') { scheduler.setJobThrottle('long', 7) }
        guarded.each { name, call ->
            assertThrows(name, AccessDeniedException3) { as('reader', call) }
            def refused = assertThrows(name, SecurityException) { as('SYSTEM', call) }
            assertTrue(name, refused.message.contains('Builds cannot change throttles'))
        }
        assertThrows(AccessDeniedException3) { as('reader') { scheduler.jobThrottles } }
        assertEquals(['long'], as('SYSTEM') { scheduler.jobThrottles.keySet() as List })
        as('reader') { scheduler.generateRecommendations() }
        assertFalse(as('admin') { scheduler.setJobThrottle('no-such-job', 1) })
        assertThrows(IllegalArgumentException) { as('admin') { scheduler.setJobThrottle('long', 0) } }
        assertEquals(7, as('admin') { scheduler.jobThrottles.long.maxConcurrent })
    }

    /** Runs the work as if Jenkins loaded its configuration, with or without Pipelines still to resume. */
    private <T> T whileLoading(boolean resumed, Closure<T> work) {
        def level = Jenkins.getDeclaredField('initLevel')
        def complete = FlowExecutionList.getDeclaredField('resumptionComplete')
        [level, complete]*.accessible = true
        level.set(controller.jenkins, InitMilestone.JOB_CONFIG_ADAPTED)
        complete.set(FlowExecutionList.get(), resumed)
        try {
            return work.call()
        } finally {
            complete.set(FlowExecutionList.get(), true)
            level.set(controller.jenkins, InitMilestone.COMPLETED)
        }
    }

    @Test void systemUserMaySetLimitsOnlyInTheFirstStartup() {
        assertThrows(SecurityException) {
            whileLoading(true) { as('SYSTEM') { scheduler.setJobThrottle('long', 1) } }
        }
        assertTrue(whileLoading(false) { as('SYSTEM') { scheduler.setJobThrottle('long', 1) } })
        schedule(job, 2)
        settles(job, 1, 1)
    }

    @Test void aNewLimitStillCountsResumedBuildsWithoutAnExecutor() {
        as('admin') {
            scheduler.setJobThrottle('long', 1)
            // Stands for a Pipeline build that Jenkins has loaded and not given an executor yet.
            FreeStyleBuild loaded = new FreeStyleBuild(job)
            JobThrottles.dispatcher().resumed.add(loaded)
            assertTrue(loaded.building)
            scheduler.setLabelThrottle('x', 1)
        }
        schedule(job, 1)
        settles(job, 0, 1)
    }

    @Test void listedLimitsAreCopies() {
        as('admin') {
            scheduler.setJobThrottle('long', 1)
            scheduler.jobThrottles.clear()
            assertEquals(1, scheduler.jobThrottles.long.maxConcurrent)
        }
    }

    @Test void anotherCopyOfTheLibraryTakesOverTheSameLimits() {
        def loader = new GroovyClassLoader(new ClassLoader(getClass().classLoader) {
            @Override
            protected Class<?> loadClass(String name, boolean resolve) {
                if (name.startsWith('com.github.thomasvincent.')) {
                    throw new ClassNotFoundException(name)
                }
                return super.loadClass(name, resolve)
            }
        })
        loader.addClasspath(new File('src').absolutePath)
        def copy = loader.loadClass(JobScheduler.name).getConstructor(Jenkins).newInstance(controller.jenkins)
        as('admin') {
            scheduler.setJobThrottle('long', 2)
            copy.setLabelThrottle('x', 5)
            assertEquals(2, registered().size())
            assertTrue(registered().every { it.class.classLoader != JobThrottles.classLoader })
            assertEquals(2, copy.jobThrottles.long.maxConcurrent)
            assertEquals(5, scheduler.labelThrottles.x.maxConcurrent)
        }
        schedule(job, 3)
        settles(job, 2, 1)
        as('admin') { scheduler.removeAllThrottles() }
        settles(job, 3, 0)
        assertEquals([], registered())
    }

    @Test void anErrorInTheCheckLetsBuildsRun() {
        def broken = new ConcurrentHashMap<String, Map<String, Object>>()
        broken.put(JobThrottles.key(JobThrottles.JOB, 'long'), [:])
        as('admin') { JobThrottles.register(broken) }
        schedule(job, 2)
        settles(job, 2, 0)
    }

    @Test void automaticLimitsLeaveExistingOnesAlone() {
        FreeStyleProject limited = project('limited', 600_000)
        schedule(job, 4)
        schedule(limited, 4)
        settles(job, 4, 0)
        settles(limited, 4, 0)
        as('admin') {
            scheduler.setJobThrottle('limited', 6)
            assertEquals(['Set throttle for long: max 3 concurrent builds'], scheduler.autoOptimizeThrottling()*.toString())
            assertEquals([limited: 6, long: 3], scheduler.jobThrottles.collectEntries { [it.key, it.value.maxConcurrent] })
        }
        schedule(job, 1)
        settles(job, 4, 1)
    }
}
