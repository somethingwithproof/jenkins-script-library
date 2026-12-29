# Job throttles

A throttle limits how many builds run at once, for one job or for all agents with a label. Builds over the limit wait in the queue, and Jenkins shows the reason there.

## Set a limit

Run these examples in the Script Console as an administrator, from a copy of this repository on the controller. Put these lines before each one:

```groovy
def loader = new GroovyClassLoader(getClass().classLoader)
loader.addClasspath('/path/on/controller/jenkins-script-library/src')
def scheduler = loader.loadClass('com.github.thomasvincent.jenkinsscripts.jobs.JobScheduler').newInstance(jenkins.model.Jenkins.get())
```

| Goal | Example |
| --- | --- |
| Run at most 2 builds of a job at once | `scheduler.setJobThrottle('team/deploy', 2)` |
| Also start at most 2 of them in any 60 seconds | `scheduler.setJobThrottle('team/deploy', 2, 60)` |
| Use at most 3 executors on all agents with a label together | `scheduler.setLabelThrottle('database', 3)` |
| List the limits | `println scheduler.jobThrottles` and `println scheduler.labelThrottles` |
| Remove one limit | `scheduler.removeJobThrottle('team/deploy')` or `scheduler.removeLabelThrottle('database')` |
| Remove every limit | `scheduler.removeAllThrottles()` |

`OptimizeJobScheduling` does the same with [command-line options](../README.md#command-line-and-script-console-entry-points). Its `--auto-optimize` option limits each job that has more than 3 builds running and no limit yet.

## What counts

- **Jobs:** every running build of the job, Pipeline builds included. Use the full name with folders. Each branch of a multibranch project is a job of its own. A renamed or moved job loses its limit.
- **Labels:** everything that holds an executor on an agent with the label, whichever label it asked for. For a Pipeline, that is each `node` block. Give one label, not an expression. If a `node` block waits for a second one with the same label, a low limit can make it wait forever. For builds that ask for no label or for a label expression, a cloud may start an agent before the limit lets them run.
- **New limits:** builds that already run go on, and count.
- **Periods:** only starts since the limit was set count.

If the check itself fails, builds run without a limit and the Jenkins log has a warning.

## Keep a limit across restarts

A restart ends every limit. To set one at each start, save a script like this in `init.groovy.d` in the Jenkins home directory:

```groovy
// init.groovy.d/throttles.groovy
def controller = jenkins.model.Jenkins.get()
// Hold the queue while the library loads, unless something else already does.
def hold = !controller.quietingDown
if (hold) {
    controller.doQuietDown()
}
try {
    def loader = new GroovyClassLoader(getClass().classLoader)
    loader.addClasspath('/path/on/controller/jenkins-script-library/src')
    def scheduler = loader.loadClass('com.github.thomasvincent.jenkinsscripts.jobs.JobScheduler').newInstance(controller)
    scheduler.setJobThrottle('team/deploy', 2)
} finally {
    if (hold) {
        controller.doCancelQuietDown()
    }
}
```

- A build that was in the queue before the restart can still start in the short moment before Jenkins runs this script.
- After that, new throttled builds wait until Jenkins has loaded the Pipeline builds that it resumes, for 5 minutes at most. The resumed builds count.
- A `node` block that ran before the restart always goes on, so a label can be over its limit for a while.

## Use in pipelines

Builds that run as SYSTEM, which is the default, cannot change limits. To limit a Pipeline from its own Jenkinsfile, use Jenkins' `disableConcurrentBuilds()` option.
