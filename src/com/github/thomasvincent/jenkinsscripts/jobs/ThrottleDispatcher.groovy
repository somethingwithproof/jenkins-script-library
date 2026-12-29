// SPDX-FileCopyrightText: 2026 Thomas Vincent
// SPDX-License-Identifier: MIT
package com.github.thomasvincent.jenkinsscripts.jobs

import com.cloudbees.groovy.cps.NonCPS
import groovy.transform.CompileStatic
import hudson.ExtensionList
import hudson.model.Computer
import hudson.model.Executor
import hudson.model.Job
import hudson.model.Label
import hudson.model.Node
import hudson.model.Queue
import hudson.model.Run
import hudson.model.queue.CauseOfBlockage
import hudson.model.queue.QueueTaskDispatcher
import hudson.model.queue.WorkUnit
import jenkins.model.Jenkins
import org.codehaus.groovy.runtime.InvokerHelper
import org.jenkinsci.plugins.workflow.flow.FlowExecution
import org.jenkinsci.plugins.workflow.flow.FlowExecutionList

import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.ConcurrentMap
import java.util.logging.Level
import java.util.logging.Logger

/**
 * Holds builds in the queue while a throttle is used up. {@link JobThrottles} registers it.
 *
 * Jenkins asks while it holds the queue lock, so the counts cannot change between the answer and
 * the start of the build. Jenkins also blocks a build when this code throws, and that would hold
 * up the whole controller, so an error here is logged and the build may start.
 *
 * After a restart, a Pipeline build goes on before it has an executor again. A dispatcher that is
 * registered before Jenkins has loaded those builds therefore holds throttled builds until then,
 * and counts the loaded ones.
 */
@CompileStatic
final class ThrottleDispatcher extends QueueTaskDispatcher {
    private static final Logger LOGGER = Logger.getLogger(ThrottleDispatcher.name)
    private static final long LONGEST_RESUMPTION = 5 * 60 * 1000L

    /** The limits, as described in {@link JobThrottles}. */
    final ConcurrentMap<String, Map<String, Object>> limits

    /** When the wait for resumed builds started. */
    final long created
    /** Resumed Pipeline builds that have not been seen on an executor yet. */
    final Set<Run> resumed
    volatile boolean resuming

    /** Goes on where the previous dispatcher stopped, if there is one. */
    ThrottleDispatcher(ConcurrentMap<String, Map<String, Object>> limits, QueueTaskDispatcher previous) {
        this.limits = limits
        this.created = previous == null ? System.currentTimeMillis() : (long) InvokerHelper.getProperty(previous, 'created')
        this.resumed = previous == null ? ConcurrentHashMap.<Run>newKeySet() :
            (Set<Run>) InvokerHelper.getProperty(previous, 'resumed')
        this.resuming = previous != null && (boolean) InvokerHelper.getProperty(previous, 'resuming')
        // Empty without the Pipeline plugins.
        for (FlowExecutionList executions : ExtensionList.lookup(FlowExecutionList)) {
            this.resuming |= !executions.resumptionComplete
        }
    }

    @NonCPS
    @Override
    CauseOfBlockage canRun(Queue.Item item) {
        try {
            if (item.task instanceof Job) {
                String name = ((Job) item.task).fullName
                CauseOfBlockage cause = check(JobThrottles.JOB, name)
                if (cause != null) {
                    return cause
                }
            }
            // Blocked here, a build does not make a cloud start another agent. canTake covers the rest.
            Label label = item.assignedLabel
            return label == null || !takesNewExecutor(item.task) ? null : check(JobThrottles.LABEL, label.name)
        } catch (Exception | LinkageError e) {
            LOGGER.log(Level.WARNING, 'Throttles are not applied because of an error', e)
            return null
        }
    }

    @NonCPS
    @Override
    CauseOfBlockage canTake(Node node, Queue.BuildableItem item) {
        try {
            if (!takesNewExecutor(item.task)) {
                return null
            }
            for (Label label : node.assignedLabels) {
                CauseOfBlockage cause = check(JobThrottles.LABEL, label.name)
                if (cause != null) {
                    return cause
                }
            }
        } catch (Exception | LinkageError e) {
            LOGGER.log(Level.WARNING, 'Throttles are not applied because of an error', e)
        }
        return null
    }

    /**
     * Pipeline builds as such take no executor of an agent. A node block that ran before a restart
     * had one, and its build fails if it does not get it back in time.
     */
    @NonCPS
    static boolean takesNewExecutor(Queue.Task task) {
        if (task instanceof Queue.FlyweightTask) {
            return false
        }
        for (Class<?> type : task.class.interfaces) {
            // By name, because the durable-task plugin may be missing.
            if (type.name == 'org.jenkinsci.plugins.durabletask.executors.ContinuedTask') {
                return !InvokerHelper.getProperty(task, 'continued')
            }
        }
        return true
    }

    /** Tells whether Jenkins still loads the Pipeline builds that ran before a restart. */
    @NonCPS
    private boolean stillResuming() {
        // Only the registered instance looks: a build can create one of its own.
        if (resuming && QueueTaskDispatcher.all().contains(this)) {
            for (FlowExecutionList executions : ExtensionList.lookup(FlowExecutionList)) {
                if (!executions.resumptionComplete) {
                    // Listing them now could deadlock, so give up on them after a while.
                    resuming = System.currentTimeMillis() < created + LONGEST_RESUMPTION
                    return resuming
                }
                // First, so that an error below cannot repeat on every check.
                resuming = false
                for (FlowExecution execution : executions) {
                    Queue.Executable executable = execution.owner.executable
                    if (executable instanceof Run) {
                        resumed.add((Run) executable)
                    }
                }
            }
        }
        return false
    }

    @NonCPS
    private CauseOfBlockage check(String kind, String name) {
        Map<String, Object> limit = limits.get(JobThrottles.key(kind, name))
        if (limit == null) {
            return null
        }
        if (stillResuming()) {
            return new ThrottleCause('Throttled until Jenkins has resumed the Pipeline builds')
        }
        ThrottleConfig config = new ThrottleConfig((int) limit.get('max'), (int) limit.get('period'))
        int running = 0
        int assigned = 0
        for (Computer computer : Jenkins.get().computers) {
            boolean labelled = kind == JobThrottles.LABEL && hasLabel(computer.node, name)
            // Pipeline builds run on one-off executors. Those take no executor of the agent, so labels ignore them.
            for (Executor executor : kind == JobThrottles.JOB ? computer.allExecutors : computer.executors) {
                WorkUnit unit = executor.currentWorkUnit
                Queue.Executable executable = executor.currentExecutable
                if (executable != null) {
                    resumed.remove(executable)
                }
                if (kind == JobThrottles.JOB ? isBuildOf(name, unit, executable) : labelled && executor.busy) {
                    running++
                    if (executable == null) {
                        assigned++
                    }
                }
            }
        }
        if (kind == JobThrottles.JOB) {
            for (Run run : resumed) {
                if (!run.building) {
                    resumed.remove(run)
                } else if (run.parent.fullName == name) {
                    running++
                }
            }
        }
        if (config.allows(running, assigned, (Collection<Long>) limit.get('starts'), System.currentTimeMillis())) {
            return null
        }
        String target = kind == JobThrottles.JOB ? 'this job' : "agents with the label ${name}"
        return new ThrottleCause("Throttled for ${target}: ${config}")
    }

    @NonCPS
    private static boolean isBuildOf(String name, WorkUnit unit, Queue.Executable executable) {
        if (executable != null) {
            return executable instanceof Run && ((Run) executable).parent.fullName == name
        }
        return unit != null && unit.context.task instanceof Job && ((Job) unit.context.task).fullName == name
    }

    @NonCPS
    static boolean hasLabel(Node node, String name) {
        if (node != null) {
            for (Label label : node.assignedLabels) {
                if (label.name == name) {
                    return true
                }
            }
        }
        return false
    }
}
