# Upgrade guide

## Upgrading from 1.0.0 to the next release

- **Java 25 images.** The controller image now runs Java 25, and no longer contains Gradle. Agents that connect to it need Java 21 or 25.
- **Helm 4 by default.** `helmDeploy.setup()` and `HelmHelper.use()` install Helm 4 when you name no version. To stay on Helm 3 for now, pass a version, for example `helmDeploy.setup('3.22.2')`. Read the [Helm 4 changes](https://helm.sh/docs/overview/) before you deploy with it.
- **Vulnerability scan.** `PLUGIN-002` now reports the advisories published by the Jenkins update sites, where it used to check three hardcoded plugins. The evidence has `advisory` in place of `cve` and `vulnerableBelow`. `PLUGIN-004` is new and means that no advisory data was available. `JVM-001` and `JVM-002` follow the Jenkins Java support policy. `JVM-004` is gone, because Java 24 permanently disabled the Security Manager it recommended.
- **Compatibility check.** `GroovyCompatibilityVerifier.isCompatibleJavaVersion()` needs Java 21, as the pinned Jenkins LTS does.
- **Script errors.** `AnalyzePipelineMetrics`, `ManageCredentials`, `OptimizeCloudCosts` and `ManageHelmInstallation` fail with an error on bad arguments. They used to stop the Jenkins process. `ManageHelmInstallation` only lists versions; its install option never worked outside a Pipeline.
- **Credential tools.** Rotation, usage and policy checks now work. Earlier versions changed no credential and counted every credential as unused, so if you ran a rotation with one, the secrets are unchanged. See [credentials.md](credentials.md).
  - `rotateCredentials.rotate()` needs `id` and `from`, and only previews unless you pass `dryRun: false`.
  - `.findUnused()` returns a map with `days`, `note` and `credentials`.
  - `.checkCompliance()` and the `compliance` command are gone. Use `.checkPolicy()` and `policy` with your own limits.
  - Builds that run as SYSTEM, which is the default, can only list credentials until an administrator sets the system property `com.github.thomasvincent.jenkinsscripts.credentials.allowInBuilds`.
  - Listing needs the Credentials/View permission, where Overall/Read was enough. Everything else needs Overall/Administer.
  - `analyze` returns `analysisTimestamp`, `summary` (`totalCredentials`, `byType`) and `credentials` (`id`, `type`, `description`, `scope`, and with `includeUsage: true` also `lastRotated`, `lastUsed` and `usedBy`). The strength, compliance and recommendation fields are gone.
  - In `CredentialRotationManager`, `rotateCredential(id, sourceId, dryRun)` replaces `rotateCredentials`, `trackCredentialUsage` is gone, and `analyzeCredentials()` leaves usage out by default. The class is final and its constructor takes no arguments. `CredentialComplianceReport`, `RotationPolicy` and `SecureCredentialGenerator` are gone.
- **Job throttles.** The limits in `JobScheduler` now hold builds back; earlier versions only recorded them. See [throttles.md](throttles.md).
  - Setting, removing or listing a limit needs Overall/Administer. Builds that run as SYSTEM can list limits but not change them.
  - `--auto-optimize` sets real limits on busy jobs. Its output names the jobs; undo a limit with `--remove-throttle-job`. `--remove-all-throttles` also removes the limits that you set yourself.
  - A limit below 1 or a negative period is an error.
  - `ThrottleConfig` is final and only describes a limit: `tryAcquire`, `isAllowedToStart`, `recordExecution` and `executionTimes` are gone.
- **Controller files in builds.** Pipelines that call `backupJenkinsConfig` now fail until an administrator starts Jenkins with `-Dcom.github.thomasvincent.jenkinsscripts.allowControllerFilesInBuilds=true`. The same goes for other code that runs as SYSTEM, such as init hooks, and for `JenkinsConfigBackup`, `JobTemplate`, `JobArchivalManager`, `JobMigrator`, `JobConfigAuditor` and `JobParameterManager.renameParameter()`. The console scripts work for administrators as before. Read [what the option allows](../vars/README.md#controller-administration) before you set it.
- **Repository layout.** The guides moved from the repository root to `docs/`. The unused Compose integration environment, `config/init.groovy.d` and `version.properties` are gone; use `./gradlew liveTest`, [examples/jcasc](../examples/jcasc/jenkins.yaml) and `VERSION`.

## Upgrading to Version 1.0.0

### Overview

Version 1.0.0 is the first stable release of the Jenkins Script Library. This guide provides information about compatibility and upgrade considerations.

### Groovy and Java Versions

The library is built and tested against one Jenkins LTS release, the `jenkinsLtsVersion` pinned in `build.gradle`, on Java 21 and Java 25. Jenkins loads `src/` and `vars/` as source with the Groovy it bundles (2.4), so that code stays Groovy 2.4 compatible. See [COMPATIBILITY_TESTING.md](testing.md).

### Dependency Changes

If you were using pre-release versions, note that the dependency coordinates have changed:

```groovy
// Previous (pre-release)
implementation 'com.github.thomasvincent:jenkins-scripts:0.x.y'

// New (1.0.0)
implementation 'com.github.thomasvincent:jenkins-script-library:1.0.0'
```

### API Changes

- All classes now follow a standard structure with proper package organization
- All utility classes now follow SOLID principles with explicit dependencies
- Script entry points are now in the `com.github.thomasvincent.jenkinsscripts.scripts` package

### Migration from Legacy Scripts

If you were using the individual scripts from previous versions:

1. Replace direct script usage with corresponding class usage:
   - `clean-build-history.groovy` → `com.github.thomasvincent.jenkinsscripts.jobs.JobCleaner`
   - `slave-list-all-slave-nodes.groovy` → `com.github.thomasvincent.jenkinsscripts.nodes.SlaveInfoManager`
   - `slave-start-offline-slave-nodes.groovy` → `com.github.thomasvincent.jenkinsscripts.nodes.ComputerLauncher`

2. Adjust for new method signatures and parameter names

3. Use the script entry points in the `scripts` package for CLI usage

### Example Migrations

#### Old way (direct script usage):
```groovy
evaluate(new File("clean-build-history.groovy"))
```

#### New way (library usage):
```groovy
import com.github.thomasvincent.jenkinsscripts.jobs.JobCleaner
import jenkins.model.Jenkins

def jenkins = Jenkins.get()
def cleaner = new JobCleaner(jenkins, "my-job", true, 25, 100)
cleaner.clean()
```
