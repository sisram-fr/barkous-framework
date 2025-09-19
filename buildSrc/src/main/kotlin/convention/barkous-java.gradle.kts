
package convention

import constant.JDK_VERSION

plugins {
    `java-library`
    `maven-publish`
    jacoco
    id("org.sonarqube")
    id("com.jfrog.artifactory")
    id("artifacts.versioning")
}


java {
    withSourcesJar()
    withJavadocJar()
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(JDK_VERSION))
    }
}

tasks.withType<Javadoc> {
    options {
        this as StandardJavadocDocletOptions
        addBooleanOption("Xdoclint:none", true)
        addStringOption("Xmaxwarns", "1")
    }
}

tasks.withType<JavaCompile> {
    options.isDeprecation = true
}

/**
 * Tests configuration
 */
tasks {
    test {
        useJUnitPlatform()
        finalizedBy(tasks.jacocoTestReport) // report is always generated after tests run
        testLogging {
            events("PASSED", "FAILED")
            showStandardStreams = true
            showStackTraces = true
        }
        addTestListener(object : TestListener {
            override fun beforeTest(p0: TestDescriptor?) {
                logger.lifecycle("Running Test ${p0?.displayName}")
            }

            override fun beforeSuite(p0: TestDescriptor?) {
                logger.lifecycle("Running Test Suite ${p0?.displayName}")
            }

            override fun afterTest(desc: TestDescriptor, result: TestResult) = Unit
            override fun afterSuite(desc: TestDescriptor, result: TestResult) {
                if (desc.parent != null) {
                    val output = result.run {
                        "Results: $resultType (" + "$testCount tests, " + "$successfulTestCount successes, " + "$failedTestCount failures, " + "$skippedTestCount skipped" + ")"
                    }
                    val testResultLine = "|  $output  |"
                    val repeatLength = testResultLine.length
                    val seperationLine = "-".repeat(repeatLength)
                    println(seperationLine)
                    println(testResultLine)
                    println(seperationLine)
                }
            }
        })
    }
}
tasks.jacocoTestReport {
    reports {
        xml.required.set(true)
    }
    dependsOn(tasks.test) // tests are required to run before generating the report
}

jacoco {
    toolVersion = "0.8.8"
}


repositories {
    gradlePluginPortal()
    mavenCentral()
    mavenLocal()
}

