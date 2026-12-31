<div align="center">
  <img src="images/barkous-framework-logo.png" alt="Logo de Barkous" width="160" height="160">

# Barkous Framework

[![Quality gate][sonarqube-shield]][sonarqube-url]

[![Java][java]][java-url] [![Gradle][gradle]][gradle-url] [![Spring Boot][spring-boot]][spring-boot-url] [![Spring Security][spring-security]][spring-security-url]

[English](README.md) · **Français**

</div>

Barkous est une base Spring Boot pour les applications métier construites avec le DDD,
l'architecture hexagonale et le CQRS. Il apporte les briques de base (agrégats, commandes,
requêtes, événements), une recherche sûre sur six stockages, une sécurité active par défaut, et
des règles d'architecture qui font échouer le build quand une règle n'est pas respectée.

📖 **Documentation** : <https://sisram-fr.github.io/barkous-framework/barkous/fr/> (français et anglais)

## Démarrage rapide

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

Suivez ensuite le [guide de démarrage](https://sisram-fr.github.io/barkous-framework/barkous/fr/getting-started.html),
ou lisez l'[application d'exemple](example/README.md) : une école qui inscrit des étudiants, gère
des cours et enregistre des notes.

## Prérequis

- Java 25, Spring Boot 4.2
- Docker, pour le build complet (les tests utilisent de vrais serveurs avec Testcontainers)

```shell
./gradlew build
```

## Contribuer

Les signalements de bugs, les idées et les pull requests sont les bienvenus. Lisez d'abord le
[guide de contribution](https://sisram-fr.github.io/barkous-framework/barkous/fr/contributing.html).
Ouvrez une [issue](https://github.com/sisram-fr/barkous-framework/issues) pour un bug ou une
question.

## Licence

Barkous est une œuvre originale, sous [licence Apache 2.0](LICENSE). Voir [NOTICE.md](NOTICE.md)
et [THIRD-PARTY-LICENSES.md](THIRD-PARTY-LICENSES.md).

Créé par Said LASRAM (sqidram). [![LinkedIn][linkedin-shield]][linkedin-url]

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
