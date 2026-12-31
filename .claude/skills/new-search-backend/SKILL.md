---
name: new-search-backend
description: Add a search backend to Barkous for a new storage (a new database or search engine), or change an existing one (JPA, MongoDB, Elasticsearch, Neo4j, Cassandra, Redis). The skill covers the SearchBackend and its factory, the auto-configuration, the optional Gradle feature, the SearchBackendContract test on a real server with Testcontainers, the licences and the docs. Use it when the maintainer asks to support search on another storage or to add an operator or a capability to a backend.
---

# Add a search backend

`CLAUDE.md` says: search code stays storage-neutral in the kernel. Each storage only adds a
`SearchBackend`. A backend passes `SearchBackendContract` on a real server (Testcontainers). A test
that needs a capability the backend does not have is skipped, never weakened.

The Redis backend is the smallest one: copy its shape.

```
barkous-spring-boot-starter/src/main/java/com/sqidram/barkousframework/data/redis/
  BarkousRedisSearchAutoConfiguration.java
  RedisSearchBackend.java
  RedisSearchFactory.java
  package-info.java
barkous-spring-boot-starter/src/test/java/com/sqidram/barkousframework/data/redis/
  RedisContractTest.java
```

## 1. The kernel stays as it is

`barkous-kernel/.../kernel/search/SearchBackend.java` is the port. Do not add storage code to the
kernel. If the new storage needs a new idea (an operator, a capability), add it to the kernel in a
storage-neutral way, add it to `SearchCapabilities`, and add a contract test for it (step 4).

## 2. The backend

New package `com.sqidram.barkousframework.data.<store>`, with a `package-info.java` (one-line doc,
`@NullMarked`).

- `<Store>SearchBackend implements SearchBackend<T>`:
  - `name()`: the storage name;
  - `capabilities()`: say exactly what the storage can do (operators, `or`, `not`, `sort`,
    `total`, `distinctValues`). Do not claim a capability the storage cannot run;
  - `search(SearchQuery, PageQuery)`: translate the query. Refuse what cannot run with
    `InvalidSearchQueryException`, never by ignoring it in silence.
- `<Store>SearchFactory`: builds a backend for a read model, with the limits of
  `BarkousSearchProperties`.
- Check that a `@Queryable` field exists on the stored model, and that the storage can search it
  (an index, a keyword field...). Fail at startup with a clear message that names the field. The
  example has messages like this.

## 3. Switch it on by itself

- `Barkous<Store>SearchAutoConfiguration`: `@AutoConfiguration(after = ...)`,
  `@ConditionalOnClass`, `@ConditionalOnBean` on the Spring Data template, and a
  `@ConditionalOnMissingBean` factory bean. No `@ComponentScan`.
- Add the class to
  `src/main/resources/META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports`.
- `barkous-spring-boot-starter/build.gradle.kts`:
  - add the feature name to `features`;
  - add `"<store>Api"(libs.spring.boot.starter.data.<store>)`;
  - add the starter and its `...-test` starter to `testImplementation`.
- `gradle/libs.versions.toml`: the new libraries, with no version when the Spring Boot BOM gives it.

## 4. The contract test

`<Store>ContractTest extends SearchBackendContract<...>`, like `RedisContractTest`:

- `@Data<Store>Test` (or the closest slice), `@ImportAutoConfiguration` of the new
  auto-configuration, `@Testcontainers(disabledWithoutDocker = true)`.
- A `@Container @ServiceConnection` with a **pinned** image tag (`redis:8.0`, never `latest`).
- A stored model of the books, and `store`, `searcher` and `titleOf`.
- Raise the driver timeouts when the server is slow to start on the CI (the Cassandra test uses
  `spring.cassandra.request.timeout=30s`).
- Add tests for what only this storage does, for example a refused field.

The contract uses `assumeThat(capabilities()...)`. A test that needs a missing capability is
skipped. Never override or weaken a contract test to make it pass.

Docker must run: `./gradlew :barkous-spring-boot-starter:test --tests '*<Store>ContractTest'`.
Check in the report that the tests **ran** and were not all skipped.

## 5. Licences and docs

- `THIRD-PARTY-LICENSES.md`: the new libraries, their versions (from the resolved classpath) and
  their licences (see the `dependency-update` skill).
- `docs/en` and `docs/fr` (see the `docs-page` skill):
  - `search-backends.adoc`: a row in "What each storage can run", a `== <Store>` section, the
    factory in "The factories";
  - `features.adoc`: the new feature and its auto-configuration class;
  - `configuration.adoc`: any new property.
- The naming table of `CLAUDE.md` and `namingConventions()` if the storage has its own model
  name (`...Document`, `...Node`, `...Row`, `...Hash`). In that case, follow the `new-arch-rule`
  skill.

## 6. Check

Run the `verify` skill with Docker running. The CI build job has 40 minutes: a new container adds
time, so say how long the contract test took.
