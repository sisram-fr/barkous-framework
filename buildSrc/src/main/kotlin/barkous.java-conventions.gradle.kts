// Common conventions for every Java project of the build:
// Java toolchain, Spring BOMs, Lombok / MapStruct, tests, coverage and formatting.

plugins {
    `java-library`
    jacoco
    id("io.spring.dependency-management")
    id("com.diffplug.spotless")
}

val libs = the<VersionCatalogsExtension>().named("libs")

fun version(alias: String): String = libs.findVersion(alias).get().requiredVersion

fun library(alias: String): Provider<MinimalExternalModuleDependency> = libs.findLibrary(alias).get()

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(version("java"))
    }
    withSourcesJar()
}

dependencyManagement {
    imports {
        mavenBom("org.springframework.boot:spring-boot-dependencies:${version("spring-boot")}")
        mavenBom("org.springframework.cloud:spring-cloud-dependencies:${version("spring-cloud")}")
        mavenBom("org.jmolecules:jmolecules-bom:${version("jmolecules")}")
        mavenBom("org.springframework.modulith:spring-modulith-bom:${version("spring-modulith")}")
    }
}

dependencies {
    // Lombok must run before MapStruct, the binding makes both processors cooperate
    compileOnly(library("lombok"))
    annotationProcessor(library("lombok"))
    annotationProcessor(library("mapstruct-processor"))
    annotationProcessor(library("lombok-mapstruct-binding"))

    testCompileOnly(library("lombok"))
    testAnnotationProcessor(library("lombok"))

    testImplementation(library("spring-boot-starter-test"))
    testRuntimeOnly(library("junit-platform-launcher"))
}

tasks.withType<JavaCompile>().configureEach {
    options.encoding = "UTF-8"
    options.compilerArgs.addAll(listOf("-parameters", "-Xlint:deprecation"))
}

tasks.withType<Test>().configureEach {
    useJUnitPlatform()
    // Mockito attaches its inline agent dynamically, which JDK 21+ only allows with this flag
    jvmArgs("-XX:+EnableDynamicAgentLoading")
    testLogging {
        events("passed", "skipped", "failed")
        exceptionFormat = org.gradle.api.tasks.testing.logging.TestExceptionFormat.FULL
    }
}

// Unit tests. *IT classes were never executed by the Maven build (Surefire excludes them and
// Failsafe was not configured): they run in the dedicated integrationTest task below.
tasks.test {
    exclude("**/*IT.class")
    finalizedBy(tasks.jacocoTestReport)
}

// Integration tests (*IT), run by `check` after the unit tests.
tasks.register<Test>("integrationTest") {
    description = "Runs the *IT integration tests."
    group = LifecycleBasePlugin.VERIFICATION_GROUP
    val testSourceSet = sourceSets.test.get()
    testClassesDirs = testSourceSet.output.classesDirs
    classpath = testSourceSet.runtimeClasspath
    include("**/*IT.class")
    shouldRunAfter(tasks.test)
}

tasks.check {
    dependsOn("integrationTest")
}

jacoco {
    toolVersion = version("jacoco")
}

tasks.jacocoTestReport {
    dependsOn(tasks.test)
    reports {
        xml.required = true
    }
}

spotless {
    java {
        target("src/**/*.java")
        googleJavaFormat(version("google-java-format")).aosp().reflowLongStrings()
    }
}

// google-java-format breaks (NoClassDefFoundError) when a `clean` of any project runs at the same
// time as Spotless. Spotless always waits for every `clean` of the build.
val cleanTasks = rootProject.subprojects.filter { it.buildFile.exists() }.map { "${it.path}:clean" }

tasks.matching { it.name.startsWith("spotless") }.configureEach { mustRunAfter(cleanTasks) }
