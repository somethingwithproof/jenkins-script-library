# Credentials

`rotateCredentials` (Pipeline step) and `ManageCredentials` (console script) work on the system credentials in the global domain. They leave out folder credentials and other domains.

## Rotate a credential

You can rotate user name and password credentials and secret text.

1. Create a second credential of the same type in Jenkins, for example `deploy-next`, with the new secret.
2. Change the secret on the target system. Jobs that use the old secret fail from here until step 4.
3. Preview the rotation: `ManageCredentials.groovy rotate --id deploy --from deploy-next`
4. Add `--apply` to rotate. `deploy` keeps its ID, description and scope, and takes the secret and user name of `deploy-next`.
5. Test a job that uses `deploy`, then delete `deploy-next`.

Jenkins does not keep the old secret, so keep it elsewhere if you may need to go back. A system-scoped secret cannot go into a credential that jobs can read. If you manage credentials with configuration as code, change them there too, or the next reload brings the old secret back.

## Find unused credentials

`ManageCredentials.groovy unused --days 90` lists credentials without a recorded use in 90 days. This is a list to review, not a list to delete. Jenkins loses usage records in these cases:

- The builds that used the credential are deleted. The records of agent connections go at the daily cleanup.
- The credential changes, configuration as code reloads it, or its plugin is updated.
- The plugin that uses it records nothing, or an administrator turned the records off.

## Check credentials against your limits

`ManageCredentials.groovy policy --max-age 180 --max-unused 90` gives each credential `pass`, `fail` or `unknown`. The check passes only when it found at least one credential and all of them pass. This is not a SOX, HIPAA or PCI-DSS assessment.

Jenkins does not know how old a secret is. The age counts from the last rotation with this library, and is unknown if the secret changed in any other way since then. The dates are in `jenkins-script-library/credential-rotations.json` in the Jenkins home directory. That file holds no secrets.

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
