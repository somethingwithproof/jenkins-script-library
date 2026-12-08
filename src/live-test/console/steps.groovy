// Runs one pipeline per step in vars/, loading the library the way a Jenkinsfile does.
import jenkins.model.Jenkins
import org.jenkinsci.plugins.workflow.cps.CpsFlowDefinition
import org.jenkinsci.plugins.workflow.job.WorkflowJob

def j = Jenkins.get()
def runs = [:]
new File('/repo/steps').listFiles().findAll { it.name.endsWith('.jenkinsfile') }.sort { it.name }.each { file ->
    String name = 'step-' + (file.name - '.jenkinsfile')
    def job = j.getItem(name) ?: j.createProject(WorkflowJob, name)
    // Not sandboxed: these steps administer the controller, as a trusted global library does.
    job.definition = new CpsFlowDefinition(file.text, false)
    job.save()
    runs[name] = job
}
// One at a time: several of the steps read or change controller-wide state.
runs.each { name, job ->
    def run
    try {
        run = job.scheduleBuild2(0).get(180, java.util.concurrent.TimeUnit.SECONDS)
    } catch (Exception e) {
        println "FAIL ${name}: ${e.class.simpleName}"
        return
    }
    if (run.result.toString() == 'SUCCESS') {
        println "PASS ${name}"
    } else {
        println "FAIL ${name}: ${run.result}"
        run.getLog(400).findAll { !(it =~ /^\[Pipeline\]|^\tat |^\s*$/) }.takeRight(15).each { println "     ${it.take(240)}" }
    }
}
println 'DONE steps'
