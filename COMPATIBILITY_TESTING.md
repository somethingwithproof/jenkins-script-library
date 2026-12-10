# Compatibility Testing

The library is built and tested against one Jenkins LTS release, the `jenkinsLtsVersion` pinned in `build.gradle`. The Dockerfiles use the same release.

## Supported Environments

| Java | Where it is tested |
|------|--------------------|
| 21 LTS | The `test` job in `.github/workflows/ci.yml`, and the `java21` Compose service |
| 25 LTS | The `java25` job in `.github/workflows/ci.yml`, and the `java25` Compose service |

Jenkins loads `src/` and `vars/` as source with the Groovy it bundles, which is older than the Groovy Gradle compiles with. `./gradlew integrationTest` loads the library on a temporary controller of the pinned release, so code that the controller rejects fails there.

## Testing with Docker

Requires Docker with Compose. To run the unit tests on both Java versions:

```bash
./test-java-compatibility.sh
```

To run one:

```bash
docker compose -f docker-compose.test.yml run --rm java21
docker compose -f docker-compose.test.yml run --rm java25
```

Both images run the project's Gradle wrapper.
