# Supply chain: inventory, provenance and runtime support

Three steps produce evidence about a Jenkins controller and what it builds. Each needs a trusted shared library.

## Java runtime audit

Jenkins publishes one Java support policy for controllers and agents. Java 17 support ended in March 2026, Java 21 support ends in September 2027 and Java 25 support ends in September 2029, according to the [policy](https://www.jenkins.io/doc/book/platform-information/support-policy-java/).

```groovy
def report = auditJavaRuntimes(warnDays: 180)
report.runtimes.each { echo "${it.node}: Java ${it.version} is ${it.status}, support ends ${it.supportEnds}" }
if (report.counts.unsupported) {
    error "${report.counts.unsupported} Java runtimes are no longer supported"
}
```

| Status | Meaning |
| --- | --- |
| `supported` | Support continues for longer than `warnDays` (default 365) |
| `expiring` | Support ends within `warnDays` |
| `unsupported` | Support has ended, or the release is older than every supported one |
| `untested` | A release newer than Java 21 that the policy does not list, such as Java 24 or 26. It does not make the script fail |
| `unknown` | The agent is offline or disconnected during the audit |

The dates are in `JavaRuntimeAudit.SUPPORT_ENDS`. Update them when the policy changes. The audit reads the Java version that runs the agent process, not the JDKs that builds use.

## Controller SBOM

`controllerSbom()` writes a [CycloneDX](https://cyclonedx.org/) JSON document with Jenkins core, every installed plugin, their dependencies and licenses, and the security warnings that the update sites publish for the installed versions.

```groovy
node {
    def sbom = controllerSbom(file: 'jenkins-controller.cdx.json')
    if (!sbom.warningsAvailable) {
        error 'The controller has not read its update sites, so known vulnerabilities are missing'
    }
    echo "${sbom.components} plugins, advisories: ${sbom.vulnerabilities}"
}
```

- `vulnerabilities` covers only advisories in the update site data. It is not a scan of the libraries inside each plugin. Load the SBOM into a scanner for that.
- A warning that an administrator has hidden stays in the document with the property `jenkins:warning:hidden` set to `true`.
- A plugin without a `Group-Id` in its manifest has no package URL, because its coordinates are unknown.
- The document lists exact plugin versions. Restrict who can read the artifact.

## Build provenance

`buildProvenance()` writes an [in-toto](https://in-toto.io/) statement with a [SLSA v1 provenance](https://slsa.dev/spec/v1.2/build-provenance) predicate for artifacts that the build has already archived. The controller hashes its own archived copies.

```groovy
node {
    def git = checkout scm
    sh './gradlew assemble'
    archiveArtifacts artifacts: 'build/libs/*.jar'
    buildProvenance(includes: 'build/libs/*.jar', sourceUri: git.GIT_URL, sourceCommit: git.GIT_COMMIT)
}
```

A Declarative Pipeline sets `GIT_URL` and `GIT_COMMIT` itself, so you can leave out both source options there.

The statement is not signed, so on its own it proves nothing about who wrote it. Sign the archived file in a separate job that holds the key and does not run the project's code:

```bash
cosign attest-blob --key <key-reference> --statement provenance.intoto.json --bundle provenance.sigstore.json
```

If you sign in the build itself, any command in that build can use the same key, so the signature does not protect against a compromised build. The step does not by itself give a build a SLSA level.

Credentials, query and fragment are removed from the source address. Password and other sensitive parameters appear by name only, under `withheldParameters`. The values of ordinary parameters are recorded, so do not pass secrets in them.

### Build type v1

The `buildType` of these statements links here. Its fields are:

| Field | Content |
| --- | --- |
| `externalParameters.job` | Full name of the Jenkins job |
| `externalParameters.parameters` | Build parameters that are not sensitive |
| `externalParameters.withheldParameters` | Names of sensitive build parameters, if there are any |
| `externalParameters.source` | Git address, if it is known |
| `internalParameters.buildNumber` | Jenkins build number |
| `resolvedDependencies` | The Git source with its commit, if it is known |
| `builder.id` | Root URL of the controller |

## Verify a release of this library

Releases made by the current release workflow have a `SHA256SUMS` file and a GitHub attestation. Version 1.0.0 has neither.

```bash
sha256sum --check --ignore-missing SHA256SUMS
gh attestation verify jenkins-script-library-<version>.zip --repo somethingwithproof/jenkins-script-library
```
