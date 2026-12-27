# Troubleshooting

## Every Pipeline build fails in the Docker image

**Issue:** Images built without the fix in [#215](https://github.com/somethingwithproof/jenkins-script-library/pull/215) registered a shared library without a repository address when they were started with Jenkins options, such as `docker run IMAGE --httpPort=8080`. The setting stays in the Jenkins home, also after an update. The default start was not affected.

**Fix:**

1. Start the Jenkins home with a new image. An old image writes the script in step 2 again at every start.
2. Delete `init.groovy.d/add-script-library.groovy` from the Jenkins home.
3. Restart Jenkins.
4. Remove `jenkins-script-library` under **Manage Jenkins > System > Global Trusted Pipeline Libraries**.

To use the library after that, register it as described under [Installation](../README.md#installation).

## Reporting Issues

If you encounter additional issues, please create a GitHub issue with:
1. The exact error message
2. Your environment details (OS, Java version, Gradle version)
3. Steps to reproduce the issue
