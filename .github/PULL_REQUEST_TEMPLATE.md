## Description
Brief description of the changes in this PR.

## Type of Change
- [ ] Bug fix (non-breaking change which fixes an issue)
- [ ] New feature (non-breaking change which adds functionality)
- [ ] Breaking change (fix or feature that would cause existing functionality to not work as expected)
- [ ] Documentation update
- [ ] Performance improvement
- [ ] Code refactoring

## Jenkins/Groovy Compatibility
- [ ] Works with the Jenkins LTS pinned in `build.gradle`
- [ ] Code under `src/` and `vars/` is Groovy 2.4 compatible (`./gradlew liveTest` if it touches them)
- [ ] Works with Java 21 and 25

## Testing
- [ ] Unit tests pass (`./gradlew test`)
- [ ] CodeNarc analysis passes (`./gradlew codenarcMain codenarcTest`)
- [ ] `./gradlew check` passes, including the coverage gate
- [ ] Integration and live tests pass (if applicable)
- [ ] Tested in actual Jenkins pipeline

## Example Usage
```groovy
// Show how to use any new features or fixes
```

## Checklist
- [ ] My code follows the project's code style (4 spaces, no tabs)
- [ ] I have performed a self-review of my own code
- [ ] I have added Spock tests for new functionality
- [ ] I have updated the documentation and `CHANGELOG.md` (if needed)
- [ ] My changes generate no new CodeNarc warnings
- [ ] I have added/updated Groovydoc comments for public methods
- [ ] This PR has a descriptive title and description

## Related Issues
Fixes #(issue number)

## Additional Notes
Any additional information that reviewers should know.
