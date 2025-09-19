
package application

import constant.OPEN_API_VERSION
import org.springframework.boot.gradle.tasks.bundling.BootJar

plugins {
    `java`
    id("library.barkous-core") apply (false)
    id("org.springframework.boot") apply (true)
}

dependencies {
    implementation("org.springframework.boot:spring-boot-starter-web")
    implementation("org.springdoc:springdoc-openapi-starter-webmvc-ui:$OPEN_API_VERSION")
}

springBoot {
    buildInfo()
}

tasks.named<BootJar>("bootJar") {
    enabled = true
}
