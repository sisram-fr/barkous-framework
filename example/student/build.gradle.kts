// Example application: a school with students and grading (core domains, DDD and CQRS) and
// courses (supporting context, ready-made CRUD). See README.md.
plugins {
    id("barkous.spring-boot-application")
}

group = "com.sqidram.example"

dependencies {
    // One declaration per Barkous feature
    implementation(project(":barkous-spring-boot-starter")) { capabilities { requireFeature("web") } }
    implementation(project(":barkous-spring-boot-starter")) { capabilities { requireFeature("data") } }
    // The directory module: a read model kept in Elasticsearch
    implementation(project(":barkous-spring-boot-starter")) {
        capabilities { requireFeature("elasticsearch") }
    }
    implementation(project(":barkous-spring-boot-starter")) {
        capabilities { requireFeature("security") }
    }

    // Events between modules: @ApplicationModuleListener, and the event publication registry that
    // stores each event in the database until every listener has handled it
    implementation(libs.spring.modulith.events.api)
    runtimeOnly(libs.spring.modulith.events.jpa)
    runtimeOnly(libs.spring.modulith.events.jackson)

    runtimeOnly(libs.postgresql)
    developmentOnly(libs.spring.boot.docker.compose)

    testImplementation(project(":barkous-archunit"))
    testImplementation(libs.archunit.junit5)
    testImplementation(libs.spring.modulith.core)
    testImplementation(libs.spring.modulith.docs)
    testImplementation(libs.spring.boot.starter.webmvc.test)
    testImplementation(libs.spring.security.test)
    // Elasticsearch runs in Docker during the tests
    testImplementation(libs.spring.boot.testcontainers)
    testImplementation(libs.testcontainers.junit.jupiter)
    testImplementation(libs.testcontainers.elasticsearch)
    testRuntimeOnly(libs.h2)
}
