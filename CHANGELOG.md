# Changelog

The format follows [Keep a Changelog](https://keepachangelog.com/en/1.1.0/), and versions follow [Semantic Versioning](https://semver.org/). See [docs/upgrading.md](docs/upgrading.md) for changes that need action.

## Unreleased

### Added

- `auditJavaRuntimes` step and `AuditJavaRuntimes` script: compare controller and agent Java versions with the Jenkins support policy.
- `controllerSbom` step and `GenerateControllerSbom` script: CycloneDX bill of materials for the controller, with published security warnings.
- `buildProvenance` step: SLSA v1 provenance for archived artifacts.
- `rotateCredentials` and `ManageCredentials` find credentials without a recorded use, check credentials against your own limits, and rotate passwords and secret text from a second credential. Builds that run as SYSTEM can only list credentials unless an administrator opts in.
- `JobScheduler` and `OptimizeJobScheduling` enforce their limits on jobs and labels, for Pipeline builds too, until Jenkins restarts. `--remove-all-throttles` ends every limit. See [docs/throttles.md](docs/throttles.md).
- Checksums and signed provenance for release files.
- CodeQL analysis of the workflows and Python helpers.

### Changed

- The controller and live-test images run Java 25. Java 21 is still tested.
- Helm 4 is the default Helm version. Dry runs pass `--dry-run=client`.
- `SecurityVulnerabilityScan` reports advisories from the Jenkins update sites and judges Java versions by the Jenkins support policy.
- CodeNarc fails the build on new violations in the library code.
- `backupJenkinsConfig`, `JenkinsConfigBackup`, `JobTemplate`, `JobArchivalManager`, `JobMigrator` and other code that reads or writes controller files or whole job configurations need an administrator, and work in builds only after an administrator opts in. See [docs/upgrading.md](docs/upgrading.md).
- Guides moved to `docs/`.
- `checkCompliance` and the `compliance` command are replaced by `checkPolicy` and `policy`, which give no SOX, HIPAA or PCI-DSS verdict.

### Fixed

- `rotateCredentials` no longer reports credentials as not due for rotation without knowing their age, lists credentials in use as unused, or gives compliance results without evidence.
- Listing credentials with `rotateCredentials` or `ManageCredentials` needs the Credentials/View permission.
- `OptimizeJobScheduling --auto-optimize` and its suggestions count Pipeline builds.
- Four console scripts no longer stop the Jenkins controller when their arguments are wrong.

### Removed

- `CredentialComplianceReport`, `RotationPolicy` and `SecureCredentialGenerator`, which only served credential features that never worked.
- The advice to enable the Java Security Manager, which Java 24 permanently disabled.
- Test sources, Compose services, scripts, Gradle plugins and documents that nothing used.
