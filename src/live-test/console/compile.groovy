// Compiles every library source with the Groovy the controller bundles.
import jenkins.model.Jenkins

def loader = new GroovyClassLoader(Jenkins.get().pluginManager.uberClassLoader)
loader.addClasspath('/tmp/lib/src')
def root = new File('/tmp/lib/src')
int compiled = 0
int failed = 0
['com'].each { top ->
    new File(root, top).eachFileRecurse(groovy.io.FileType.FILES) { file ->
        if (!file.name.endsWith('.groovy')) {
            return
        }
        String relative = root.toPath().relativize(file.toPath()).toString()
        try {
            // Scripts and the package summary are not classes named after their file.
            if (relative.contains('/scripts/') || relative.contains('package-summary')) {
                new GroovyShell(loader).parse(file)
            } else {
                loader.loadClass(relative[0..-8].replace('/', '.'))
            }
            compiled++
        } catch (Throwable t) {
            failed++
            println "FAIL ${relative}: ${t.class.simpleName}: " +
                (t.message ?: '').readLines().findAll { it.trim() }.take(4).join(' | ').take(400)
        }
    }
}
if (!compiled) {
    println 'FAIL no sources found under /tmp/lib/src'
} else if (!failed) {
    println "PASS ${compiled} sources compile with Groovy ${GroovySystem.version} on Jenkins ${Jenkins.VERSION}"
}
println 'DONE compile'
