# Credentials

`rotateCredentials` (Pipeline step) and `ManageCredentials` (console script) work on the system credentials in the global domain. They leave out folder credentials and other domains.

## Rotate a credential

You can rotate user name and password credentials and secret text. Run the Script Console examples on this page as an administrator, from a copy of this repository on the controller. Put these lines before each one:

```groovy
def loader = new GroovyClassLoader(getClass().classLoader)
loader.addClasspath('/path/on/controller/jenkins-script-library/src')
def credentials = loader.loadClass('com.github.thomasvincent.jenkinsscripts.credentials.CredentialRotationManager').newInstance()
```

`ManageCredentials` does the same with [command-line options](../README.md#command-line-and-script-console-entry-points).

1. Create a second credential of the same type in Jenkins, for example `deploy-next`, with the new secret.
2. Preview the rotation. This catches a wrong ID, type or scope before anything changes:

   ```groovy
   println credentials.rotateCredential('deploy', 'deploy-next', true)
   ```

3. Change the secret on the target system. Jobs that use the old secret fail from here until step 4.
4. Run the example again with `false` instead of `true` to rotate. `deploy` keeps its ID, description and scope, and takes the secret and user name that `deploy-next` has at that moment, so do not change `deploy-next` after the preview.
5. Test a job that uses `deploy`, then delete `deploy-next`.

Jenkins does not keep the old secret, so keep it elsewhere if you may need to go back. A system-scoped secret cannot go into a credential that jobs can read. If you manage credentials with configuration as code, change them there too, or the next reload brings the old secret back.

## Find unused credentials

This example lists credentials without a recorded use in 90 days:

```groovy
println credentials.findUnusedCredentials(90)
```

This is a list to review, not a list to delete. Jenkins loses usage records in these cases:

- The builds that used the credential are deleted. The records of agent connections go at the daily cleanup.
- The credential changes, configuration as code reloads it, or its plugin is updated.
- The plugin that uses it records nothing, or an administrator turned the records off.

## Check credentials against your limits

This example gives each credential `pass`, `fail` or `unknown`:

```groovy
println credentials.checkPolicy(maxAgeDays: 180, maxUnusedDays: 90)
```

The check passes only when it found at least one credential and all of them pass. This is not a SOX, HIPAA or PCI-DSS assessment.

Jenkins does not know how old a secret is. The age counts from the last rotation with this library, and is unknown while the credential holds any other secret. If someone changes the secret and later puts the rotated one back, the age counts from that rotation again. The dates are in `jenkins-script-library/credential-rotations.json` in the Jenkins home directory. That file holds no secrets.

## Use in pipelines

A build normally runs as the SYSTEM user, whoever wrote its Jenkinsfile, so a permission check does not hold it back. A build can therefore only list credentials, unless an administrator starts Jenkins with this Java option:

```
-Dcom.github.thomasvincent.jenkinsscripts.credentials.allowInBuilds=true
```

**The option lets every job author on the controller** see which jobs use which credentials and overwrite global credentials. They can also change the recorded rotation dates. Set it only if you would trust all of them with that. Otherwise use the script. A build that runs as SYSTEM can never rotate credentials with system scope.

Backups and restores also cover credentials. They have [their own option](../vars/README.md#controller-administration).

A job that runs as an administrator, for example through the Authorize Project plugin, needs no option and can rotate every credential. Anyone who can edit its Jenkinsfile can then do the same.

```groovy
@Library('jenkins-script-library') _

def candidates = rotateCredentials.findUnused(days: 90).credentials
def policy = rotateCredentials.checkPolicy(maxAgeDays: 180, maxUnusedDays: 90)
rotateCredentials.rotate(id: 'deploy', from: 'deploy-next', dryRun: false)
```

The step and the script need the Overall/Administer permission. Listing needs only Credentials/View.
