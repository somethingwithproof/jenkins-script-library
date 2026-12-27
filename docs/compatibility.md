# Compatibility

| Component | Supported | Tested by |
| --- | --- | --- |
| Jenkins | One LTS release, `jenkinsLtsVersion` in [build.gradle](../build.gradle) | The build, the controller tests and the Docker images |
| Java 25 | Yes. The Docker images use it | Unit tests and the live suite |
| Java 21 | Yes, until Jenkins support ends in September 2027 | Unit tests and the controller tests |
| Groovy | 2.4, bundled with Jenkins | The live suite |
| Helm | 4 and 3.15 or later. Helm 3 gets no releases after [10 February 2027](https://helm.sh/blog/helm-v3-end-of-life) | The live suite installs one release of each |

Jenkins loads `src/` and `vars/` as source with the Groovy it bundles. The Gradle build uses a newer Groovy, so code that compiles there can still fail on a controller. Other Jenkins and Java versions are not tested.

See [testing.md](testing.md) for the commands and [CONTRIBUTING.md](../CONTRIBUTING.md) for the coding rules.
