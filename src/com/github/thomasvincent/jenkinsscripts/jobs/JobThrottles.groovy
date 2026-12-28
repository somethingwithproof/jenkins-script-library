// SPDX-FileCopyrightText: 2026 Thomas Vincent
// SPDX-License-Identifier: MIT
package com.github.thomasvincent.jenkinsscripts.jobs

import com.cloudbees.groovy.cps.NonCPS
import groovy.transform.CompileStatic
import hudson.ExtensionList
import hudson.init.InitMilestone
import hudson.model.Queue
import hudson.model.queue.QueueListener
import hudson.model.queue.QueueTaskDispatcher
import hudson.security.ACL
import jenkins.model.Jenkins
import org.codehaus.groovy.runtime.InvokerHelper
import org.jenkinsci.plugins.workflow.cps.CpsThread
import org.jenkinsci.plugins.workflow.flow.FlowExecutionList

import java.util.concurrent.Callable
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.ConcurrentLinkedDeque
import java.util.concurrent.ConcurrentMap

/**
 * The throttles in force on this controller. They last until they are removed or Jenkins restarts.
 * Jenkins goes through its queue every few seconds, and applies a change then at the latest.
 *
 * Every console run and every build loads its own copy of these classes. The limits therefore hold
 * JDK types only, and each change registers the current copy in place of the last one, found by its
 * class name. A limit is a map with kind, name, max, period and starts (start times in milliseconds).
 *
 * A sandboxed Pipeline can call any method here, private ones included, so each one that reaches the
 * registered limits checks the caller itself.
 */
@CompileStatic
final class JobThrottles {

    static final String JOB = 'job'
    static final String LABEL = 'label'

    private JobThrottles() {
    }

    /** Sets or replaces a limit. Builds that already run are not stopped, but they count. */
    @NonCPS
    static void set(String kind, String name, ThrottleConfig config) {
        requireAdministrator()
        Queue.withLock({
            ConcurrentMap<String, Map<String, Object>> limits = registered() ?: new ConcurrentHashMap<String, Map<String, Object>>()
            Map<String, Object> previous = limits.get(key(kind, name))
            Map<String, Object> limit = new HashMap<String, Object>()
            limit.put('kind', kind)
            limit.put('name', name)
            limit.put('max', config.maxConcurrent)
            limit.put('period', config.periodSeconds)
            limit.put('starts', previous == null ? new ConcurrentLinkedDeque<Long>() : previous.get('starts'))
            limits.put(key(kind, name), limit)
            register(limits)
        } as Callable<Void>)
    }

    /** Removes a limit, and tells whether there was one. */
    @NonCPS
    static boolean remove(String kind, String name) {
        requireAdministrator()
        return Queue.withLock({
            ConcurrentMap<String, Map<String, Object>> limits = registered()
            if (limits == null || limits.remove(key(kind, name)) == null) {
                return false
            }
            register(limits)
            return true
        } as Callable<Boolean>)
    }

    /** Removes every limit and takes the check out of the queue. */
    @NonCPS
    static void removeAll() {
        requireAdministrator()
        Queue.withLock({
            register(new ConcurrentHashMap<String, Map<String, Object>>())
        } as Callable<Void>)
    }

    /** Copies of the limits of one kind, by name. */
    @NonCPS
    static Map<String, ThrottleConfig> list(String kind) {
        Jenkins.get().checkPermission(Jenkins.ADMINISTER)
        Map<String, ThrottleConfig> result = new TreeMap<String, ThrottleConfig>()
        for (QueueTaskDispatcher dispatcher : QueueTaskDispatcher.all()) {
            if (dispatcher.class.name == ThrottleDispatcher.name) {
                Map<String, Map<String, Object>> limits = (Map) InvokerHelper.getProperty(dispatcher, 'limits')
                for (Map<String, Object> limit : limits.values()) {
                    if (limit.get('kind') == kind) {
                        result.put((String) limit.get('name'),
                            new ThrottleConfig((int) limit.get('max'), (int) limit.get('period')))
                    }
                }
            }
        }
        return result
    }

    @NonCPS
    static String key(String kind, String name) {
        return kind + ' ' + name
    }

    /**
     * Builds normally run as the system user, who passes every permission check whoever wrote the
     * job. That user is refused, except the first time that Jenkins starts up: startup scripts run
     * as the system user too, and they are the way to keep a limit across restarts.
     */
    @NonCPS
    static void requireAdministrator() {
        Jenkins.get().checkPermission(Jenkins.ADMINISTER)
        if (ACL.SYSTEM2 == Jenkins.authentication2 && !firstStartup()) {
            throw new SecurityException('Builds cannot change throttles. Use the script console or a startup script')
        }
    }

    /**
     * The startup level alone does not tell, because it drops again while Jenkins reloads its
     * configuration from disk and builds go on. Pipelines are resumed only once in a Jenkins process.
     */
    @NonCPS
    static boolean firstStartup() {
        if (Jenkins.get().initLevel == InitMilestone.COMPLETED || CpsThread.current() != null) {
            return false
        }
        // Empty without the Pipeline plugins.
        for (FlowExecutionList executions : ExtensionList.lookup(FlowExecutionList)) {
            if (executions.resumptionComplete) {
                return false
            }
        }
        return true
    }

    /** The registered dispatcher, whichever copy of the library it came from. */
    @NonCPS
    static QueueTaskDispatcher dispatcher() {
        requireAdministrator()
        for (QueueTaskDispatcher dispatcher : QueueTaskDispatcher.all()) {
            if (dispatcher.class.name == ThrottleDispatcher.name) {
                return dispatcher
            }
        }
        return null
    }

    @NonCPS
    static ConcurrentMap<String, Map<String, Object>> registered() {
        QueueTaskDispatcher current = dispatcher()
        return current == null ? null :
            (ConcurrentMap<String, Map<String, Object>>) InvokerHelper.getProperty(current, 'limits')
    }

    /** Puts this copy of the library in charge of the limits, or none when there are no limits. */
    @NonCPS
    static void register(ConcurrentMap<String, Map<String, Object>> limits) {
        requireAdministrator()
        replace(ExtensionList.lookup(QueueTaskDispatcher), ThrottleDispatcher.name,
            limits.isEmpty() ? null : new ThrottleDispatcher(limits, dispatcher()))
        replace(ExtensionList.lookup(QueueListener), ThrottleListener.name,
            limits.isEmpty() ? null : new ThrottleListener(limits))
    }

    @NonCPS
    static <T> void replace(ExtensionList<T> extensions, String className, T replacement) {
        requireAdministrator()
        List<T> old = new ArrayList<T>()
        for (T extension : extensions) {
            if (extension.class.name == className) {
                old.add(extension)
            }
        }
        if (replacement != null) {
            extensions.add(0, replacement)
        }
        extensions.removeAll(old)
    }
}
