// SPDX-FileCopyrightText: 2026 Thomas Vincent
// SPDX-License-Identifier: MIT
package com.github.thomasvincent.jenkinsscripts.live

import com.github.dockerjava.api.model.ExposedPort
import com.github.dockerjava.api.model.PortBinding
import com.github.dockerjava.api.model.Ports
import groovy.json.JsonSlurper
import java.net.http.HttpClient
import java.net.http.HttpRequest
import java.net.http.HttpResponse
import java.nio.charset.StandardCharsets
import java.time.Duration
import org.testcontainers.containers.GenericContainer
import org.testcontainers.containers.Network
import org.testcontainers.containers.wait.strategy.Wait
import org.testcontainers.images.builder.ImageFromDockerfile
import org.testcontainers.images.builder.Transferable
import org.testcontainers.utility.MountableFile

/**
 * The Jenkins controller every live spec shares: an LTS image with the plugins the library
 * uses, the working tree registered as a global shared library, and a few jobs with history.
 *
 * Gradle compiles the sources with Groovy 3, but Jenkins loads them as source with the Groovy
 * it bundles (2.4), and Pipeline rewrites library code before running it. Neither shows up in
 * a Gradle build, so the live specs run everything on this controller instead.
 */
final class LiveJenkins {

    static final Network NETWORK = Network.newNetwork()
    /** Name other containers on NETWORK reach the controller by. */
    static final String ALIAS = 'jenkins'
    static final File REPO = new File(System.getProperty('jsl.repo', '.')).absoluteFile

    private static final int HTTP_PORT = 8080
    private static GenericContainer controller
    private static Integer httpPort

    private LiveJenkins() {
    }

    static synchronized GenericContainer container() {
        if (controller == null) {
            controller = start()
        }
        return controller
    }

    /**
     * Runs a Groovy script on the controller's script console and returns what it printed. The
     * console answers 200 with a stack trace when the script throws, so callers that need the
     * script to have finished use run, check or evaluate.
     */
    static String script(String groovy, Duration timeout = Duration.ofMinutes(20)) {
        // A new client each time: the session does not survive a controller restart.
        HttpClient client = HttpClient.newBuilder()
            .cookieHandler(new CookieManager())
            .connectTimeout(Duration.ofSeconds(10))
            .build()
        def crumb = new JsonSlurper().parseText(
            send(client, HttpRequest.newBuilder(uri('/crumbIssuer/api/json')).GET(), timeout))
        String form = 'script=' + URLEncoder.encode(groovy, StandardCharsets.UTF_8)
        return send(client, HttpRequest.newBuilder(uri('/scriptText'))
            .header(crumb.crumbRequestField as String, crumb.crumb as String)
            .header('Content-Type', 'application/x-www-form-urlencoded')
            .POST(HttpRequest.BodyPublishers.ofString(form)), timeout)
    }

    /** Runs a script that has to finish, and fails with what it printed if it threw. */
    static String run(String groovy) {
        String output = script(groovy + "\nprintln 'FINISHED'\n")
        if (!output.readLines().contains('FINISHED')) {
            throw new IllegalStateException("The script did not finish:\n${output}")
        }
        return output
    }

    /**
     * Puts a file on the controller. Secrets go this way and are read by the script, because
     * script text is echoed in error output and would end up in the test report.
     */
    static void writeFile(String path, String content) {
        container().copyFileToContainer(Transferable.of(content), path)
    }

    /**
     * Runs src/live-test/console/<name>.groovy and returns one entry per PASS or FAIL line it
     * printed. A script that threw or stopped early adds a failed entry of its own: each one
     * prints DONE as its last statement.
     */
    static List<Map<String, Object>> check(String name) {
        List<Map<String, Object>> results = []
        String output
        try {
            output = script(new File(REPO, "src/live-test/console/${name}.groovy").text)
        } catch (IOException e) {
            return [[check: name, title: "${name} could not be run", passed: false, detail: e.toString()]]
        }
        output.readLines().each { line ->
            if (line.startsWith('PASS ') || line.startsWith('FAIL ') || line.startsWith('ERROR ')) {
                results << [check: name, title: line.substring(line.indexOf(' ') + 1), passed: line.startsWith('PASS '), detail: line]
            } else if (results && !results.last().passed && !line.startsWith('DONE ') && !line.startsWith('Result: ')) {
                results.last().detail += '\n' + line
            }
        }
        if (!output.readLines().contains("DONE ${name}".toString())) {
            results << [check: name, title: "${name} did not run to the end", passed: false, detail: output.readLines().takeRight(20).join('\n')]
        }
        return results
    }

    /**
     * Runs Groovy on the controller with the library's classes available and returns the value
     * of the script, which has to be something JSON can carry. Inside the script, library(name)
     * loads a class by its name below com.github.thomasvincent.jenkinsscripts, the way Jenkins
     * loads the library: from source, with the controller's own Groovy.
     */
    static Object evaluate(String groovy) {
        String output = script("""
            import jenkins.model.Jenkins
            def loader = new GroovyClassLoader(Jenkins.get().pluginManager.uberClassLoader)
            loader.addClasspath('/tmp/lib/src')
            def library = { String name -> loader.loadClass('com.github.thomasvincent.jenkinsscripts.' + name) }
            def body = {
                ${groovy}
            }
            println 'VALUE ' + groovy.json.JsonOutput.toJson([value: body()])
        """)
        String value = output.readLines().find { it.startsWith('VALUE ') }
        if (value == null) {
            throw new IllegalStateException("The script did not finish:\n${output}")
        }
        return new JsonSlurper().parseText(value.substring(6)).value
    }

    /** Evaluates the script until its value is true, and fails with the last value otherwise. */
    static void await(Duration timeout, String description, String groovy) {
        long deadline = System.nanoTime() + timeout.toNanos()
        while (System.nanoTime() < deadline) {
            if (evaluate(groovy) == true) {
                return
            }
            Thread.sleep(3000)
        }
        throw new IllegalStateException("Timed out after ${timeout} waiting for: ${description}")
    }

    /** The controller's address on NETWORK, for callers that cannot resolve ALIAS. */
    static String networkAddress() {
        GenericContainer jenkins = container()
        return jenkins.dockerClient.inspectContainerCmd(jenkins.containerId).exec()
            .networkSettings.networks.values().first().ipAddress
    }

    /** Creates or replaces a Pipeline job from src/live-test/pipelines/<file> and starts a build of it. */
    static void startPipeline(String job, String file) {
        String encoded = new File(REPO, "src/live-test/pipelines/${file}").bytes.encodeBase64().toString()
        run("""
            import jenkins.model.Jenkins
            import org.jenkinsci.plugins.workflow.cps.CpsFlowDefinition
            import org.jenkinsci.plugins.workflow.job.WorkflowJob
            def job = Jenkins.get().getItem('${job}') ?: Jenkins.get().createProject(WorkflowJob, '${job}')
            // Not sandboxed: the library administers the controller, as a trusted global library does.
            job.definition = new CpsFlowDefinition(new String('${encoded}'.decodeBase64(), 'UTF-8'), false)
            job.save()
            job.scheduleBuild2(0)
        """)
    }

    /** The last build of a job: whether it is still running, its result and its log so far. */
    static Map<String, Object> lastBuild(String job) {
        String output = script("""
            def build = jenkins.model.Jenkins.get().getItemByFullName('${job}')?.lastBuild
            println groovy.json.JsonOutput.toJson(build == null ? [started: false] :
                [started: true, building: build.building, result: build.result?.toString(), log: build.getLog(2000).join('\\n')])
        """)
        return new JsonSlurper().parseText(output.readLines().find { it.startsWith('{') }) as Map<String, Object>
    }

    /** Waits until the last build of a job satisfies the condition, and returns it. */
    static Map<String, Object> awaitBuild(String job, Duration timeout, Closure<Boolean> condition) {
        long deadline = System.nanoTime() + timeout.toNanos()
        Map<String, Object> build = [started: false]
        while (System.nanoTime() < deadline) {
            try {
                build = lastBuild(job)
                if (build.started && condition(build)) {
                    return build
                }
            } catch (IOException ignored) {
                // The controller is restarting.
            }
            Thread.sleep(2000)
        }
        throw new IllegalStateException("${job} did not get there within ${timeout}. Last seen:\n${build.log}")
    }

    /** Waits for the last build of a job to end and returns it. */
    static Map<String, Object> awaitResult(String job, Duration timeout) {
        return awaitBuild(job, timeout) { !it.building && it.result != null }
    }

    /**
     * Restarts the controller's container and waits until Jenkins answers again. Its home
     * directory is a volume of the container, so jobs and running builds are still there.
     */
    static void restart() {
        GenericContainer jenkins = container()
        jenkins.dockerClient.restartContainerCmd(jenkins.containerId).exec()
        // Docker publishes the port under a new number after a restart.
        httpPort = null
        long deadline = System.nanoTime() + Duration.ofMinutes(5).toNanos()
        while (System.nanoTime() < deadline) {
            try {
                // A short limit: a connection made while Jenkins is going down may never answer.
                script('println jenkins.model.Jenkins.get().version', Duration.ofSeconds(20))
                return
            } catch (IOException ignored) {
                // Still starting.
            }
            Thread.sleep(2000)
        }
        throw new IllegalStateException('Jenkins did not come back after the restart')
    }

    static synchronized URI uri(String path) {
        GenericContainer jenkins = container()
        if (httpPort == null) {
            def bindings = jenkins.dockerClient.inspectContainerCmd(jenkins.containerId).exec()
                .networkSettings.ports.bindings[new ExposedPort(HTTP_PORT)]
            if (!bindings) {
                throw new IOException('The controller has no published port yet')
            }
            httpPort = bindings[0].hostPortSpec as Integer
        }
        return URI.create("http://${jenkins.host}:${httpPort}${path}")
    }

    /** Runs a command in the controller container and fails with its output if it does not exit 0. */
    static String exec(String... command) {
        def result = container().execInContainer(command)
        if (result.exitCode != 0) {
            throw new IllegalStateException("${command.join(' ')} exited ${result.exitCode}: ${result.stdout}${result.stderr}")
        }
        return result.stdout
    }

    /**
     * Publishes a container's exposed ports on the loopback interface only, on ports Docker
     * picks. Testcontainers would otherwise publish them on every interface.
     */
    static <T extends GenericContainer> T loopbackOnly(T container) {
        container.withCreateContainerCmdModifier { cmd ->
            cmd.hostConfig
                .withPublishAllPorts(false)
                .withPortBindings(container.exposedPorts.collect {
                    new PortBinding(Ports.Binding.bindIp('127.0.0.1'), new ExposedPort(it))
                })
        }
        return container
    }

    private static String send(HttpClient client, HttpRequest.Builder request, Duration timeout) {
        HttpResponse<String> response = client.send(
            request.timeout(timeout).build(), HttpResponse.BodyHandlers.ofString())
        if (response.statusCode() != 200) {
            throw new IOException("${response.request().uri()} answered ${response.statusCode()}: ${response.body().take(2000)}")
        }
        return response.body()
    }

    private static GenericContainer start() {
        GenericContainer jenkins = new GenericContainer(
            new ImageFromDockerfile('jenkins-script-library-live', false)
                .withDockerfile(new File(REPO, 'src/live-test/Dockerfile').toPath()))
            .withNetwork(NETWORK)
            .withNetworkAliases(ALIAS)
            .withExposedPorts(HTTP_PORT)
            .withEnv('JAVA_OPTS', '-Djenkins.install.runSetupWizard=false -Dhudson.plugins.git.GitSCM.ALLOW_LOCAL_CHECKOUT=true')
            // Only what Jenkins loads from a library checkout: src/ also holds the test sources.
            .withCopyFileToContainer(MountableFile.forHostPath(new File(REPO, 'src/com').toPath(), 0755), '/repo/src/com')
            .withCopyFileToContainer(MountableFile.forHostPath(new File(REPO, 'vars').toPath(), 0755), '/repo/vars')
            .withCopyFileToContainer(MountableFile.forHostPath(new File(REPO, 'resources').toPath(), 0755), '/repo/resources')
            .withCopyFileToContainer(MountableFile.forHostPath(new File(REPO, 'src/live-test/steps').toPath(), 0755), '/repo/steps')
            .waitingFor(Wait.forHttp('/login').forPort(HTTP_PORT).withStartupTimeout(Duration.ofMinutes(5)))
        // The controller runs without authentication, so it must not be reachable from the network.
        loopbackOnly(jenkins)
        jenkins.start()
        // exec and check below reach the controller through this field.
        controller = jenkins
        try {
            // The controller clones the library from git, as it would in production.
            exec('sh', '-c', 'rm -rf /tmp/lib && mkdir /tmp/lib && cp -r /repo/src /repo/vars /repo/resources /tmp/lib/ && ' +
                'cd /tmp/lib && git init -q -b master && ' +
                'git -c user.name=live -c user.email=live@localhost add -A && ' +
                'git -c user.name=live -c user.email=live@localhost commit -q -m snapshot')
            List<Map<String, Object>> setup = check('setup')
            if (setup.any { !it.passed }) {
                throw new IllegalStateException("Fixture setup failed:\n${setup*.detail.join('\n')}")
            }
        } catch (Throwable e) {
            // Later specs must not run against a controller without its fixtures.
            controller = null
            httpPort = null
            jenkins.stop()
            throw e
        }
        return jenkins
    }
}
