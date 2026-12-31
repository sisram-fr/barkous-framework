# Third-party licenses

Barkous itself is licensed under the [Apache License 2.0](LICENSE). It is an original work: see
[`NOTICE.md`](NOTICE.md).

Barkous does not copy or bundle the code of other libraries. Its jars hold only Barkous classes;
the libraries below are ordinary Maven dependencies. Gradle or Maven downloads each of them, with
its own license text, when an application is built. The lists give the versions of this release,
taken from the resolved Gradle classpaths; the links are given for reference.

> Keep this file up to date when a library is added, removed or upgraded
> (`gradle/libs.versions.toml` and the `build.gradle.kts` files of the modules).

## Files of other projects in this repository

| File | License | Copyright / source |
|---|---|---|
| `gradlew`, `gradlew.bat`, `gradle/wrapper/gradle-wrapper.jar` | Apache-2.0 | © 2015 the original authors, Gradle, https://gradle.org |
| `docs/supplemental-ui/js/vendor/mermaid.min.js` (Mermaid 13.0.0, unchanged; it holds the notices of the code it bundles) | MIT | © 2014-2026 Knut Sveidqvist, https://github.com/mermaid-js/mermaid |
| `docs/supplemental-ui/font/plus-jakarta-sans-*.woff2` (Plus Jakarta Sans, Latin, weights 500 to 800) | SIL Open Font License 1.1 | © 2020 The Plus Jakarta Sans Project Authors, https://github.com/tokotype/PlusJakartaSans |

Every other file of this repository was written for Barkous. The theme of the documentation
(`docs/supplemental-ui/`) comes from the sqidram brand, shared with other sqidram projects.

## Libraries used by the framework modules

Direct dependencies of `barkous-kernel`, `barkous-spring-boot-starter` and `barkous-archunit`.
The libraries of each starter feature (web, data, mongodb, security...) are published as
optional dependencies (Maven `<optional>`): an application only gets those of the features it
asks for. Lombok is only a compile-time tool (see below).

| Component | Version | License | Used by | Source |
|---|---|---|---|---|
| `com.github.ben-manes.caffeine:caffeine` | 3.3.1 | Apache-2.0 | starter | https://github.com/ben-manes/caffeine |
| `com.tngtech.archunit:archunit` | 1.5.1 | Apache-2.0 AND BSD-3-Clause (includes ASM) | archunit | https://github.com/TNG/ArchUnit |
| `org.jmolecules:jmolecules-cqrs-architecture` | 2.1.0 | Apache-2.0 | kernel | https://github.com/xmolecules/jmolecules/jmolecules-architecture/jmolecules-cqrs-architecture |
| `org.jmolecules:jmolecules-ddd` | 2.1.0 | Apache-2.0 | kernel | https://github.com/xmolecules/jmolecules/jmolecules-ddd |
| `org.jmolecules:jmolecules-events` | 2.1.0 | Apache-2.0 | kernel | https://github.com/xmolecules/jmolecules/jmolecules-events |
| `org.jmolecules:jmolecules-hexagonal-architecture` | 2.1.0 | Apache-2.0 | kernel | https://github.com/xmolecules/jmolecules/jmolecules-architecture/jmolecules-hexagonal-architecture |
| `org.jmolecules:jmolecules-onion-architecture` | 2.1.0 | Apache-2.0 | kernel | https://github.com/xmolecules/jmolecules/jmolecules-architecture/jmolecules-onion-architecture |
| `org.jmolecules.integrations:jmolecules-archunit` | 0.34.0 | Apache-2.0 | archunit | https://github.com/xmolecules/jmolecules-integrations/jmolecules-archunit |
| `org.jspecify:jspecify` | 1.0.1 | Apache-2.0 | kernel | https://jspecify.dev/ |
| `org.mapstruct:mapstruct` | 1.7.0 | Apache-2.0 | starter | https://mapstruct.org/mapstruct/ |
| `org.springframework:spring-web` | 7.1.1 | Apache-2.0 | starter | https://github.com/spring-projects/spring-framework |
| `org.springframework.boot:spring-boot-autoconfigure` | 4.2.1 | Apache-2.0 | starter | https://spring.io/projects/spring-boot |
| `org.springframework.boot:spring-boot-starter-batch-jdbc` | 4.2.1 | Apache-2.0 | starter | https://spring.io/projects/spring-boot |
| `org.springframework.boot:spring-boot-starter-data-cassandra` | 4.2.1 | Apache-2.0 | starter | https://spring.io/projects/spring-boot |
| `org.springframework.boot:spring-boot-starter-data-elasticsearch` | 4.2.1 | Apache-2.0 | starter | https://spring.io/projects/spring-boot |
| `org.springframework.boot:spring-boot-starter-data-jpa` | 4.2.1 | Apache-2.0 | starter | https://spring.io/projects/spring-boot |
| `org.springframework.boot:spring-boot-starter-data-mongodb` | 4.2.1 | Apache-2.0 | starter | https://spring.io/projects/spring-boot |
| `org.springframework.boot:spring-boot-starter-data-neo4j` | 4.2.1 | Apache-2.0 | starter | https://spring.io/projects/spring-boot |
| `org.springframework.boot:spring-boot-starter-data-redis` | 4.2.1 | Apache-2.0 | starter | https://spring.io/projects/spring-boot |
| `org.springframework.boot:spring-boot-starter-jackson` | 4.2.1 | Apache-2.0 | starter | https://spring.io/projects/spring-boot |
| `org.springframework.boot:spring-boot-starter-security-oauth2-client` | 4.2.1 | Apache-2.0 | starter | https://spring.io/projects/spring-boot |
| `org.springframework.boot:spring-boot-starter-security-oauth2-resource-server` | 4.2.1 | Apache-2.0 | starter | https://spring.io/projects/spring-boot |
| `org.springframework.boot:spring-boot-starter-validation` | 4.2.1 | Apache-2.0 | starter | https://spring.io/projects/spring-boot |
| `org.springframework.boot:spring-boot-starter-webmvc` | 4.2.1 | Apache-2.0 | starter | https://spring.io/projects/spring-boot |
| `org.springframework.cloud:spring-cloud-starter-openfeign` | 5.1.1 | Apache-2.0 | starter | https://projects.spring.io/spring-cloud |
| `org.springframework.modulith:spring-modulith-core` | 2.2.0 | Apache-2.0 | archunit | https://spring.io/projects/spring-modulith/spring-modulith-core |

## Transitive dependencies under another license than Apache-2.0

The dependencies above bring other libraries. Most of them are under Apache-2.0; these are not.
Each one is a permissive license (MIT, BSD), the weak copyleft EPL-2.0, or a choice that
includes one of them (for instance EPL-2.0 OR LGPL-2.1 for Logback). None of them is copied into
Barkous.

| Component | License |
|---|---|
| `ch.qos.logback:logback-classic` | EPL-2.0 OR LGPL-2.1 |
| `ch.qos.logback:logback-core` | EPL-2.0 OR LGPL-2.1 |
| `com.github.jnr:jnr-posix` | EPL-2.0 OR GPL-2.0 OR LGPL-2.1 |
| `com.github.jnr:jnr-x86asm` | MIT |
| `com.sun.istack:istack-commons-runtime` | BSD-3-Clause (EDL-1.0) |
| `io.lettuce:lettuce-core` | MIT |
| `jakarta.activation:jakarta.activation-api` | BSD-3-Clause (EDL-1.0) |
| `jakarta.annotation:jakarta.annotation-api` | EPL-2.0 OR GPL-2.0-with-classpath-exception |
| `jakarta.json:jakarta.json-api` | EPL-2.0 OR GPL-2.0-with-classpath-exception |
| `jakarta.persistence:jakarta.persistence-api` | EPL-2.0 OR BSD-3-Clause (EDL-1.0) |
| `jakarta.transaction:jakarta.transaction-api` | EPL-2.0 OR GPL-2.0-with-classpath-exception |
| `jakarta.xml.bind:jakarta.xml.bind-api` | BSD-3-Clause (EDL-1.0) |
| `org.antlr:antlr4-runtime` | BSD-3-Clause |
| `org.aspectj:aspectjweaver` | EPL-2.0 |
| `org.bouncycastle:bcprov-jdk18on` | MIT (Bouncy Castle Licence) |
| `org.checkerframework:checker-qual` | MIT |
| `org.eclipse.angus:angus-activation` | BSD-3-Clause (EDL-1.0) |
| `org.eclipse.parsson:parsson` | EPL-2.0 OR GPL-2.0-with-classpath-exception |
| `org.glassfish.jaxb:jaxb-core` | BSD-3-Clause (EDL-1.0) |
| `org.glassfish.jaxb:jaxb-runtime` | BSD-3-Clause (EDL-1.0) |
| `org.glassfish.jaxb:txw2` | BSD-3-Clause (EDL-1.0) |
| `org.hdrhistogram:HdrHistogram` | CC0-1.0 OR BSD-2-Clause |
| `org.ow2.asm:asm` | BSD-3-Clause |
| `org.ow2.asm:asm-analysis` | BSD-3-Clause |
| `org.ow2.asm:asm-commons` | BSD-3-Clause |
| `org.ow2.asm:asm-tree` | BSD-3-Clause |
| `org.ow2.asm:asm-util` | BSD-3-Clause |
| `org.reactivestreams:reactive-streams` | MIT-0 |
| `org.slf4j:jul-to-slf4j` | MIT |
| `org.slf4j:slf4j-api` | MIT |
| `redis.clients.authentication:redis-authx-core` | MIT |

## Used only to build and test (not in the jars)

Annotation processors (they run while the code compiles; their code is not in the jars):

| Component | Version | License | Used by | Source |
|---|---|---|---|---|
| `org.mapstruct:mapstruct-processor` | 1.7.0 | Apache-2.0 | archunit, example, kernel, starter | https://mapstruct.org/mapstruct-processor/ |
| `org.projectlombok:lombok` | 1.18.48 | MIT | archunit, example, kernel, starter | https://projectlombok.org |
| `org.projectlombok:lombok-mapstruct-binding` | 0.2.0 | MIT | archunit, example, kernel, starter | https://projectlombok.org |
| `org.springframework.boot:spring-boot-autoconfigure-processor` | 4.2.1 | Apache-2.0 | starter | https://spring.io/projects/spring-boot |
| `org.springframework.boot:spring-boot-configuration-processor` | 4.2.1 | Apache-2.0 | starter | https://spring.io/projects/spring-boot |

Test libraries:

| Component | Version | License | Used by | Source |
|---|---|---|---|---|
| `com.tngtech.archunit:archunit-junit5` | 1.5.1 | Apache-2.0 | archunit, kernel, starter | https://github.com/TNG/ArchUnit |
| `jakarta.persistence:jakarta.persistence-api` | 3.2.0 | EPL-2.0 OR BSD-3-Clause (EDL-1.0) | archunit | https://github.com/jakartaee/persistence |
| `org.springframework.batch:spring-batch-test` | 6.1.1 | Apache-2.0 | starter | https://projects.spring.io/spring-batch |
| `org.springframework.boot:spring-boot-starter-data-cassandra-test` | 4.2.1 | Apache-2.0 | starter | https://spring.io/projects/spring-boot |
| `org.springframework.boot:spring-boot-starter-data-elasticsearch-test` | 4.2.1 | Apache-2.0 | starter | https://spring.io/projects/spring-boot |
| `org.springframework.boot:spring-boot-starter-data-jpa-test` | 4.2.1 | Apache-2.0 | starter | https://spring.io/projects/spring-boot |
| `org.springframework.boot:spring-boot-starter-data-mongodb-test` | 4.2.1 | Apache-2.0 | starter | https://spring.io/projects/spring-boot |
| `org.springframework.boot:spring-boot-starter-data-neo4j-test` | 4.2.1 | Apache-2.0 | starter | https://spring.io/projects/spring-boot |
| `org.springframework.boot:spring-boot-starter-data-redis-test` | 4.2.1 | Apache-2.0 | starter | https://spring.io/projects/spring-boot |
| `org.springframework.boot:spring-boot-starter-test` | 4.2.1 | Apache-2.0 | archunit, kernel, starter | https://spring.io/projects/spring-boot |
| `org.springframework.boot:spring-boot-starter-webmvc-test` | 4.2.1 | Apache-2.0 | starter | https://spring.io/projects/spring-boot |
| `org.springframework.boot:spring-boot-testcontainers` | 4.2.1 | Apache-2.0 | starter | https://spring.io/projects/spring-boot |
| `org.springframework.data:spring-data-cassandra` | 5.2.1 | Apache-2.0 | archunit | https://projects.spring.io/spring-data-cassandra/ |
| `org.springframework.data:spring-data-elasticsearch` | 6.2.1 | Apache-2.0 | archunit | https://github.com/spring-projects/spring-data-elasticsearch |
| `org.springframework.data:spring-data-mongodb` | 5.2.1 | Apache-2.0 | archunit | https://spring.io/projects/spring-data-mongodb |
| `org.springframework.data:spring-data-neo4j` | 8.2.1 | Apache-2.0 | archunit | https://projects.spring.io/spring-data-neo4j |
| `org.springframework.data:spring-data-redis` | 4.2.1 | Apache-2.0 | archunit | https://spring.io/projects/spring-data-redis |
| `org.springframework.modulith:spring-modulith-api` | 2.2.0 | Apache-2.0 | archunit | https://spring.io/projects/spring-modulith/spring-modulith-api |
| `org.springframework.security:spring-security-test` | 7.2.1 | Apache-2.0 | starter | https://spring.io/projects/spring-security |
| `org.testcontainers:testcontainers-cassandra` | 2.0.5 | MIT | starter | https://java.testcontainers.org |
| `org.testcontainers:testcontainers-elasticsearch` | 2.0.5 | MIT | starter | https://java.testcontainers.org |
| `org.testcontainers:testcontainers-junit-jupiter` | 2.0.5 | MIT | starter | https://java.testcontainers.org |
| `org.testcontainers:testcontainers-mongodb` | 2.0.5 | MIT | starter | https://java.testcontainers.org |
| `org.testcontainers:testcontainers-neo4j` | 2.0.5 | MIT | starter | https://java.testcontainers.org |

Build tools: Gradle (Apache-2.0), Spotless (Apache-2.0), google-java-format (Apache-2.0),
JaCoCo (EPL-2.0), SonarScanner for Gradle (LGPL-3.0), OWASP Dependency-Check (Apache-2.0).
CI tools: gitleaks (MIT), Semgrep (LGPL-2.1), diff-cover (Apache-2.0), cloudflared (Apache-2.0).
They are not part of Barkous.

## Documentation site (`docs/`, not in the jars)

The site is built with Node.js packages, downloaded by `npm ci` from `docs/package-lock.json`.
They are not part of Barkous and are not in the repository.

| Component | Version | License | Source |
|---|---|---|---|
| Antora (`@antora/cli`, `@antora/site-generator`) | 3.2.3 | MPL-2.0 | https://antora.org |
| Antora Lunr extension (search) | 1.0.0-alpha.13 | MPL-2.0 (includes Lunr.js, MIT) | https://gitlab.com/antora/antora-lunr-extension |
| Antora default UI (downloaded while the site is built) | stable | MPL-2.0 | https://gitlab.com/antora/antora-ui-default |

## Example application (`example/student`)

The example is not published. Besides the framework modules, it uses:

| Component | Version | License | Used by | Source |
|---|---|---|---|---|
| `org.postgresql:postgresql` | 42.7.15 | BSD-2-Clause | example | https://jdbc.postgresql.org |
| `org.springframework.boot:spring-boot-docker-compose` | 4.2.1 | Apache-2.0 | example | https://spring.io/projects/spring-boot |
| `org.springframework.modulith:spring-modulith-docs` | 2.2.0 | Apache-2.0 | example | https://spring.io/projects/spring-modulith/spring-modulith-docs |
| `org.springframework.modulith:spring-modulith-events-api` | 2.2.0 | Apache-2.0 | example | https://spring.io/projects/spring-modulith/spring-modulith-events/spring-modulith-events-api |
| `org.springframework.modulith:spring-modulith-events-jackson` | 2.2.0 | Apache-2.0 | example | https://spring.io/projects/spring-modulith/spring-modulith-events/spring-modulith-events-jackson |
| `org.springframework.modulith:spring-modulith-events-jpa` | 2.2.0 | Apache-2.0 | example | https://spring.io/projects/spring-modulith/spring-modulith-events/spring-modulith-events-jpa |

Its `compose.yaml` starts container images (PostgreSQL, Keycloak, Elasticsearch...), each under
its own license.
