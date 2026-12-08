// Pipeline rewrites every library method and closure it is not told to leave alone, and the
// rewritten form cannot be called from ordinary Java or Groovy code. This check lists methods
// without @NonCPS and closures written in constructors or field initializers, where the
// annotation cannot reach them.
import org.codehaus.groovy.ast.ASTNode
import org.codehaus.groovy.ast.ClassNode
import org.codehaus.groovy.ast.CodeVisitorSupport
import org.codehaus.groovy.ast.expr.ClosureExpression
import org.codehaus.groovy.control.CompilationUnit
import org.codehaus.groovy.control.CompilerConfiguration
import org.codehaus.groovy.control.Phases

def root = new File('/tmp/lib/src')
// Script console entry points never run inside a pipeline. The DSL builders and the two
// pipeline helpers call steps or run closures written in a Jenkinsfile, so they stay rewritable.
def skipped = ['/scripts/', '/dsl/', 'util/PipelineUtils.groovy', 'helm/HelmHelper.groovy', '/groovydoc/', '/main/']
def parent = new GroovyClassLoader(jenkins.model.Jenkins.get().pluginManager.uberClassLoader)
int files = 0
int findings = 0
def report = { String text ->
    findings++
    println "FAIL ${text}"
}
root.eachFileRecurse(groovy.io.FileType.FILES) { file ->
    if (!file.name.endsWith('.groovy') || skipped.any { file.path.contains(it) }) {
        return
    }
    files++
    String name = file.path - '/tmp/lib/src/'
    def unit = new CompilationUnit(new CompilerConfiguration(), null, parent)
    unit.addSource(file)
    try {
        unit.compile(Phases.CONVERSION)
    } catch (Exception e) {
        report("${name}: cannot be parsed: ${e.message.readLines()[0]}")
        return
    }
    unit.AST.classes.each { ClassNode type ->
        def hasClosure = { ASTNode node ->
            boolean found = false
            node?.visit(new CodeVisitorSupport() {
                void visitClosureExpression(ClosureExpression expression) { found = true }
            })
            found
        }
        type.methods.each { method ->
            boolean written = !method.isAbstract() && !method.isSynthetic() && method.lineNumber > 0
            if (written && !method.annotations.any { it.classNode.nameWithoutPackage == 'NonCPS' }) {
                report("${name}:${method.lineNumber} ${type.nameWithoutPackage}.${method.name} has no @NonCPS")
            }
        }
        type.declaredConstructors.each { constructor ->
            if (hasClosure(constructor.code)) {
                report("${name}:${constructor.lineNumber} closure in the constructor of ${type.nameWithoutPackage}")
            }
        }
        type.fields.each { field ->
            if (field.lineNumber > 0 && hasClosure(field.initialExpression)) {
                report("${name}:${field.lineNumber} closure in the initializer of ${type.nameWithoutPackage}.${field.name}")
            }
        }
    }
}
if (!files) {
    println 'FAIL no sources found under /tmp/lib/src'
} else if (!findings) {
    println "PASS ${files} library sources keep Pipeline from rewriting their code"
}
println 'DONE cps-audit'
