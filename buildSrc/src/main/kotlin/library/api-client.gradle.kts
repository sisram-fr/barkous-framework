package library

import constant.SPRING_CLOUD_VERSION
import constant.SPRING_OPEN_FEIGN_VERSION

plugins {
    id("library.barkous-core")
}

dependencies {
    api("org.springframework.cloud:spring-cloud-starter-openfeign:$SPRING_OPEN_FEIGN_VERSION")
    compileOnly("org.projectlombok:lombok")
    annotationProcessor("org.projectlombok:lombok")
}

dependencyManagement {
    imports {
        mavenBom("org.springframework.cloud:spring-cloud-dependencies:$SPRING_CLOUD_VERSION")
    }
}