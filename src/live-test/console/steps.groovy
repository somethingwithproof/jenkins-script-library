// Runs one pipeline per step in vars/, loading the library the way a Jenkinsfile does.
import jenkins.model.Jenkins
import org.jenkinsci.plugins.workflow.cps.CpsFlowDefinition
import org.jenkinsci.plugins.workflow.job.WorkflowJob

def j = Jenkins.get()
def runs = [:]
new File('/repo/steps').listFiles().findAll { it.name.endsWith('.jenkinsfile') }.sort { it.name }.each { file ->
    String name = 'step-' + (file.name - '.jenkinsfile')
    def job = j.getItem(name) ?: j.createProject(WorkflowJob, name)
    // Most steps administer the controller, so their tests run unsandboxed. A test that checks what
    // any job author can reach has .sandbox in its name.
    job.definition = new CpsFlowDefinition(file.text, name.endsWith('.sandbox'))
    job.save()
    runs[name] = job
}
// One at a time: several of the steps read or change controller-wide state.
runs.each { name, job ->
    def run
    // A test with .optin in its name needs what an administrator would set, and two system credentials.
    boolean optIn = name.contains('.optin')
    def store = com.cloudbees.plugins.credentials.SystemCredentialsProvider.instance.store
    def domain = com.cloudbees.plugins.credentials.domains.Domain.global()
    // Only the option the test needs, so that a tool that checks the wrong one fails.
    String property = 'com.github.thomasvincent.jenkinsscripts.' +
        (name.startsWith('step-credential') ? 'credentials.allowInBuilds' : 'allowControllerFilesInBuilds')
    // A test with .reload in its name runs as if Jenkins were loading its configuration from disk.
    def level = Jenkins.getDeclaredField('initLevel')
    level.accessible = true
    try {
        if (name.contains('.reload')) {
            level.set(j, hudson.init.InitMilestone.JOB_CONFIG_ADAPTED)
        }
        if (optIn) {
            System.setProperty(property, 'true')
            ['fixture-system', 'fixture-system-next'].each { id ->
                store.addCredentials(domain, new com.cloudbees.plugins.credentials.impl.UsernamePasswordCredentialsImpl(
                    com.cloudbees.plugins.credentials.CredentialsScope.SYSTEM, id, 'fixture', 'tester', "placeholder-${id}".toString()))
            }
        }
        run = job.scheduleBuild2(0).get(180, java.util.concurrent.TimeUnit.SECONDS)
    } catch (Exception e) {
        println "FAIL ${name}: ${e.class.simpleName}"
        return
    } finally {
        level.set(j, hudson.init.InitMilestone.COMPLETED)
        if (optIn) {
            System.clearProperty(property)
            store.getCredentials(domain).findAll { it.id.startsWith('fixture-system') }.each { store.removeCredentials(domain, it) }
        }
    }
    if (run.result.toString() == 'SUCCESS') {
        println "PASS ${name}"
    } else {
        println "FAIL ${name}: ${run.result}"
        run.getLog(400).findAll { !(it =~ /^\[Pipeline\]|^\tat |^\s*$/) }.takeRight(15).each { println "     ${it.take(240)}" }
    }
}
println 'DONE steps'
