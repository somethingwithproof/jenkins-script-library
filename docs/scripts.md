# Console scripts

The files directly under `src/com/github/thomasvincent/jenkinsscripts/scripts/` are entry points for the Script Console. Every script prints its options with `--help`. The [README](../README.md#command-line-and-script-console-entry-points) shows how to load the library there and pass options, with examples. The `groovy =` command of the Jenkins CLI rejects options that start with a dash.

## Jobs and builds

| Script | Purpose |
| --- | --- |
| `AnalyzeJobHealth` | Report job stability and find unstable jobs |
| `AnalyzePipelineMetrics` | Report stage timings, anomalies and trends for one Pipeline |
| `AnalyzePipelinePerformance` | Find slow stages across one or more Pipelines |
| `ArchiveJobs` | Archive inactive jobs with metadata |
| `AuditJobConfigurations` | Check job configurations against security and compliance rules |
| `CleanBuildHistory` | Delete old builds and optionally reset the build number |
| `CopyJob` | Copy a job |
| `CreateJobFromTemplate` | Create or update jobs from a template job |
| `DisableJobs` | Disable one job or all buildable jobs |
| `DisableJobTriggers` | Disable jobs that match a pattern |
| `ManageJobDependencies` | Inspect and change upstream and downstream links, and find cycles |
| `ManageJobParameters` | Inventory and standardize job parameters |
| `MigrateJobs` | Stops before changing jobs. Code that holds two in-process controller objects can use the `JobMigrator` class |
| `OptimizeJobScheduling` | Analyze the queue, suggest limits and set them for jobs or labels. See [throttles.md](throttles.md) |

## Agents and clouds

| Script | Purpose |
| --- | --- |
| `AuditJavaRuntimes` | Compare controller and agent Java versions with the Jenkins support policy. Fails when one is unsupported |
| `ListCloudNodes` | List cloud agents by provider |
| `ListSlaveNodes` | List agents and their state |
| `ManageAzureVMAgents` | List, provision and clean up Azure VM agents |
| `ManageEC2Agents` | List, provision and terminate EC2 agents |
| `ManageHelmInstallation` | List the Helm versions in the controller tools directory. Pipelines install Helm with `helmDeploy.setup` |
| `ManageKubernetesAgents` | List, provision and terminate Kubernetes agents |
| `OptimizeAgentResources` | Analyze agent use and plan scaling |
| `OptimizeCloudCosts` | Estimate agent costs, allocations and budgets |
| `StartOfflineSlaveNodes` | Start offline agents |

## Security and configuration

| Script | Purpose |
| --- | --- |
| `AuditJenkinsSecurity` | Audit controller security settings |
| `AuditPlugins` | List plugins and compare them with a manifest. `--expected` needs administrator permission. Fails on drift |
| `BackupJenkinsConfig` | Back up the controller, and preview or apply a selective restore |
| `GenerateControllerSbom` | Print a CycloneDX bill of materials for the controller |
| `ManageCredentials` | List, check and rotate global-domain system credentials. See [credentials.md](credentials.md) |
| `SecurityVulnerabilityScan` | Scan plugins, the JVM, credentials, scripts and configuration for security problems |

To preview a restore, run `BackupJenkinsConfig` with `--restore ARCHIVE --list-contents` or `--restore ARCHIVE --files config.xml --dry-run`. Omit the preview flag to apply the selection. The command keeps the originals in the recovery directory that it prints.
