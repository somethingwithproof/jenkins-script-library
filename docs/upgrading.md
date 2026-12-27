# Upgrade guide

## Upgrading from 1.0.0 to the next release

- **Java 25 images.** The controller image now runs Java 25, and no longer contains Gradle. Agents that connect to it need Java 21 or 25.
- **Helm 4 by default.** `helmDeploy.setup()` and `HelmHelper.use()` install Helm 4 when you name no version. To stay on Helm 3 for now, pass a version, for example `helmDeploy.setup('3.22.2')`. Read the [Helm 4 changes](https://helm.sh/docs/overview/) before you deploy with it.
- **Vulnerability scan.** `PLUGIN-002` now reports the advisories published by the Jenkins update sites, where it used to check three hardcoded plugins. The evidence has `advisory` in place of `cve` and `vulnerableBelow`. `PLUGIN-004` is new and means that no advisory data was available. `JVM-001` and `JVM-002` follow the Jenkins Java support policy. `JVM-004` is gone, because Java 24 permanently disabled the Security Manager it recommended.
- **Compatibility check.** `GroovyCompatibilityVerifier.isCompatibleJavaVersion()` needs Java 21, as the pinned Jenkins LTS does.
- **Script errors.** `AnalyzePipelineMetrics`, `ManageCredentials`, `OptimizeCloudCosts` and `ManageHelmInstallation` fail with an error on bad arguments. They used to stop the Jenkins process. `ManageHelmInstallation` only lists versions; its install option never worked outside a Pipeline.
- **Credential tools.** `rotateCredentials.rotate()`, `.findUnused()` and `.checkCompliance()`, and the `rotate`, `unused` and `compliance` commands of `ManageCredentials`, now fail with a "not implemented" error. They never worked: rotation changed no credential, and every credential counted as unused. If you ran a rotation with an earlier version, the secrets are unchanged, so rotate them yourself. `analyze` returns `analysisTimestamp`, `summary` (`totalCredentials`, `byType`) and `credentials` (`id`, `type`, `description`, `scope`). The age, strength, usage, compliance and recommendation fields are gone, and `includeUsage: true` fails. Listing credentials now needs the Credentials/View permission, where Overall/Read was enough. A Pipeline build is checked as the user it runs as, which by default is SYSTEM and always passes. In `CredentialRotationManager`, `rotateCredentials`, `findUnusedCredentials`, `trackCredentialUsage` and `analyzeCredentials(true)` throw `UnsupportedOperationException`, and `analyzeCredentials()` now leaves usage out by default. `CredentialComplianceReport`, `RotationPolicy` and `SecureCredentialGenerator` are gone.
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
