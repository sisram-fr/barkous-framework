package library


plugins {
    id("library.barkous-core")
    id("io.spring.dependency-management")
    id("org.springframework.boot") apply (false)
}

dependencies {
    api("com.querydsl:querydsl-jpa:${dependencyManagement.managedVersions["com.querydsl:querydsl-jpa"]}:jakarta")
    compileOnly("com.querydsl:querydsl-jpa:${dependencyManagement.managedVersions["com.querydsl:querydsl-jpa"]}:jakarta")
    annotationProcessor("com.querydsl:querydsl-apt:${dependencyManagement.managedVersions["com.querydsl:querydsl-apt"]}:jakarta")
    annotationProcessor("jakarta.persistence:jakarta.persistence-api")
    annotationProcessor("jakarta.annotation:jakarta.annotation-api")
}