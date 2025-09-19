rootProject.name = "barkous-framework"
/** Non Java Modules **/
val nonJavaLibs = arrayOf("images")

/** Java Modules **/
val javaLibs = arrayOf(
    "barkous-batch-starter",
    "barkous-core-starter",
    "barkous-exception-contract",
    "barkous-rest-client",
    "barkous-security-contract",
)

/** Api Modules **/
val apiProjects = arrayOf(
    "example/student-api",
    "example/student-batch",
    "example/student-core",
)

/** Module Imports **/
includeModules(nonJavaLibs)
includeModules(javaLibs)
includeModules(javaLibs)
includeApiModules(apiProjects)

/** Utils Functions **/
fun includeModules(projects: Array<String>) {
    projects.forEach { include(":${it}") }
}

fun includeApiModules(projects: Array<String>) {
    projects.forEach { projectName -> includeApiModules(projectName) }
}

fun includeApiModules(projectName: String) {
    File("${rootDir}/${projectName}").listFiles({ dir, name -> dir.isDirectory })
        .forEach { include("${projectName}:${it.name}") }
}