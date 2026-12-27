# Contributing to Jenkins Script Library

Thank you for your interest in contributing to the Jenkins Script Library! This document provides guidelines for contributions and how to get started with development.

## Development Environment

### Prerequisites

- Java 21 (CI baseline; the unit tests also run on Java 25 in Docker)
- The bundled `./gradlew`; no separate Gradle install
- Python 3.9+ (spot-capacity tests and release verification)
- Docker (for `liveTest` and the Docker test images)
- Jenkins LTS: one release, `jenkinsLtsVersion` in `build.gradle`, shared by the build, the controller tests and the Docker images

### Getting Started

1. Fork the repository
2. Clone your fork: `git clone https://github.com/YOUR-USERNAME/jenkins-script-library.git`
3. Set up the development environment:
   ```bash
   cd jenkins-script-library
   ./gradlew build
   ```

## Using Docker for Testing

The repository includes a Docker environment for easy testing:

```bash
# Build the image and start a local Jenkins controller
docker compose up -d --build

# Access Jenkins at http://localhost:8080/jenkins/
```

## Project Structure

```text
jenkins-script-library/
├── vars/                     # Pipeline steps: <step>.groovy plus a <step>.txt help file
├── resources/                # Python helpers and pool metadata for spot capacity
├── admin-scripts/            # Thin controller admin scripts
├── src/
│   ├── com/github/thomasvincent/jenkinsscripts/
│   │   ├── <package>/        # Library classes and their helpers (jobs, cloud, cost, credentials, ...)
│   │   └── scripts/          # Console entry points; scripts/securityscan/ holds helpers
│   ├── test/                 # Spock and JenkinsPipelineUnit specs, Python tests
│   ├── controller-test/      # integrationTest: jenkins-test-harness acceptance tests
│   └── live-test/            # liveTest: Testcontainers specs, console checks, controller image
├── docs/                     # Guides
├── config/                   # CodeNarc rules, test plugin manifest, dependency-check suppressions
├── build-logic/              # Gradle convention plugins (JaCoCo gate, dependency scan)
├── scripts/                  # Maintenance, release verification and plugin update scripts
└── build.gradle              # Build, test and distribution configuration
```

## Coding Guidelines

1. Follow the existing code style and formatting
2. Write comprehensive JavaDoc comments for all public classes and methods
3. Add license headers to all new files
4. Include unit tests for all new features
5. Follow SOLID principles
6. Keep code DRY (Don't Repeat Yourself)
7. Use idiomatic Groovy style compatible with Jenkins

### Rules for code under `src/` and `vars/`

Jenkins loads this code as source with the Groovy it bundles, so the build's own Groovy does not decide what works. `./gradlew liveTest` compiles every class, loads every script and runs the steps that have a file in `src/live-test/steps` on a real controller. It enforces the Groovy 2.4, `@NonCPS` and console-script-layout rules below; reviewers enforce the rest.

- **Groovy 2.4 only.** Do not use syntax or APIs that need a newer Groovy. The `compile` check compiles every file with the controller's Groovy.
- **`@NonCPS`.** Pipeline rewrites library methods and closures it is not told to leave alone. Mark every method in a library class `@NonCPS` (the `cps-audit` check lists the ones that are not), and do not write closures in constructors or field initializers, where the annotation cannot reach them. Console scripts under `scripts/`, the `dsl/` builders, `groovydoc/`, `PipelineUtils` and `HelmHelper` are exempt. A `@NonCPS` method must not call Pipeline steps. Keep non-serializable objects out of CPS locals in `vars/`.
- **`JsonSlurperClassic`.** In code a Pipeline can reach, parse JSON with `groovy.json.JsonSlurperClassic`. `JsonSlurper` returns lazy maps that are not serializable, which breaks when the build is suspended.
- **`java.time`.** Use `java.time` instead of `Date`, `Calendar` and `SimpleDateFormat`.
- **Never swallow `InterruptedException`.** A build abort arrives as `InterruptedException` (`FlowInterruptedException` extends it). Rethrow it before any `catch (Exception e)`, and restore the interrupt flag if you catch it where you cannot rethrow.
- **Console script layout.** The live test runs every top-level file in `src/.../scripts/` as a script with `--help`. Put classes and helpers in a sub-package such as `scripts/securityscan/`, not next to the entry points.
- **Current Jenkins APIs.** Use `Jenkins.get()`, `ACL.as2(ACL.SYSTEM2)` and the other non-deprecated replacements.

## Testing

Run tests using Gradle:

```bash
# Run unit tests
./gradlew test

# Run Python spot tests and the controller acceptance tests
./gradlew integrationTest

# Run the library on a real Jenkins controller with real cloud plugins (needs Docker)
./gradlew liveTest

# Unit tests, CodeNarc and the coverage gate (minimum 27% line and 22% branch coverage)
./gradlew check
```

CodeNarc fails `check` on any priority 1 violation, and when the library code has more violations than the limits in `build.gradle`. Lower the limits when you fix violations.

`check` does not run `integrationTest` or `liveTest`; CI runs `integrationTest` in the `test` job and `liveTest` in the `live` job.

## Creating Pull Requests

1. Create a feature branch: `git checkout -b my-new-feature`
2. Make your changes
3. Add tests for your changes
4. Run tests: `./gradlew check`
5. Commit your changes using conventional commit format: `git commit -am 'feat: add some feature'`
6. Push to the branch: `git push origin my-new-feature`
7. Submit a pull request

## Pull Request Guidelines

- Include a clear description of the changes
- Link any related issues
- Ensure all tests pass
- Update documentation if needed, and add user-visible changes to `CHANGELOG.md`
- Verify that your code works with Java 21 and 25 and the Groovy that the pinned Jenkins LTS bundles

## Commit Guidelines

This project follows the [Conventional Commits](https://www.conventionalcommits.org/) specification:

```
<type>[optional scope]: <description>

[optional body]

[optional footer(s)]
```

Types include:
- `feat`: A new feature
- `fix`: A bug fix
- `docs`: Documentation changes
- `style`: Code style changes (formatting, etc.)
- `refactor`: Code changes that neither fix bugs nor add features
- `perf`: Performance improvements
- `test`: Adding or updating tests
- `chore`: Changes to the build process or auxiliary tools

## Pre-commit Hooks

This project uses pre-commit hooks to ensure code quality and prevent issues before committing changes.

### Installation

1. Install pre-commit:
   ```bash
   # Using pip
   pip install pre-commit

   # Or using Homebrew on macOS
   brew install pre-commit
   ```

2. Install the hooks:
   ```bash
   pre-commit install
   ```

### Available Hooks

The following pre-commit hooks are configured:

- **trailing-whitespace**: Removes trailing whitespace
- **end-of-file-fixer**: Ensures files end with a newline
- **check-yaml**: Validates YAML syntax
- **check-added-large-files**: Prevents giant files from being committed
- **check-merge-conflict**: Ensures merge conflicts aren't committed
- **detect-private-key**: Prevents private keys from being committed
- **groovy-syntax-check**: Validates Groovy syntax
- **credential-check**: Checks for hardcoded credentials
- **detect-secrets**: Scans for unintentional secrets

### Running Hooks Manually

You can run all hooks against all files:

```bash
pre-commit run --all-files
```

Or run a specific hook:

```bash
pre-commit run detect-secrets --all-files
```

## License

By contributing to this project, you agree that your contributions will be licensed under the project's MIT License.
