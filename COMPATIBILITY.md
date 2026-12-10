# Compatibility Information

## Supported Versions

- **Jenkins**: one LTS release, the `jenkinsLtsVersion` pinned in [build.gradle](build.gradle). The build, the controller tests and the Docker images all use it.
- **Java**: 21 and 25. CI runs the build and controller tests on 21 and the unit tests on 25.
- **Groovy**: the library compiles with the Groovy version pinned in `build.gradle`, but Jenkins loads `src/` and `vars/` as source with the Groovy it bundles (2.4), so that code must stay compatible with it. `./gradlew liveTest` enforces this on a real controller.

Other Jenkins or Java versions are not tested. Use them with caution.

## Development Environment

- Java 21 and the bundled `./gradlew`
- Python 3.9+ for the spot-capacity tests
- Docker for `liveTest` and the Docker test images

See [COMPATIBILITY_TESTING.md](COMPATIBILITY_TESTING.md) for how each combination is tested and [CONTRIBUTING.md](CONTRIBUTING.md) for the coding rules.
