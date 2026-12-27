// Creates the fixtures the other checks use and registers the library snapshot.
import com.cloudbees.hudson.plugins.folder.Folder
import com.cloudbees.plugins.credentials.CredentialsScope
import com.cloudbees.plugins.credentials.SystemCredentialsProvider
import com.cloudbees.plugins.credentials.domains.Domain
import com.cloudbees.plugins.credentials.impl.UsernamePasswordCredentialsImpl
import hudson.model.FreeStyleProject
import hudson.model.Job
import hudson.tasks.Shell
import jenkins.model.Jenkins
import jenkins.plugins.git.GitSCMSource
import org.jenkinsci.plugins.workflow.cps.CpsFlowDefinition
import org.jenkinsci.plugins.workflow.job.WorkflowJob
import org.jenkinsci.plugins.workflow.libs.GlobalLibraries
import org.jenkinsci.plugins.workflow.libs.LibraryConfiguration
import org.jenkinsci.plugins.workflow.libs.SCMSourceRetriever

def j = Jenkins.get()
j.setNumExecutors(4)
if (j.getItem('free-a') == null) {
    def passing = j.createProject(FreeStyleProject, 'free-a')
    passing.buildersList.add(new Shell('echo hello'))
    passing.save()
    def failing = j.createProject(FreeStyleProject, 'free-b')
    failing.buildersList.add(new Shell('exit 1'))
    failing.save()
    def folder = j.createProject(Folder, 'team')
    def inner = folder.createProject(FreeStyleProject, 'inner-job')
    inner.buildersList.add(new Shell('echo inner'))
    inner.save()
    def pipeline = j.createProject(WorkflowJob, 'pipe-a')
    pipeline.definition = new CpsFlowDefinition("node { stage('Build') { echo 'build' }; stage('Test') { sleep 10 } }", true)
    pipeline.save()
    // A placeholder value for a throwaway test controller, not a real secret.
    def credential = new UsernamePasswordCredentialsImpl(
        CredentialsScope.GLOBAL, 'test-cred', 'test credential', 'tester', 'placeholder-value')
    SystemCredentialsProvider.instance.store.addCredentials(Domain.global(), credential)
}

def library = new LibraryConfiguration('jenkins-script-library', new SCMSourceRetriever(new GitSCMSource('file:///tmp/lib')))
library.defaultVersion = 'master'
library.implicit = false
GlobalLibraries.get().libraries = [library]

// Build history for the metrics, health and cleanup checks.
def builds = ['free-a', 'free-a', 'free-a', 'free-b', 'free-b', 'pipe-a', 'pipe-a', 'team/inner-job'].collect {
    j.getItemByFullName(it, Job).scheduleBuild2(0)
}
builds.each { it.get(120, java.util.concurrent.TimeUnit.SECONDS) }
println "PASS fixtures ready: ${j.getAllItems(Job)*.fullName.sort().join(', ')}"
println 'DONE setup'
