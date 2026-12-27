// SPDX-FileCopyrightText: 2026 Thomas Vincent
// SPDX-License-Identifier: MIT
import com.cloudbees.groovy.cps.NonCPS
import com.github.thomasvincent.jenkinsscripts.nodes.JavaRuntimeAudit
import jenkins.model.Jenkins

/** Report Java versions against the Jenkins support policy, e.g. auditJavaRuntimes(warnDays: 180). */
def call(Map args = [:]) {
    return audit(args)
}

@NonCPS
private Map audit(Map args) {
    return JavaRuntimeAudit.inspect(Jenkins.get(), args)
}
