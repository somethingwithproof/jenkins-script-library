// Exercises the library classes against the live controller: credential inventory, metrics,
// backups, auditing and the option parser.
import jenkins.model.Jenkins
import hudson.model.*
def gcl = new GroovyClassLoader(Jenkins.get().pluginManager.uberClassLoader)
gcl.addClasspath('/tmp/lib/src')
def P = 'com.github.thomasvincent.jenkinsscripts.'
def j = Jenkins.get()
def check = { String name, Closure c ->
    try { println "${c() ? 'PASS' : 'FAIL'} ${name}" } catch (Throwable t) {
        def at = t.stackTrace.find { it.fileName?.endsWith('.groovy') && !it.className.startsWith('Script') }
        println "ERROR ${name}: ${t.class.simpleName}: ${(t.message ?: '').readLines().take(2).join(' | ').take(240)} @ ${at?.fileName}:${at?.lineNumber}"
    }
}
// Never print secret values: only compare them.
def current = { com.cloudbees.plugins.credentials.CredentialsProvider.lookupCredentialsInItemGroup(com.cloudbees.plugins.credentials.common.StandardUsernamePasswordCredentials, j, hudson.security.ACL.SYSTEM2, []).find { it.id == 'test-cred' }.password.plainText }

def Rot = gcl.loadClass(P + 'credentials.CredentialRotationManager')
String before = current()
check('credential rotation is refused and changes nothing') {
    [true, false].every { dryRun ->
        try { Rot.newInstance(j).rotateCredentials(dryRun, [PASSWORD: 1]); false } catch (UnsupportedOperationException e) { current() == before }
    }
}
check('credential inventory sees the stored credential') {
    def a = Rot.newInstance(j).analyzeCredentials()
    a.summary == [totalCredentials: 1, byType: [PASSWORD: 1]] && a.credentials*.id == ['test-cred']
}


def Mig = gcl.loadClass(P + 'jobs.JobMigrator')
check('migration within one controller is refused') {
    try { Mig.newInstance(j, j, [:]); false } catch (IllegalArgumentException e) { e.message.contains('distinct') }
}

def Exp = gcl.loadClass(P + 'monitoring.PrometheusMetricsExporter')
check('exporter counts recorded builds') {
    def e = Exp.newInstance()
    e.recordBuildCompletion('pipe-a', 'SUCCESS', 1000); e.recordBuildCompletion('pipe-a', 'FAILURE', 2000)
    String text = e.exportMetrics()
    text.contains('builds_total 2') && text.contains('builds_failed_total 1') && e.metricsSummary.jobs == ['pipe-a']
}
check('exporter output parses as Prometheus text') {
    def e = Exp.newInstance(); e.recordBuildCompletion('pipe-a', 'SUCCESS', 1000); e.recordStageExecution('pipe-a', 'Build', 120, true)
    e.exportMetrics().readLines().findAll { it && !it.startsWith('#') }.every { it ==~ /[a-zA-Z_:][a-zA-Z0-9_:]*(\{.*\})? -?[0-9.eE+-]+(NaN)?/ }
}

def Heal = gcl.loadClass(P + 'healing.SelfHealingAgentManager')
check('self-healing starts, checks and stops') {
    def m = Heal.newInstance([healthCheckIntervalMs: 60000]); m.start(); boolean ran = m.isRunning()
    m.performHealthCheck(); def s = m.getStatistics(); m.stop()
    ran && s instanceof Map && !m.isRunning()
}

def Gen = gcl.loadClass(P + 'pipeline.PipelineGenerator')
check('generator substitutes and runs no code') {
    def g = Gen.newInstance('a ${name} b $name c ${env.BUILD_ID} d ${new File("/tmp/should-not-exist").text = "x"}')
    def out = g.generate([name: 'N'])
    out.startsWith('a N b N c ${env.BUILD_ID} d ${new File') && !new File('/tmp/should-not-exist').exists()
}
check('generator inserts values literally') {
    Gen.newInstance('x ${v} y').generate([v: 'a$1\\b ${v}']) == 'x a$1\\b ${v} y'
}

def Cost = gcl.loadClass(P + 'cost.CloudCostOptimizer')
check('cost analysis runs') { def c = Cost.newInstance(j); def a = c.analyzeCosts([includeAllocations: true]); a.totalCost != null && a.providers instanceof Map }

def Bak = gcl.loadClass(P + 'config.JenkinsConfigBackup')
check('backup of selected files, listing and purge') {
    new File('/tmp/b2').deleteDir()
    def b = Bak.newInstance(j)
    def first = b.withConfigFiles(['config.xml']).withCompression(true).createBackup('/tmp/b2')
    Thread.sleep(1100)
    def second = b.withConfigFiles(['config.xml', 'nodes/']).withCompression(false).createBackup('/tmp/b2')
    def listed = b.listAvailableBackups('/tmp/b2')
    int purged = b.purgeOldBackups('/tmp/b2', 1)
    def left = b.listAvailableBackups('/tmp/b2')
    new File(first.toString()).name.endsWith('.zip') && new File(second.toString(), 'config.xml').length() > 0 &&
        listed.size() == 2 && purged == 1 && left.size() == 1 && left[0].path.toString() == second.toString() && !new File(first.toString()).exists()
}
check('backup of jobs leaves build records out') {
    new File('/tmp/b3').deleteDir()
    def b = Bak.newInstance(j)
    // A checked-out repository may carry its own config.xml; it is still a workspace.
    def workspace = new File(j.rootDir, 'jobs/free-a/workspace'); workspace.mkdirs(); new File(workspace, 'config.xml').text = '<x/>'
    def path = b.withConfigFiles(['jobs/']).withCompression(true).createBackup('/tmp/b3')
    def names = new java.util.zip.ZipFile(path.toString()).entries().collect { it.name }
    names.contains('jobs/free-a/config.xml') && names.contains('jobs/team/jobs/inner-job/config.xml') &&
        !names.any { it =~ '^jobs/[^/]+/builds/' } && !names.any { it =~ '/jobs/[^/]+/builds/' } &&
        !names.any { it.contains('/workspace/') }
}

check('backup tells build records from jobs named builds or jobs') {
    ['builds', 'jobs'].each { name ->
        if (j.getItem(name) == null) {
            def job = j.createProject(hudson.model.FreeStyleProject, name)
            job.scheduleBuild2(0).get(60, java.util.concurrent.TimeUnit.SECONDS)
        }
    }
    new File('/tmp/b4').deleteDir()
    def path = Bak.newInstance(j).withConfigFiles(['jobs/']).withCompression(true).createBackup('/tmp/b4')
    def names = new java.util.zip.ZipFile(path.toString()).entries().collect { it.name }
    ['builds', 'jobs'].each { j.getItem(it).delete() }
    names.contains('jobs/builds/config.xml') && names.contains('jobs/jobs/config.xml') &&
        !names.any { it.startsWith('jobs/builds/builds/') } && !names.any { it.startsWith('jobs/jobs/builds/') }
}

def Aud = gcl.loadClass(P + 'security.JenkinsSecurityAuditor')
check('security audit returns findings and HTML') { def a = Aud.newInstance(j); a.runFullAudit().size() > 0 && a.generateHtmlReport().contains('<html') }

def Cl = gcl.loadClass(P + 'jobs.JobCleaner')
// The cleaner handles freestyle-style projects only, so this uses one of those.
check('cleaner keeps keep-forever builds') {
    def job = j.getItem('free-a')
    2.times { job.scheduleBuild2(0).get(60, java.util.concurrent.TimeUnit.SECONDS) }
    def first = job.firstBuild; first.keepLog(true)
    boolean cleaned = Cl.newInstance(j, 'free-a', false, 100).clean()
    def left = job.builds*.number
    first.keepLog(false)
    if (!cleaned || left != [first.number]) { throw new IllegalStateException("cleaned: ${cleaned}, builds left: ${left}, kept forever: ${first.number}") }
    true
}
def Ver = gcl.loadClass(P + 'util.GroovyCompatibilityVerifier')
check('verifier accepts this runtime') { Ver.isCompatibleGroovyVersion() && Ver.isCompatibleJavaVersion() && Ver.compareVersions('21', '21.0.0') == 0 && Ver.compareVersions('21.0.9', '21') > 0 }
def Cli = gcl.loadClass(P + 'util.CliBuilder')
check('option parser handles values, flags, repeats and errors') {
    def c = Cli.newInstance(usage: 'x'); c.with { h(longOpt: 'help', 'h'); o(longOpt: 'out', args: 1, 'o'); p(longOpt: 'param', args: 2, valueSeparator: '=', 'p'); n(longOpt: 'num', args: 1, type: Integer, required: true, 'n') }
    def o = c.parse(['-o', 'f', '--num=5', '-p', 'a=b=c', '-p', 'd=e', 'rest'])
    boolean failed = false
    try { c.parse(['-o', 'f']) } catch (IllegalArgumentException e) { failed = e.message.contains('--num') }
    o.o == 'f' && o.out == 'f' && o.n == 5 && !o.h && o.ps as List == ['a', 'b=c', 'd', 'e'] && o.arguments() == ['rest'] && failed && c.parse(['-h']).h
}
println 'DONE library'
