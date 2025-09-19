package library

import constant.MAPSTRUCT_LOMBOK_VERSION
import constant.MAPSTRUCT_VERSION
import constant.SWAGGER_VERSION
import org.springframework.boot.gradle.tasks.bundling.BootJar

plugins {
    id("convention.barkous-java")
    id("io.spring.dependency-management")
    id("org.springframework.boot") apply (false)
}

dependencies {
    compileOnly("org.projectlombok:lombok")
    annotationProcessor("org.projectlombok:lombok")
    api("org.mapstruct:mapstruct:$MAPSTRUCT_VERSION")
    api("org.springframework:spring-webmvc")
    api("org.springframework.boot:spring-boot-starter-logging")

    api("io.swagger.core.v3:swagger-models:$SWAGGER_VERSION")
    api("io.swagger.core.v3:swagger-annotations:$SWAGGER_VERSION")

    annotationProcessor("org.projectlombok:lombok-mapstruct-binding:$MAPSTRUCT_LOMBOK_VERSION")
    annotationProcessor("org.mapstruct:mapstruct-processor:$MAPSTRUCT_VERSION")
    testImplementation("org.springframework.boot:spring-boot-starter-test")
}


/**
 * Jar Configuration
 */
tasks.named<BootJar>("bootJar") {
    enabled = false
}
