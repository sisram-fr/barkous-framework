<div align="center">
  <img src="images/barkous-framework-logo.png" alt="Barkous logo" width="160" height="160">

# Barkous Framework

[![Quality gate][sonarqube-shield]][sonarqube-url]

[![Java][java]][java-url] [![Gradle][gradle]][gradle-url] [![Spring Boot][spring-boot]][spring-boot-url] [![Spring Security][spring-security]][spring-security-url]

**English** · [Français](README.fr.md)

</div>

Barkous is a Spring Boot base for business applications built with DDD, hexagonal architecture
and CQRS. It gives you the building blocks (aggregates, commands, queries, events), a safe search
on six storages, security on by default, and architecture rules that fail the build when a rule
is broken.

📖 **Documentation**: <https://sisram-fr.github.io/barkous-framework> (English and French)

## Quick start

```kotlin
repositories {
    mavenCentral()
    // GitHub Packages asks for a token with read:packages, even for a public package
    maven {
        url = uri("https://maven.pkg.github.com/sisram-fr/barkous-framework")
        credentials {
            username = providers.gradleProperty("gpr.user").orNull ?: System.getenv("GITHUB_ACTOR")
            password = providers.gradleProperty("gpr.key").orNull ?: System.getenv("GITHUB_TOKEN")
        }
    }
}

dependencies {
    val barkous = "com.sqidram.barkousframework:barkous-spring-boot-starter:<version>"
    implementation(barkous) { capabilities { requireFeature("web") } }
    implementation(barkous) { capabilities { requireFeature("data") } }
    implementation(barkous) { capabilities { requireFeature("security") } }

    testImplementation("com.sqidram.barkousframework:barkous-archunit:<version>")
    testImplementation("org.springframework.modulith:spring-modulith-core")
}
```

Then follow the [getting started guide](https://sisram-fr.github.io/barkous-framework/barkous/en/getting-started.html),
or read the [example application](example/README.md): a school that enrolls students, keeps
courses and records grades.

## Requirements

- Java 25, Spring Boot 4.2
- Docker, to run the full build (the tests use real servers through Testcontainers)

```shell
./gradlew build
```

## Contributing

Bug reports, ideas and pull requests are welcome. Read the
[contributing guide](https://sisram-fr.github.io/barkous-framework/barkous/en/contributing.html)
first. Open an [issue](https://github.com/sisram-fr/barkous-framework/issues) for a bug or a
question.

## Licence

Barkous is an original work, under the [Apache License 2.0](LICENSE). See [NOTICE.md](NOTICE.md)
and [THIRD-PARTY-LICENSES.md](THIRD-PARTY-LICENSES.md).

Made by Said LASRAM (sqidram). [![LinkedIn][linkedin-shield]][linkedin-url]

[sonarqube-shield]: https://raw.githubusercontent.com/sisram-fr/barkous-framework/badges/quality-gate.svg
[sonarqube-url]: https://sonarqube.sqidram.com/dashboard?id=com.sqidram.barkousframework%3Abarkous-framework
[linkedin-shield]: https://img.shields.io/badge/-LinkedIn-black.svg?style=for-the-badge&logo=linkedin&colorB=555
[linkedin-url]: https://linkedin.com/in/said-lasram
[java]: https://img.shields.io/badge/Java&nbsp;25-DD0031?style=for-the-badge&logo=openjdk&logoColor=white
[java-url]: https://openjdk.org/
[gradle]: https://img.shields.io/badge/Gradle-02303A?style=for-the-badge&logo=gradle&logoColor=white
[gradle-url]: https://gradle.org/
[spring-boot]: https://img.shields.io/badge/Spring&nbsp;Boot-4A4A55?style=for-the-badge&logo=springboot&logoColor=6DB33F
[spring-boot-url]: https://spring.io/projects/spring-boot
[spring-security]: https://img.shields.io/badge/Spring&nbsp;Security-4A4A55?style=for-the-badge&logo=springsecurity&logoColor=6DB33F
[spring-security-url]: https://spring.io/projects/spring-security
