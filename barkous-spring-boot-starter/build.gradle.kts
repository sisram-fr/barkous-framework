// Spring Boot integration of Barkous. One artifact, one auto-configuration per feature; each
// feature only switches on when its libraries are on the classpath.
//
// The libraries of a feature are declared as a Gradle feature variant: they are published as
// optional dependencies (Maven <optional>), so the application adds the matching Spring Boot
// starter itself, or asks for the feature with `requireFeature("security")` in Gradle.
plugins {
    id("barkous.library")
}

val features =
    listOf(
        "web",
        "data",
        "mongodb",
        "elasticsearch",
        "neo4j",
        "cassandra",
        "redis",
        "security",
        "restClient",
        "oauth2Client",
        "batch",
    )

java {
    features.forEach { feature ->
        registerFeature(feature) {
            usingSourceSet(sourceSets.main.get())
        }
        // A feature variant only carries its own dependencies: it also brings the main ones
        // (kernel, auto-configuration), so `requireFeature(...)` alone is enough for a consumer.
        configurations.named("${feature}Api") { extendsFrom(configurations.api.get()) }
        configurations.named("${feature}Implementation") {
            extendsFrom(configurations.implementation.get())
        }
    }
}

dependencies {
    api(project(":barkous-kernel"))
    api(libs.spring.boot.autoconfigure)
    api(libs.mapstruct)
    implementation(libs.spring.boot.starter.json)

    annotationProcessor(libs.spring.boot.autoconfigure.processor)
    annotationProcessor(libs.spring.boot.configuration.processor)

    // web: CRUD REST controllers, error payloads, paging and validation
    "webApi"(libs.spring.boot.starter.web)
    "webApi"(libs.spring.boot.starter.validation)

    // data: JPA CRUD services and search (JPA Criteria, nothing generated)
    "dataApi"(libs.spring.boot.starter.data.jpa)

    // mongodb, elasticsearch, neo4j, cassandra, redis: a search backend for each storage
    "mongodbApi"(libs.spring.boot.starter.data.mongodb)
    "elasticsearchApi"(libs.spring.boot.starter.data.elasticsearch)
    "neo4jApi"(libs.spring.boot.starter.data.neo4j)
    "cassandraApi"(libs.spring.boot.starter.data.cassandra)
    "redisApi"(libs.spring.boot.starter.data.redis)

    // security: OAuth2 resource server (JWT), identity provider presets, user directory cache
    "securityApi"(libs.spring.boot.starter.oauth2.resource.server)
    "securityImplementation"(libs.caffeine)

    // restClient: Feign clients relaying the caller's access token
    "restClientApi"(libs.spring.cloud.starter.openfeign)

    // oauth2Client: machine-to-machine tokens (client_credentials) for the Feign clients
    "oauth2ClientApi"(libs.spring.boot.starter.oauth2.client)

    // batch: Spring Batch with its job history in the database, CSV reader, CRUD writer
    "batchApi"(libs.spring.boot.starter.batch)
    "batchApi"(libs.spring.web)

    // Tests run with every feature on the classpath; FilteredClassLoader removes them per test
    testImplementation(libs.spring.boot.starter.web)
    testImplementation(libs.spring.boot.starter.validation)
    testImplementation(libs.spring.boot.starter.data.jpa)
    testImplementation(libs.spring.boot.starter.data.mongodb)
    testImplementation(libs.spring.boot.starter.data.elasticsearch)
    testImplementation(libs.spring.boot.starter.data.neo4j)
    testImplementation(libs.spring.boot.starter.data.cassandra)
    testImplementation(libs.spring.boot.starter.data.redis)
    testImplementation(libs.spring.boot.starter.oauth2.resource.server)
    testImplementation(libs.caffeine)
    testImplementation(libs.spring.cloud.starter.openfeign)
    testImplementation(libs.spring.boot.starter.oauth2.client)
    testImplementation(libs.spring.boot.starter.batch)
    testImplementation(libs.spring.boot.starter.webmvc.test)
    testImplementation(libs.spring.boot.starter.data.jpa.test)
    testImplementation(libs.spring.boot.starter.data.mongodb.test)
    testImplementation(libs.spring.boot.starter.data.elasticsearch.test)
    testImplementation(libs.spring.boot.starter.data.neo4j.test)
    testImplementation(libs.spring.boot.starter.data.cassandra.test)
    testImplementation(libs.spring.boot.starter.data.redis.test)
    // Contract tests of the search backends run on real servers; Docker is needed
    testImplementation(libs.spring.boot.testcontainers)
    testImplementation(libs.testcontainers.junit.jupiter)
    testImplementation(libs.testcontainers.mongodb)
    testImplementation(libs.testcontainers.elasticsearch)
    testImplementation(libs.testcontainers.neo4j)
    testImplementation(libs.testcontainers.cassandra)
    testImplementation(libs.spring.security.test)
    testImplementation(libs.spring.batch.test)
    testImplementation(libs.archunit.junit5)
    testRuntimeOnly(libs.h2)
}
