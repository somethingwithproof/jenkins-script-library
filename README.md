<!-- translations:start -->
**Languages:** **English** · [Deutsch](docs/i18n/de/README.md) · [Español](docs/i18n/es/README.md) · [Français](docs/i18n/fr/README.md) · [Português (BR)](docs/i18n/pt-BR/README.md) · [Русский](docs/i18n/ru/README.md) · [日本語](docs/i18n/ja/README.md) · [한국어](docs/i18n/ko/README.md) · [简体中文](docs/i18n/zh-CN/README.md) · [العربية](docs/i18n/ar/README.md) · [हिन्दी](docs/i18n/hi/README.md)

<details>
<summary>All 48 languages (Tier 1, Africa, Asia, Balkans)</summary>

- **Tier 1:** **English** · [Deutsch](docs/i18n/de/README.md) · [Español](docs/i18n/es/README.md) · [Français](docs/i18n/fr/README.md) · [Italiano](docs/i18n/it/README.md) · [Português (BR)](docs/i18n/pt-BR/README.md) · [Nederlands](docs/i18n/nl/README.md) · [Русский](docs/i18n/ru/README.md) · [Українська](docs/i18n/uk/README.md) · [日本語](docs/i18n/ja/README.md) · [한국어](docs/i18n/ko/README.md) · [简体中文](docs/i18n/zh-CN/README.md) · [繁體中文](docs/i18n/zh-TW/README.md) · [العربية](docs/i18n/ar/README.md) · [हिन्दी](docs/i18n/hi/README.md) · [Polski](docs/i18n/pl/README.md) · [Türkçe](docs/i18n/tr/README.md) · [Svenska](docs/i18n/sv/README.md) · [Tiếng Việt](docs/i18n/vi/README.md) · [Bahasa Indonesia](docs/i18n/id/README.md)
- **Africa:** [Afrikaans](docs/i18n/af-ZA/README.md) · [አማርኛ](docs/i18n/am-ET/README.md) · [العربية (مصر)](docs/i18n/ar-EG/README.md) · [العربية (المغرب)](docs/i18n/ar-MA/README.md) · [Français (Maroc)](docs/i18n/fr-MA/README.md) · [Français (Sénégal)](docs/i18n/fr-SN/README.md) · [Hausa](docs/i18n/ha-NG/README.md) · [Igbo](docs/i18n/ig-NG/README.md) · [Malagasy](docs/i18n/mg-MG/README.md) · [Kinyarwanda](docs/i18n/rw-RW/README.md) · [Soomaali](docs/i18n/so-SO/README.md) · [Kiswahili](docs/i18n/sw-KE/README.md) · [isiXhosa](docs/i18n/xh-ZA/README.md) · [Yorùbá](docs/i18n/yo-NG/README.md) · [isiZulu](docs/i18n/zu-ZA/README.md)
- **Asia:** [বাংলা](docs/i18n/bn/README.md) · [فارسی](docs/i18n/fa/README.md) · [עברית](docs/i18n/he/README.md) · [मराठी](docs/i18n/mr/README.md) · [தமிழ்](docs/i18n/ta/README.md) · [తెలుగు](docs/i18n/te/README.md) · [ไทย](docs/i18n/th/README.md) · [اردو](docs/i18n/ur/README.md) · [Bahasa Melayu](docs/i18n/ms/README.md) · [Filipino](docs/i18n/fil/README.md)
- **Balkans:** [Bosanski](docs/i18n/bs/README.md) · [Hrvatski](docs/i18n/hr/README.md) · [Српски](docs/i18n/sr/README.md)

</details>
<!-- translations:end -->

# Jenkins Script Library

[![CI](https://github.com/somethingwithproof/jenkins-script-library/actions/workflows/ci.yml/badge.svg?branch=main)](https://github.com/somethingwithproof/jenkins-script-library/actions/workflows/ci.yml)
[![Quality Gate](https://sonarcloud.io/api/project_badges/measure?project=somethingwithproof_jenkins-script-library&metric=alert_status)](https://sonarcloud.io/summary/new_code?id=somethingwithproof_jenkins-script-library)
[![Release](https://img.shields.io/github/v/release/somethingwithproof/jenkins-script-library)](https://github.com/somethingwithproof/jenkins-script-library/releases)
[![License](https://img.shields.io/badge/license-MIT-blue)](./LICENSE)
[![OpenSSF Scorecard](https://api.scorecard.dev/projects/github.com/somethingwithproof/jenkins-script-library/badge)](https://scorecard.dev/viewer/?uri=github.com/somethingwithproof/jenkins-script-library)

**Run Jenkins like a product, not a pile of Script Console snippets.** Audit your controller, record what you built, back up its core configuration, and put spot capacity to work, straight from a `Jenkinsfile`.

`jenkins-script-library` gives Jenkins administrators and platform engineers 18 ready-to-call Pipeline steps and more than 25 console scripts, covering AWS, Azure, Google Cloud, Kubernetes and Oracle Cloud. There is nothing to compile: point a current Jenkins LTS at this repository and start calling steps.

**[Quick start](#quick-start)** · **[All steps](#shared-library-pipeline-steps-vars)** · **[Console scripts](#command-line-and-script-console-entry-points)** · **[Supply chain guide](docs/supply-chain.md)** · **[Changelog](CHANGELOG.md)**

## Ready for 2027

Jenkins [ends Java 21 support in September 2027](https://www.jenkins.io/doc/book/platform-information/support-policy-java/), and [Helm 3 gets no releases after 10 February 2027](https://helm.sh/blog/helm-v3-end-of-life). Get ahead of both:

- **Find outdated Java before it breaks an upgrade.** `auditJavaRuntimes` checks the controller and every connected agent against the Jenkins support policy.
- **Know exactly what your controller runs.** `controllerSbom` writes a CycloneDX inventory of Jenkins core and every plugin, with the security advisories published for those versions.
- **Show where your artifacts came from.** `buildProvenance` hashes archived artifacts on the controller and writes SLSA v1 provenance, ready for you to sign.
- **Move to Helm 4.** `helmDeploy.setup()` installs it on the build agent, and you can still name a 3.x version while you migrate.

## Quick start

1. In **Manage Jenkins > System > Global Trusted Pipeline Libraries**, add a library named `jenkins-script-library` with the Git URL `https://github.com/somethingwithproof/jenkins-script-library.git` and the default version `main`.
2. Run this Pipeline. It gives you a first health report and changes no controller settings.

```groovy
@Library('jenkins-script-library') _

pipeline {
    agent any
    stages {
        stage('Controller health') {
            steps {
                script {
                    def java = auditJavaRuntimes(warnDays: 180)
                    java.runtimes.each { echo "${it.node}: Java ${it.version} is ${it.status}" }

                    def sbom = controllerSbom()
                    echo "${sbom.components} plugins, published advisories: ${sbom.vulnerabilities}"
                    if (!sbom.warningsAvailable) {
                        echo 'No update site data yet, so advisories may be missing'
                    }
                }
            }
        }
    }
}
```

The build archives the full inventory as `jenkins-controller.cdx.json`.

> [!IMPORTANT]
> Use `main` or a commit SHA for now. The `v1.0.0` tag has only 7 of the 18 steps and none of the 2027 features.

## What you can do

| Goal | What you get |
| --- | --- |
| **Lock down the controller** | Security audits, plugin drift checks against a manifest, and vulnerability scans based on Jenkins' own advisories |
| **Recover with confidence** | Backups of core settings, credentials, users, jobs, nodes and plugins, selective restores with a preview, and copies of every file a restore replaces |
| **Cut cloud spend** | Cost estimates, budgets and allocations, plus `provisionSpot` to request interruptible capacity and `withSpotAgent` to run builds only on agents verified as interruptible |
| **Tame job sprawl** | Create jobs from templates, copy, archive, audit and disable them, and find circular dependencies |
| **Speed up pipelines** | Stage timings, bottlenecks, trends and anomalies, and Prometheus output for the timings you record |
| **Ship with Helm** | Lint and deploy charts with validated, shell-escaped arguments. Dry runs hide Secret data in the manifest, but not in Helm hooks (see the limits below) |
| **Bring agents back** | Single-pass health checks that can reconnect offline agents, with no background threads |

Some limits are worth knowing up front:

- **Credentials:** `rotateCredentials` and `ManageCredentials` list the system credentials in the global domain, find those without a recorded use, check them against your own limits and rotate passwords and secret text. A rotation copies the new secret from a second Jenkins credential, so it never appears in a script, and changes nothing until you ask for it. Folder credentials and other domains are left out. Builds can only list credentials unless an administrator [allows more](docs/credentials.md#use-in-pipelines).
- **Costs:** figures are rough estimates from built-in prices for AWS, Azure, Google Cloud and Kubernetes. The optimizer plans changes but does not apply them.
- **Backups:** build history and the global settings of most plugins are not included. A default backup holds the credentials and the keys that decrypt them, so store it like a password. A restore writes to the controller at once unless you ask for a preview (`dryRun: true` or `--dry-run`) or a contents listing (`listContents: true` or `--list-contents`). Builds cannot back up or restore unless an administrator [allows it](vars/README.md#controller-administration).
- **Helm:** pass sensitive values in a values file. `setValues` appear in the build log as part of the command. A dry run prints any Secret defined as a Helm hook in full, so do not dry-run such a chart where others can read the log.

See also [cloud provider support](#cloud-provider-support).

## Tested on a real Jenkins

Jenkins runs shared libraries with its own Groovy 2.4, so code that compiles in a build can still fail on a controller. Every pull request to `main` therefore faces the real thing:

- **A live Jenkins controller on Java 25** in Docker compiles every library source with Jenkins' own Groovy, runs most of the steps and loads every console script, with a Kubernetes cluster and an EC2-compatible API beside it.
- **A restart test** checks that Pipelines keep their results when the controller restarts mid-build.
- **Unit tests on Java 21 and 25**, with coverage and lint limits that fail the build.
- **CodeQL (workflows and Python), dependency and secret scans**, with GitHub Actions pinned to full commit SHAs.

[docs/testing.md](docs/testing.md) shows how to run the suites yourself, and [docs/compatibility.md](docs/compatibility.md) lists what is supported.

## How it fits into Jenkins

- **Pipeline steps** (`vars/`) run inside builds. Build-scoped steps such as `helmDeploy` and `provisionSpot` leave global controller state alone. Steps marked *Trusted controller* below read or change the controller, so load the library as a trusted library.
- **Console scripts** ([admin-scripts/](admin-scripts/README.md) and `src/com/.../scripts/`) handle privileged work from the Script Console.
- **Configuration as code**: register the library with JCasC ([example](examples/jcasc/jenkins.yaml)) and seed multibranch jobs with Job DSL ([example](examples/job-dsl/seed.groovy)).

It is a library, not a plugin: Jenkins only discovers `@Extension` classes inside installed `.hpi` plugins, so global tools, periodic background work and custom pages are out of scope.

## Installation

### 1. Jenkins Global Shared Library

Configure this repository under **Manage Jenkins > System > Global Trusted Pipeline Libraries** (for example, named `jenkins-script-library`, pointing at `https://github.com/somethingwithproof/jenkins-script-library.git` on `main` or a pinned commit SHA; the `v1.0.0` tag has only 7 of the 18 steps). For declarative setup, use [examples/jcasc/jenkins.yaml](examples/jcasc/jenkins.yaml).

Load the library at the top of a `Jenkinsfile`:

```groovy
@Library('jenkins-script-library') _
```

Jenkins loads callable steps and Pipeline Syntax help files from `vars/`, helper scripts from `resources/`, and Groovy classes from `src/com/`.

### 2. Compiled JAR or Release Archive

The release workflow builds and verifies `jenkins-script-library-<version>.zip`, `.tar.gz`, and `.jar` artifacts and attaches them to the GitHub release with checksums and a [provenance attestation](docs/supply-chain.md#verify-a-release-of-this-library). The `v1.0.0` release predates that and has no attached files, so build from a clone. To install the compiled JAR into your local Maven repository from a clone:

```bash
./gradlew publishToMavenLocal
```

Then declare the dependency in Gradle:

```groovy
dependencies {
    implementation 'com.github.thomasvincent:jenkins-script-library:1.0.0'
}
```

### 3. Controller-Side Admin Scripts

Run thin administrative scripts from [admin-scripts/](admin-scripts/) (`backup-controller.groovy`, `audit-security.groovy`, `cleanup-jobs.groovy`, `optimize-agents.groovy`) or CLI scripts in `src/com/github/thomasvincent/jenkinsscripts/scripts/` in the Script Console. See [how to load the library there](#command-line-and-script-console-entry-points).

## Shared Library Pipeline Steps (`vars/`)

Every `vars/<step>.groovy` file has a matching `vars/<step>.txt` help file rendered automatically in Jenkins' Pipeline Syntax Global Variables Reference. Steps that access Jenkins controller APIs confine controller objects inside `@NonCPS` helper methods so only plain serializable `Map`, `List`, or `String` values cross Pipeline CPS suspension boundaries. Boolean parameters preserve explicit `false` values (for example `archive: false`, `atomic: false`, `wait: false`, `compress: false`, `dryRun: false`, `includeRecommendations: false`, and `includeUsage: false`).

| Step | Scope | Purpose | Key entry points / parameters |
| --- | --- | --- | --- |
| `helmDeploy` | Build agent | Lint, install Helm, and run shell-escaped `helm upgrade --install` | `release`, `chart`, `namespace`, `valuesFiles`, `setValues`, `atomic`, `wait`, `timeout`, `dryRun`, `lint`, `version`, `toolName`; `.setup()`, `.lint()` |
| `generatePipeline` | Build agent | Render a Jenkinsfile from a workspace template file or template string | `template`, `parameters`, `destination` |
| `pipelineDSL` | Build agent | Generate Declarative Pipeline source via Groovy DSL | Closure builder or `.simpleCIPipeline(Map)`, `.javaPipeline()`, `.mavenPipeline()`, `.nodePipeline()`, `.pythonPipeline()`, `.goPipeline()`, `.multiBranchPipeline(Map)` |
| `exportPrometheusMetrics` | Build-scoped | Record build/stage timings per build instance and render Prometheus text format | `call(namespace:, subsystem:, histogramBuckets:)`, `.recordBuild(...)`, `.recordStage(...)`, `.summary()`, `.reset()` |
| `provisionSpot` | Build agent | Preview or submit a single interruptible VM or Kubernetes Pod request | `provider`, `apply` (default `false`), plus provider-specific inputs |
| `withSpotAgent` | Trusted controller + agent | Run a closure on an existing agent with verified spot capacity | `provider`, `label` (default `'spot'`), `pool` (required for `kubernetes`), `maxAttempts` (default `1`) |
| `analyzePipelineMetrics` | Trusted controller | Collect build and stage metrics, anomalies, and recommendations | `jobName` (defaults to `env.JOB_NAME`), `historyLimit` (default `100`), `includeRecommendations` (default `true`) |
| `auditJavaRuntimes` | Trusted controller | Compare controller and agent Java versions with the Jenkins support policy | `warnDays` (default `365`), `asOf`; returns `runtimes`, `counts`, `actionRequired` |
| `auditPlugins` | Trusted controller | Inspect installed plugins and compare against a manifest | `expected` (manifest text; returns `drift`, `missing`, `extra`, `mismatched`) |
| `auditSecurity` | Trusted controller | Audit controller security settings and optionally archive HTML report | `archive` (default `true`), `failOnCritical`, `emailReport` |
| `buildProvenance` | Trusted controller + agent workspace | Write unsigned SLSA v1 provenance for artifacts the build has archived | `includes`, `excludes`, `file`, `archive` (default `true`), `sourceUri`, `sourceCommit` |
| `backupJenkinsConfig` | Trusted controller | Create controller backups and preview or apply selective restores, after an administrator [opts in](vars/README.md#controller-administration) | `destination` or `destinationDir`, `includeJobs`, `includePlugins`, `includeNodes`, `compress`, `archive`; `.restore(backupFile:, files:, dryRun:, listContents:)` |
| `cloudInventory` | Trusted controller | List configured clouds and their cloud agents, with online state | No parameters; returns `[clouds: [...], agents: [...]]` |
| `controllerSbom` | Trusted controller + agent workspace | Write a CycloneDX SBOM of core and plugins with published advisories | `file`, `archive` (default `true`), `specVersion` (default `'1.7'`); returns `components`, `vulnerabilities`, `warningsAvailable` |
| `disableJobs` | Trusted controller | Disable a job, regex-matched jobs, or jobs in a folder | `jobName`, `pattern`, `folderPath`, `dryRun`, `recursive` |
| `optimizeCloudCosts` | Trusted controller | Estimate agent costs, check budgets, allocate costs, and plan actions | `action` (`analyze`, `optimize`, `allocate`, `budget`) or `.analyze()`, `.optimize(dryRun:)`, `.getAllocations()`, `.checkBudgets(Map)`, `.generateReport()` |
| `rotateCredentials` | Trusted controller | List global-domain system credentials. After an administrator [opts in](docs/credentials.md#use-in-pipelines): find unused ones, check them against your limits and rotate them | `.analyze()`, `.findUnused(days:)`, `.checkPolicy(maxAgeDays:, maxUnusedDays:)`, `.rotate(id:, from:, dryRun:)` |
| `selfHealingAgents` | Trusted controller | Run a single-pass offline-agent health check and recovery cycle | `call(config)`, `.healthCheck(config)`, `.statistics(config)`, `.agentStatuses(config)` |

### Pipeline Examples

```groovy
@Library('jenkins-script-library') _

pipeline {
    agent any
    stages {
        stage('Metrics and Security') {
            steps {
                script {
                    def metrics = analyzePipelineMetrics(
                        jobName: env.JOB_NAME,
                        historyLimit: 50,
                        includeRecommendations: false
                    )
                    echo "Success rate: ${metrics.summary.successRate}%"

                    def audit = auditSecurity(archive: false, failOnCritical: true)
                    echo "Critical findings: ${audit.summary.critical}"
                }
            }
        }

        stage('Helm, Prometheus, and Single-Pass Agent Check') {
            steps {
                script {
                    def deployment = helmDeploy(
                        release: 'sample-service',
                        chart: './charts/sample-service',
                        namespace: 'staging',
                        lint: true,
                        dryRun: true
                    )
                    echo "Helm status: ${deployment.status}"

                    exportPrometheusMetrics.recordBuild(env.JOB_NAME, 'SUCCESS', 12345L)
                    String promText = exportPrometheusMetrics(namespace: 'jenkins', subsystem: 'pipeline')
                    echo "Exported ${promText.readLines().size()} Prometheus lines"

                    def health = selfHealingAgents(enableAutoReconnect: true, enableAutoRestart: false)
                    echo "Inspected ${health.agentStatuses.size()} agents (${health.totalAttempts} recovery attempts)"
                }
            }
        }
    }
}
```

Generating a pipeline from a template or Groovy DSL:

```groovy
generatePipeline(
    template: 'templates/basic-pipeline.jenkinsfile',
    parameters: [project: 'my-app'],
    destination: 'Jenkinsfile'
)

String generated = pipelineDSL.simpleCIPipeline([
    language: 'java',
    deploy: true,
    deployCommand: './deploy.sh'
])
```

### Cloud Inventory, Cost Estimates, and Spot Capacity

A trusted Pipeline can call `cloudInventory()` to list configured clouds and their agents. Each agent reports its provider, configured cloud name, Jenkins node ID, and online state. Static agents and agents whose configured cloud no longer exists are omitted. Multiple configurations of the same provider remain distinct. Controllers with the optional Google Compute Engine plugin also report GCE agents and configured instance templates.

`optimizeCloudCosts.optimize(dryRun: true)` returns planned actions and estimated savings. Setting `dryRun: false` reports a per-action status; the bundled cost providers currently report unsupported operations for direct mutation and record action counts in the build description. Estimated savings are projections based on built-in prices.

To request interruptible capacity, call `provisionSpot` from a Unix agent with Python 3.9+ and the relevant authenticated cloud CLI. It supports EC2 Spot, Azure Spot VMs, Google Spot VMs, OCI preemptible instances, and Kubernetes Pods on managed interruptible pools (`eks`, `aks`, `gke`, `oke`, `doks`). Preview (`apply: false`) is the default. To run a build on existing agents, call `withSpotAgent` outside a `node` block; it verifies the allocated worker's interruptible capacity before invoking the body. See [provisioning inputs](vars/README.md#spot-capacity) and [existing-agent scheduling](vars/README.md#schedule-a-build-on-existing-spot-agents).

### Controller Operations from a Trusted Pipeline

```groovy
def inventory = auditPlugins(expected: readFile('config/plugins.txt'))
if (inventory.drift) {
    error "Plugin drift: missing=${inventory.missing}, extra=${inventory.extra}, mismatched=${inventory.mismatched}"
}

String backupPath = backupJenkinsConfig(
    destinationDir: '/var/backups/jenkins',
    includeJobs: true,
    includePlugins: true,
    includeNodes: true,
    compress: true,
    archive: false
)

def entries = backupJenkinsConfig.restore(
    backupFile: backupPath,
    files: ['jobs/team/'],
    dryRun: true
)
echo "Selected ${entries.size()} entries"
```

`auditPlugins()` returns a read-only inventory. `config/plugins.txt` stands for a manifest in your own repository. The expected manifest accepts plugin IDs, `id:latest`, and `id:version`. The controller-side `AuditPlugins.groovy` script accepts `--expected` and `--format json` and exits non-zero when drift is found.

For Pipeline backups, `destination` selects the exact output file or directory and `destinationDir` selects the parent directory for generated names (default: `JENKINS_HOME/backups`). Originals of files overwritten during a non-dry-run restore are saved under a private recovery directory in `JENKINS_HOME`; reloading restored configuration is a separate administrator action. See [backup options and artifact access](vars/README.md#controller-administration).

## Command-Line and Script Console Entry Points

The scripts directly under `src/com/github/thomasvincent/jenkinsscripts/scripts/` support `--help` (or `-h`) to print usage. Run them in the Script Console, from a copy of this repository on the controller. There, `groovy AuditPlugins.groovy --format json` from the examples below becomes:

```groovy
def library = '/path/on/controller/jenkins-script-library/src'
def loader = new GroovyClassLoader(getClass().classLoader)
loader.addClasspath(library)
new GroovyShell(loader, binding)
    .run(new File("${library}/com/github/thomasvincent/jenkinsscripts/scripts/AuditPlugins.groovy"), ['--format', 'json'])
```

The `groovy =` command of the Jenkins CLI works only for scripts without options, because it rejects arguments that start with a dash.

### Job Management

```bash
# Clean up to 50 builds and reset the build number to 1
groovy CleanBuildHistory.groovy --limit 50 --reset my-jenkins-job

# Disable a specific job or all buildable jobs
groovy DisableJobs.groovy my-jenkins-job
groovy DisableJobs.groovy --all

# Preview disabling jobs matching a regex pattern
groovy DisableJobTriggers.groovy --pattern "test-.*" --dry-run

# Copy a job with a dry run
groovy CopyJob.groovy -s Folder/source-job -n new-job --dryRun

# Create a job from an existing template job with parameters
groovy CreateJobFromTemplate.groovy \
  --template-job template-job \
  --job new-job \
  --param PROJECT_NAME=frontend \
  --param GIT_URL=https://github.com/myorg/frontend.git

# Or batch-create jobs from a JSON definition file
groovy CreateJobFromTemplate.groovy --template-job template-job --jobs-file jobs.json

# Archive a job with metadata
groovy ArchiveJobs.groovy --job old-job --reason "Retired" --archive-dir /var/jenkins_archives

# Analyze job health and pipeline performance
groovy AnalyzeJobHealth.groovy --job my-jenkins-job
groovy AnalyzePipelinePerformance.groovy --job my-pipeline-job --builds 10
groovy AnalyzePipelineMetrics.groovy my-pipeline-job 50 summary

# Audit job configurations matching a job-name pattern as JSON
groovy AuditJobConfigurations.groovy --pattern "deploy.*" --json --output audit-report.json

# Detect circular dependencies or export a Graphviz DOT diagram
groovy ManageJobDependencies.groovy --circular
groovy ManageJobDependencies.groovy --diagram --output dependencies.dot

# Inventory job parameters across jobs
groovy ManageJobParameters.groovy --inventory --json
```

**Job migration note:** `MigrateJobs.groovy` stops with an `AbortException` without modifying jobs because a remote URL cannot supply the second in-process `Jenkins` controller object required by `JobMigrator`.

### Node and Cloud Management

```bash
# List static/agent nodes or start offline nodes
groovy ListSlaveNodes.groovy --all
groovy ListSlaveNodes.groovy --json my-slave-node
groovy StartOfflineSlaveNodes.groovy --all
groovy StartOfflineSlaveNodes.groovy my-slave-node

# List cloud nodes by provider or summary statistics
groovy ListCloudNodes.groovy --aws
groovy ListCloudNodes.groovy --kubernetes --json
groovy ListCloudNodes.groovy --stats

# AWS EC2 agents
groovy ManageEC2Agents.groovy --list
groovy ManageEC2Agents.groovy --provision "my-ec2-template"
groovy ManageEC2Agents.groovy --terminate i-1234567890abcdef0

# Azure VM agents
groovy ManageAzureVMAgents.groovy --list
groovy ManageAzureVMAgents.groovy --provision "my-azure-template"
groovy ManageAzureVMAgents.groovy --cleanup azure-agent-01

# Kubernetes pod agents
groovy ManageKubernetesAgents.groovy --list
groovy ManageKubernetesAgents.groovy --provision "my-k8s-template"
groovy ManageKubernetesAgents.groovy --terminate jenkins-agent-xyz123

# List Helm versions in the controller tools directory
groovy ManageHelmInstallation.groovy --list
```

### Security, Credentials, Backup, and Scheduling

```bash
# Audit Jenkins security settings and export HTML
groovy AuditJenkinsSecurity.groovy --format html --output security-report.html
groovy AuditJenkinsSecurity.groovy --categories authentication,csrf,agents

# List Java versions that Jenkins no longer supports, or will not in 180 days
groovy AuditJavaRuntimes.groovy --warn-days 180

# Print a CycloneDX SBOM of the controller
groovy GenerateControllerSbom.groovy

# Compare installed plugins against a manifest
groovy AuditPlugins.groovy --expected config/plugins.txt --format json

# Scan specific security areas at a minimum severity threshold
groovy SecurityVulnerabilityScan.groovy --areas plugins,credentials,scripts --severity critical --detailed

# List, check and rotate global-domain system credentials. The output goes to the controller log
groovy ManageCredentials.groovy analyze --format text
groovy ManageCredentials.groovy unused --days 60
groovy ManageCredentials.groovy policy --max-age 180 --max-unused 90
groovy ManageCredentials.groovy rotate --id deploy --from deploy-next   # preview; add --apply to rotate

# Back up Jenkins configuration and retain the 5 newest archives
groovy BackupJenkinsConfig.groovy --destination /var/backups/jenkins --keep 5

# Inspect or preview a selective restore from a ZIP or directory backup
groovy BackupJenkinsConfig.groovy --restore /var/backups/jenkins/snapshot.zip --list-contents
groovy BackupJenkinsConfig.groovy --restore /var/backups/jenkins/snapshot.zip --files config.xml,jobs/team/ --dry-run

# Analyze or dry-run cloud agent scaling and cost optimization
groovy OptimizeAgentResources.groovy --analyze --json
groovy OptimizeAgentResources.groovy --scale --provider aws --min 2 --max 10 --dry-run
groovy OptimizeCloudCosts.groovy analyze --include-allocations
groovy OptimizeCloudCosts.groovy optimize --dry-run

# Analyze build queue load and print recommendations
groovy OptimizeJobScheduling.groovy --analyze
groovy OptimizeJobScheduling.groovy --recommendations

# Run at most 2 builds of a job at once, see docs/throttles.md
groovy OptimizeJobScheduling.groovy --throttle-job team/deploy --max 2
```

## Programmatic Groovy API

The packaged classes under `src/com/github/thomasvincent/jenkinsscripts/` can be imported directly in Jenkins Script Console scripts, init hooks, or custom Groovy tooling.

`JenkinsConfigBackup`, `JobTemplate`, `JobArchivalManager`, `JobMigrator`, `JobConfigAuditor` and `JobParameterManager.renameParameter()` use controller files or whole job configurations, so they need an administrator. Code that runs as SYSTEM, such as a build or an init hook, needs the [opt-in](vars/README.md#controller-administration).

### Jobs and Dependencies

```groovy
import com.github.thomasvincent.jenkinsscripts.jobs.JobCleaner
import com.github.thomasvincent.jenkinsscripts.jobs.JobDependencyManager
import com.github.thomasvincent.jenkinsscripts.jobs.JobTemplate
import jenkins.model.Jenkins

def jenkins = Jenkins.get()

// Clean up to 100 builds (25-job folder recursion cap) and reset build number to 1
def cleaner = new JobCleaner(jenkins, 'my-job', true, 25, 100)
cleaner.clean()

// Create a job from an existing template job (templateXml = null loads from templateJobName)
def template = new JobTemplate(
    jenkins,
    null,
    'template-job',
    [
        PROJECT_NAME: 'frontend-app',
        GIT_URL: 'https://github.com/myorg/frontend-app.git'
    ]
)
template.applyTemplate('new-job')

// Inspect job dependencies and detect cycles
def depManager = new JobDependencyManager(jenkins)
List<List<String>> cycles = depManager.findCircularDependencies()
List<String> orphaned = depManager.findOrphanedJobs()
```

### Cloud Agents and Inventory

```groovy
import com.github.thomasvincent.jenkinsscripts.cloud.AWSNodeManager
import com.github.thomasvincent.jenkinsscripts.cloud.AzureNodeManager
import com.github.thomasvincent.jenkinsscripts.cloud.CloudInventory
import com.github.thomasvincent.jenkinsscripts.cloud.KubernetesNodeManager
import com.github.thomasvincent.jenkinsscripts.cloud.OracleCloudNodeManager
import jenkins.model.Jenkins

def jenkins = Jenkins.get()

// Inventory all configured clouds and active cloud agents
Map inventory = new CloudInventory().inspect(jenkins)

// AWS EC2
def awsManager = new AWSNodeManager(jenkins)
def ec2Templates = awsManager.getEC2Templates()
def ec2Nodes = awsManager.getEC2Nodes()
awsManager.provisionNewInstance('my-ec2-template')

// Azure VMs
def azureManager = new AzureNodeManager(jenkins)
def azureNodes = azureManager.getAzureNodesInfo()
azureManager.provisionNewVM('my-azure-template')

// Kubernetes pods
def k8sManager = new KubernetesNodeManager(jenkins)
def k8sNodes = k8sManager.getKubernetesNodes()
k8sManager.provisionNewPod('my-k8s-template')

// Oracle Cloud Infrastructure
def ociManager = new OracleCloudNodeManager(jenkins)
def ociNodes = ociManager.getOracleCloudNodes()
def ociTemplates = ociManager.getOracleCloudTemplates()
ociManager.provisionNewInstance('my-oci-template')
```

### Backups, Cost Analysis, Monitoring, Recovery, and Error Handling

```groovy
import com.github.thomasvincent.jenkinsscripts.config.JenkinsConfigBackup
import com.github.thomasvincent.jenkinsscripts.cost.CloudCostOptimizer
import com.github.thomasvincent.jenkinsscripts.healing.SelfHealingAgentManager
import com.github.thomasvincent.jenkinsscripts.monitoring.PrometheusMetricsExporter
import com.github.thomasvincent.jenkinsscripts.util.ErrorHandler
import java.util.logging.Logger
import jenkins.model.Jenkins

def jenkins = Jenkins.get()
def logger = Logger.getLogger('jenkins-ops')

// Controller backup and dry-run restore preview
def backup = new JenkinsConfigBackup(jenkins)
String archivePath = backup.performBackup('/var/backups/jenkins', true, true, true, true, true)
Map preview = backup.restore(archivePath, [files: ['config.xml'], dryRun: true])

// Cost analysis and optimization planning
def costOptimizer = new CloudCostOptimizer(jenkins)
Map costReport = costOptimizer.analyzeCosts()
Map plan = costOptimizer.optimizeResources(true)

// Self-healing agent manager
def healer = new SelfHealingAgentManager([maxRetryAttempts: 5, healthCheckIntervalMs: 120000], jenkins)
healer.start()
Map healingStats = healer.getStatistics()
healer.stop()

// Prometheus metrics export
def exporter = new PrometheusMetricsExporter('jenkins', 'pipeline', 10)
exporter.recordBuildCompletion('my-job', 'SUCCESS', 12345L)
String metricsText = exporter.exportMetrics()

// Static error handling helper (an instance-based ErrorHandler also exists in ...jenkinsscripts.utils)
def safeResult = ErrorHandler.withErrorHandling('load job count', {
    jenkins.getAllItems().size()
}, logger, 0)
```

## Cloud Provider Support

| Provider | `CloudInventory` | `CloudNodesManager` subclass | `provisionSpot` | `withSpotAgent` |
| --- | --- | --- | --- | --- |
| AWS (EC2) | Available | `AWSNodeManager` | Available (EC2 Spot) | Available (IMDSv2) |
| Azure (VMs) | Available | `AzureNodeManager` | Available (Spot VMs) | Available (IMDS) |
| Kubernetes | Available | `KubernetesNodeManager` | Available (`eks`, `aks`, `gke`, `oke`, `doks`) | Available (Pod UID + worker label) |
| Oracle Cloud (OCI) | Available | `OracleCloudNodeManager` | Available (preemptible instances) | Available (OCI metadata + CLI) |
| Google Cloud (GCP) | Available (optional GCE plugin) | Planned | Available (GCE Spot VMs) | Available (GCE metadata) |

Planned work not yet implemented:

- Dedicated GCP `CloudNodesManager` subclass for GCE node lifecycle management outside `provisionSpot`.
- AWS ECS/Fargate container-agent management.
- Direct cloud-provider mutation backends for `CloudCostOptimizer.optimizeResources(false)`.
- Rotation of SSH keys and certificates, and of credentials in folders.

## Development, Testing, and Releases

### Requirements

- **Java 21** (CI baseline; the unit tests also run on **Java 25** in Docker)
- **Gradle** (use the bundled `./gradlew`)
- **Jenkins LTS**: one release, `jenkinsLtsVersion` in [build.gradle](build.gradle), used for compilation, the controller tests, and the Docker images
- **Docker** (only for `liveTest` and the Docker test images)
- **Python 3.9+** (required for `testSpotRequests`, `verifyRelease`, and `provisionSpot` / `withSpotAgent` execution)

### Gradle Commands

```bash
# Clean, compile all Groovy source files, run the Spock + JenkinsPipelineUnit tests, run CodeNarc,
# and enforce the JaCoCo coverage gate (minimum 27% line and 22% branch coverage)
./gradlew clean check

# Compile and assemble JAR + ZIP/TAR.GZ distributions without running tests
./gradlew build -x test

# Run Spock and JenkinsPipelineUnit tests only
./gradlew test

# Run Python spot tests and Jenkins controller acceptance tests
./gradlew integrationTest

# Compile every class, load every script and run most steps on a real Jenkins controller in Docker (needs Docker)
./gradlew liveTest

# Run CodeNarc (HTML reports under build/reports/codenarc/)
./gradlew codenarcMain codenarcTest

# Assemble and verify versioned release distributions (.zip, .tar.gz) and JAR
./gradlew verifyRelease -PreleaseTag=v1.0.0
```

CodeNarc fails the build on any priority 1 violation and when the library code has more violations than the limits in [build.gradle](build.gradle). The coverage gate also fails `check`; the minimums are in [JacocoConventionPlugin.groovy](build-logic/src/main/groovy/com/github/thomasvincent/gradle/JacocoConventionPlugin.groovy). The OWASP dependency scan runs in CI (`./gradlew dependencyCheckAnalyze`, Java 21) with OWASP's daily copy of the NVD, or NIST's feeds if that is not available, with suppressions in [config/dependency-check-suppressions.xml](config/dependency-check-suppressions.xml).

### Docker Testing and Local Jenkins Environment

Run the Gradle unit test suite inside pinned JDK containers using [docker-compose.test.yml](docker-compose.test.yml):

- `java25`: `eclipse-temurin:25-jdk`
- `java21`: `eclipse-temurin:21-jdk`

Both build from [Dockerfile.test](Dockerfile.test) and run the project's `./gradlew`. `./test-java-compatibility.sh` runs both services in turn. See [docs/testing.md](docs/testing.md).

```bash
docker compose -f docker-compose.test.yml run --rm java25
docker compose -f docker-compose.test.yml run --rm java21
```

[docker-compose.yml](docker-compose.yml) runs a local Jenkins controller. From a clone:

```bash
docker compose up -d --build
```

The first build downloads the base image and plugins. When the controller has started, open `http://localhost:8080/jenkins/`. The agent port is `50000`.

The controller has no login, so both ports are published on `127.0.0.1` only. Do not expose it to a network.

The image holds a copy of this repository in `/var/jenkins_library`, but the controller does not register it as a shared library (see [Installation](#installation)). Run `docker compose up -d --build` again to copy in your changes. `docker compose down` stops the controller and keeps its data; `docker compose down -v` deletes the data.

### Keeping Dependencies Current

[Dependabot](.github/dependabot.yml) updates GitHub Actions, Gradle (`/` and `/build-logic`), Docker (`/` and `/src/live-test`), Docker Compose, and pre-commit. It does not take major `eclipse-temurin` bumps, so Java moves to a new LTS by hand. Dependabot cannot read the pinned Jenkins plugin manifests, `config/controller-test-plugins.txt` and `src/live-test/plugins.txt`. The weekly [update-jenkins-plugins.yml](.github/workflows/update-jenkins-plugins.yml) workflow runs [scripts/update_jenkins_plugins.py](scripts/update_jenkins_plugins.py) against the Jenkins update center and opens one pull request with the new versions.

## Project structure

<details>
<summary>Show the directory tree</summary>

```text
jenkins-script-library/
├── vars/                                 # Pipeline shared library steps (<step>.groovy + <step>.txt help file) and vars/README.md
├── resources/
│   └── com/github/thomasvincent/jenkinsscripts/cloud/
│                                         # Python helpers and pool metadata for spot capacity
├── admin-scripts/                        # Thin Script Console / jenkins-cli controller admin scripts and README
├── src/
│   ├── com/github/thomasvincent/jenkinsscripts/
│   │   ├── analytics/                    # Pipeline metrics collection and anomaly detection
│   │   ├── cloud/                        # AWS, Azure, Kubernetes, OCI managers and CloudInventory
│   │   ├── config/                       # Controller backup, selective restore, and PluginInventory
│   │   ├── cost/                         # Cloud cost estimation, allocation, and budgets (CostReport helper)
│   │   ├── credentials/                  # Inventory, checks and rotation of global system credentials
│   │   ├── dsl/                          # Groovy Pipeline DSL builder
│   │   ├── groovydoc/                    # Package-level GroovyDoc summary
│   │   ├── healing/                      # Single-pass and scheduled offline-agent recovery manager (AgentResourceThresholds helper)
│   │   ├── helm/                         # Build-scoped Helm CLI helper
│   │   ├── jobs/                         # Cleaning, disabling, templating, auditing, dependencies, scheduling
│   │   ├── monitoring/                   # Prometheus metrics exporter
│   │   ├── nodes/                        # Node inspection, Java runtime audit, and offline launcher utilities
│   │   ├── pipeline/                     # Template-based Jenkinsfile generator
│   │   ├── scripts/                      # CLI / Script Console entry points (top-level files only)
│   │   │   └── securityscan/             # SecurityComplianceReports and SecurityScanFormatter helpers for SecurityVulnerabilityScan
│   │   ├── security/                     # Security configuration auditor and update-site advisories
│   │   ├── supplychain/                  # Controller SBOM and build provenance
│   │   ├── util/                         # Static ErrorHandler, validation, string, and compatibility utilities
│   │   └── utils/                        # Instance-based ErrorHandler with java.util.logging.Logger
│   ├── test/
│   │   ├── groovy/                       # Spock and JenkinsPipelineUnit test specs
│   │   └── python/                       # Unittest suite for spot provisioning and verification
│   ├── controller-test/                  # Jenkins controller acceptance tests (jenkins-test-harness)
│   └── live-test/                        # Live suite: Testcontainers specs, console checks, and the controller image and plugin list
├── docs/                                 # Guides: scripts, supply chain, testing, compatibility, upgrading, troubleshooting
├── templates/                            # Reusable Jenkinsfile templates
├── examples/
│   ├── Jenkinsfile                       # Build-scoped Declarative Pipeline using @Library steps
│   ├── advanced-pipeline.jenkinsfile     # Scheduled operations pipeline example
│   ├── jcasc/jenkins.yaml                # Declarative JCasC Global Trusted Pipeline Library config
│   └── job-dsl/seed.groovy               # Declarative Job DSL multibranch pipeline seed
├── config/                               # CodeNarc rules, the controller-test plugin manifest, and dependency-check suppressions
├── scripts/                              # Repository maintenance, release verification, and plugin update scripts
├── build-logic/                          # Included build with the Gradle convention plugins (JaCoCo gate, dependency scan)
├── .github/workflows/                    # ci.yml, security-scan.yml, update-jenkins-plugins.yml, dependabot-auto-merge.yml, release, CodeQL, Scorecard, Docker
├── build.gradle                          # Gradle build, test, CodeNarc, and distribution config
├── docker-compose.test.yml               # Java 21 and Java 25 Docker test services
├── Dockerfile                            # Local controller image (Java 25)
├── Dockerfile.test                       # Unit test image, built once per Java version
├── docker-compose.yml                    # Local Jenkins controller setup
├── VERSION                               # Library version
├── LICENSE                               # MIT License
└── SECURITY.md                           # Security reporting policy
```

</details>

## Contributing

Have a Script Console snippet you keep pasting? Turn it into a step for everyone. Read [CONTRIBUTING.md](CONTRIBUTING.md) before opening a pull request, and sign off commits with `git commit -s` for DCO verification. CONTRIBUTING.md also lists the Groovy and Pipeline rules for library code, some of which the live suite enforces.

## Security

Report security vulnerabilities privately following [SECURITY.md](SECURITY.md). Do not open public issues for unpatched security flaws.

## License

This project is licensed under the MIT License. See [LICENSE](LICENSE) for details.
