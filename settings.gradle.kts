plugins {
    // Downloads the Java 25 toolchain automatically when it is not installed locally
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}

rootProject.name = "barkous-framework"

dependencyResolutionManagement {
    repositoriesMode = RepositoriesMode.FAIL_ON_PROJECT_REPOS
    repositories {
        mavenCentral()
    }
}

// Framework libraries
include(
    // Pure Java: shared kernel and ports, no Spring dependency
    "barkous-kernel",
    // Spring Boot integration, each feature switched on by its own classpath
    "barkous-spring-boot-starter",
    // Architecture rules for the tests of Barkous applications (ArchUnit)
    "barkous-archunit",
)

// Example application built on the framework
include("example:student")
