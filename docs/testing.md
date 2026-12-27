# Build and test

Use the checked-in Gradle wrapper with JDK 21, Git and Python 3.9 or later.

| Command | What it checks | Needs |
| --- | --- | --- |
| `./gradlew build` | Compiles, runs the unit tests and CodeNarc, and enforces the coverage and lint limits | JDK |
| `./gradlew integrationTest` | Loads the library on a temporary Jenkins controller and runs the Python tests | JDK, Python, Git |
| `./gradlew liveTest` | Compiles every class, loads every script and runs the steps that have a file in `src/live-test/steps`, on a Java 25 controller in Docker with K3s and an EC2 API server beside it | Docker, internet access |
| `./test-java-compatibility.sh` | Runs the unit tests on Java 25 and Java 21 | Docker with Compose |

CI runs the first three on pull requests, and the unit tests on Java 25 in Docker.

## Controller tests

`integrationTest` uses the Jenkins Test Harness. A separate Jenkins process loads the library from a temporary Git repository. A Pipeline on an agent creates backups, an SBOM and provenance, then keeps its results across a controller restart. The test also validates `Jenkinsfile`, `templates/basic-pipeline.jenkinsfile`, `examples/Jenkinsfile` and `examples/advanced-pipeline.jenkinsfile` with the Declarative model validator, without running their stages. The plugin versions are pinned in `config/controller-test-plugins.txt`.

Run one test:

```bash
./gradlew integrationTest --tests '*ControllerOperationsTest.inspectAndRecoverControllerConfiguration'
```

## Live tests

Gradle compiles the sources with a newer Groovy than the one Jenkins bundles, so only a real controller finds newer syntax or API. The console checks in `src/live-test/console` compile every file with the controller's Groovy, check the `@NonCPS` rules and run each script. Add a file to `src/live-test/steps` to test a new Pipeline step.

## Unit tests on one Java version

```bash
docker compose -f docker-compose.test.yml run --rm java25
docker compose -f docker-compose.test.yml run --rm java21
```

## Rehearse a release

```bash
./gradlew clean verifyRelease -PreleaseTag=v1.2.3
```

Without a release tag, a local build uses the version in `VERSION`. The task compares the ZIP and TAR in `build/distributions/` with the tracked sources and checks the JAR in `build/libs/`. Publishing a GitHub release builds the tagged revision, attaches the files with checksums and attests their provenance. A manual run of the Release workflow only rehearses the build.
