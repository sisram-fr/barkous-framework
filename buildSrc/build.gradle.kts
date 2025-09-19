plugins {
    `kotlin-dsl`
    id("org.sonarqube") version "4.0.0.2929"
    id("com.jfrog.artifactory") version "4.31.9"
}

repositories {
    gradlePluginPortal()
    mavenCentral()
    mavenLocal()
}


dependencies {
    implementation("com.figure.gradle:semver-plugin:${property("semantic.versioning.gradle.plugin.version")}")
    implementation("org.springframework.boot:spring-boot-gradle-plugin:${property("spring.boot.gradle.plugin.version")}")
    implementation("io.spring.gradle:dependency-management-plugin:${property("spring.dep.mgmt.gradle.plugin.version")}")
    implementation("org.flywaydb.flyway:org.flywaydb.flyway.gradle.plugin:${property("flyway.gradle.plugin.version")}")
    implementation("org.sonarsource.scanner.gradle:sonarqube-gradle-plugin:${property("sonar.gradle.plugin.version")}")
}

/**
 * Sonarqube configuration
 */

subprojects {
    sonar {
        properties {
            property("sonar.sources", "src/main")
            property("sonar.tests", "src/test")
            property("sonar.java.binaries", "build/classes")
            property(
                    "sonar.coverage.jacoco.xmlReportPaths",
                    "${project.buildDir}/reports/jacoco/test/jacocoTestReport.xml"
            )
        }
    }
}

