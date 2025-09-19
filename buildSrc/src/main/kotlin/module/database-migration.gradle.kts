
package module

plugins {
    id("org.flywaydb.flyway")
    id("convention.barkous-java")
}

flyway {
    url = "jdbc:postgresql://localhost:5432/postgres"
    user = "postgres"
    password = "postgres"
    connectRetries = 3
    encoding = "ISO-8859-1"
}

repositories {
    gradlePluginPortal()
    mavenCentral()
    mavenLocal()
}