// Conventions for the published framework libraries (starters and contracts).

plugins {
    id("barkous.java-conventions")
    `maven-publish`
}

java {
    withJavadocJar()
}

tasks.withType<Javadoc>().configureEach {
    (options as StandardJavadocDocletOptions).addBooleanOption("Xdoclint:none", true)
}

// Each jar (classes, sources, javadoc) carries the licence and the notice, as the Apache License
// asks for a redistribution.
tasks.withType<Jar>().configureEach {
    from(rootProject.layout.projectDirectory.file("LICENSE")) { into("META-INF") }
    from(rootProject.layout.projectDirectory.file("NOTICE.md")) { into("META-INF") }
}

// The Spring dependency management plugin adds its BOMs to the POM in a way the configuration cache
// cannot store.
tasks.withType<GenerateMavenPom>().configureEach {
    notCompatibleWithConfigurationCache("The Spring dependency management plugin edits the POM")
}

publishing {
    publications {
        create<MavenPublication>("maven") {
            from(components["java"])
            // Write the resolved version of each dependency: the BOMs give most of them, and an
            // application may not import the same BOMs.
            versionMapping {
                usage("java-api") { fromResolutionOf("runtimeClasspath") }
                usage("java-runtime") { fromResolutionResult() }
            }
            pom {
                name = project.name
                description = "Barkous: DDD, hexagonal architecture and CQRS for Spring Boot."
                url = "https://github.com/sisram-fr/barkous-framework"
                licenses {
                    license {
                        name = "Apache-2.0"
                        url = "https://www.apache.org/licenses/LICENSE-2.0"
                    }
                }
                developers {
                    developer {
                        id = "sqidram"
                        name = "Said LASRAM"
                    }
                }
                scm {
                    url = "https://github.com/sisram-fr/barkous-framework"
                    connection = "scm:git:https://github.com/sisram-fr/barkous-framework.git"
                }
            }
        }
    }
    // GitHub Packages. The release workflow (.github/workflows/release.yml) gives the credentials
    // with the ORG_GRADLE_PROJECT_GitHubPackagesUsername and ..._GitHubPackagesPassword variables.
    repositories {
        maven {
            name = "GitHubPackages"
            url = uri("https://maven.pkg.github.com/sisram-fr/barkous-framework")
            credentials(PasswordCredentials::class)
        }
    }
}
