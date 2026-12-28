// Loads every script console entry point the way an administrator would and asks it for help.
// Some scripts parse their own arguments and log the help text, so a script passes when it
// loads and ends without an error.
import jenkins.model.Jenkins

// The way the README and docs/credentials.md load the library.
def loader = new GroovyClassLoader(getClass().classLoader)
loader.addClasspath('/tmp/lib/src')
def directory = new File('/tmp/lib/src/com/github/thomasvincent/jenkinsscripts/scripts')
directory.listFiles().findAll { it.name.endsWith('.groovy') }.sort { it.name }.each { script ->
    def output = new StringWriter()
    def binding = new Binding(args: ['--help'] as String[], out: new PrintWriter(output))
    try {
        new GroovyShell(loader, binding).evaluate(script)
        println "PASS ${script.name} --help"
    } catch (Throwable t) {
        println "FAIL ${script.name} --help: ${t.class.simpleName}: ${(t.message ?: '').readLines().take(2).join(' | ').take(260)}"
    }
}

// The two calls that the README and docs/credentials.md show.
def shown = new StringWriter()
new GroovyShell(loader, new Binding(out: new PrintWriter(shown)))
    .run(new File(directory, 'AuditPlugins.groovy'), ['--format', 'json'])
println "${shown.toString().contains('credentials') ? 'PASS' : 'FAIL'} script with options as documented"
def credentials = loader.loadClass('com.github.thomasvincent.jenkinsscripts.credentials.CredentialRotationManager').newInstance()
println "${credentials.findUnusedCredentials(0)*.id == ['test-cred'] ? 'PASS' : 'FAIL'} credential examples as documented"

// Runs one script with arguments and hands its output to the check.
def run = { String name, List<String> arguments, Closure<Boolean> check ->
    def output = new StringWriter()
    def binding = new Binding(args: arguments as String[], out: new PrintWriter(output))
    String label = "${name} ${arguments.join(' ')}"
    try {
        new GroovyShell(loader, binding).evaluate(new File(directory, "${name}.groovy"))
        String text = output.toString()
        println(check(text) ? "PASS ${label}" : "FAIL ${label}: unexpected output: ${text.readLines().take(12).join(' | ').take(600)}")
    } catch (Throwable t) {
        println "FAIL ${label}: ${t.class.simpleName}: ${(t.message ?: '').readLines().take(2).join(' | ').take(260)}"
    }
}

// A mistake in the arguments must fail the script and leave the controller running.
[AnalyzePipelineMetrics: ['pipe-a', '0'], ManageCredentials: ['no-such-command'],
 OptimizeCloudCosts: ['no-such-command'], ManageHelmInstallation: ['--version', '4.3.3']].each { name, arguments ->
    try {
        new GroovyShell(loader, new Binding(args: arguments as String[], out: new PrintWriter(new StringWriter())))
            .evaluate(new File(directory, "${name}.groovy"))
        println "FAIL ${name} ${arguments.join(' ')}: ended without an error"
    } catch (Exception e) {
        println "${e.toString().contains('AbortException') ? 'PASS' : 'FAIL'} ${name} ${arguments.join(' ')} is refused: ${e.class.simpleName}"
    }
}

// Commands that are gone, incomplete or mistyped must fail rather than report a result.
[['compliance'], ['policy'], ['rotate', '--apply'], ['rotate', '--id', 'test-cred', '--from', 'no-such-id', '--apply'],
 ['unused', '--dais', '5'], ['unused', '--days', 'x']].each { arguments ->
    try {
        new GroovyShell(loader, new Binding(args: arguments as String[], out: new PrintWriter(new StringWriter())))
            .evaluate(new File(directory, 'ManageCredentials.groovy'))
        println "FAIL ManageCredentials ${arguments.join(' ')}: ended without an error"
    } catch (hudson.AbortException | IllegalArgumentException e) {
        println "PASS ManageCredentials ${arguments.join(' ')} is refused"
    }
}

// This script writes to its logger, not to the console, so read what it logs.
def credentialLogger = java.util.logging.Logger.getLogger('com.github.thomasvincent.jenkinsscripts.ManageCredentials')
[unused: { it.contains('credentials have no recorded use in 0 days') && it.contains('test-cred') },
 policy: { it.contains('Policy not passed') && it.contains('UNKNOWN test-cred') },
 summary: { it.contains('Total Credentials: 1') && it.contains('PASSWORD: 1') && !it.contains('test-cred') },
 text: { it.contains('Total Credentials: 1') && it.contains('Credential: test-cred') && it.contains('Type: PASSWORD') },
 json: {
     def report = new groovy.json.JsonSlurper().parseText(it.substring(it.indexOf('{'), it.lastIndexOf('}') + 1))
     report.summary == [totalCredentials: 1, byType: [PASSWORD: 1]] && report.credentials*.id == ['test-cred']
 }].each { format, check ->
    def logged = new StringBuffer()
    def handler = new java.util.logging.StreamHandler() {
        @Override
        void publish(java.util.logging.LogRecord record) { logged.append(record.message).append('\n') }
    }
    credentialLogger.addHandler(handler)
    try {
        List arguments = format == 'unused' ? ['unused', '--days', '0'] :
            (format == 'policy' ? ['policy', '--max-age', '30'] : ['analyze', '--format', format])
        run('ManageCredentials', arguments) { check(logged.toString()) }
    } finally {
        credentialLogger.removeHandler(handler)
    }
}

// pipe-a has a Build stage and a Test stage that sleeps for ten seconds. The threshold sits well
// above what a Build stage takes on a busy machine.
run('AnalyzePipelinePerformance', ['--job', 'pipe-a']) {
    it.contains('PIPELINE: pipe-a') && it.contains('Build:') && it.contains('Test:')
}
run('AnalyzePipelinePerformance', ['--job', 'pipe-a', '--json']) {
    // The script prints one JSON document; the stages are somewhere inside it.
    new groovy.json.JsonSlurper().parseText(it)
    it.contains('pipe-a') && it.contains('"Test"')
}
run('AnalyzePipelinePerformance', ['--job', 'pipe-a', '--threshold', '8']) {
    it.contains('Test:') && !it.contains('Build:')
}
// A trend needs a second build to compare with; the queue merges the two that setup asks for.
try {
    Jenkins.get().getItemByFullName('pipe-a').scheduleBuild2(0).get(120, java.util.concurrent.TimeUnit.SECONDS)
} catch (Exception e) {
    println "FAIL second build of pipe-a: ${e.class.simpleName}"
}
run('AnalyzePipelinePerformance', ['--pattern', 'pipe-.*', '--trends']) {
    it.contains('PIPELINE: pipe-a') && it.contains('TRENDS:')
}
run('AuditJenkinsSecurity', ['--format', 'json']) {
    // A progress line comes before the document.
    new groovy.json.JsonSlurper().parseText(it.substring(it.indexOf('{'))).report.timestamp ==~ /\d{4}-\d\d-\d\dT\d\d:\d\d:\d\dZ/
}
run('AuditJavaRuntimes', ['--format', 'json']) {
    new groovy.json.JsonSlurper().parseText(it).runtimes[0].major == 25
}
run('GenerateControllerSbom', ['--spec-version', '1.6']) {
    new groovy.json.JsonSlurper().parseText(it).specVersion == '1.6'
}
run('SecurityVulnerabilityScan', ['--areas', 'plugins,jvm', '--severity', 'info']) {
    !it.contains('Security Manager')
}
println 'DONE scripts'
