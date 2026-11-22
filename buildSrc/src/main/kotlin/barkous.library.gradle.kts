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

publishing {
    publications {
        create<MavenPublication>("maven") {
            from(components["java"])
        }
    }
}
