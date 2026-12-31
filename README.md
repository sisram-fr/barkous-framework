<a id="readme-top"></a>
[![Quality gate][sonarqube-shield]][sonarqube-url]
[![Build Status][jenkins-shield]][jenkins-url]
[![License: Apache 2.0][license-shield]][license-url]

<div align="center">
  <a href="https://github.com/sisram-fr/barkous-framework">
    <img src="images/barkous-framework-logo.png" alt="Logo" width="200" height="200">
  </a>

<h3 align="center">Barkous Framework</h3>

  <p align="center">
    A Spring Boot base for business applications built with DDD, hexagonal architecture and CQRS.
    <br />
    <a href="https://github.com/sisram-fr/barkous-framework/issues/new?labels=bug">Report a bug</a>
    ·
    <a href="https://github.com/sisram-fr/barkous-framework/issues/new?labels=enhancement">Request a feature</a>
  </p>
</div>

[![Java][java]][java-url] [![Gradle][gradle]][gradle-url] [![SpringBoot][spring-boot]][spring-boot-url] [![SpringSecurity][spring-security]][spring-security-url]

## What is Barkous?

Barkous gives a Spring Boot application everything it needs to follow the
[Explicit Architecture](https://herbertograca.com/2017/11/16/explicit-architecture-01-ddd-hexagonal-onion-clean-cqrs-how-i-put-it-all-together/):

- **DDD building blocks**: aggregates, value objects, typed identifiers, domain events, domain
  services that stay plain Java.
- **CQRS**: commands and queries sent through a bus to their handler, in a transaction.
- **Architecture checks**: ArchUnit rules that fail the build when a layer depends on the wrong one.
- **Ready-made features**: REST errors, paging, safe search, security with any identity provider,
  REST clients and batches. Each one switches on by itself.
- **Ready-made CRUD** for the simple parts of an application.

## Modules

| Module | What it contains |
|--------|------------------|
| `barkous-kernel` | Plain Java, no Spring. DDD and CQRS types, paging, search, errors. Your domain depends only on this. |
| `barkous-spring-boot-starter` | The Spring side: one auto-configuration per feature. |
| `barkous-archunit` | The architecture rules and the Spring Modulith strategy, for your tests. |
| `example/student` | A complete example application: students, courses, grades and report cards. See its [README](example/README.md). |

## Quick start

Add the starter with the features you need, one declaration per feature (Gradle):

```kotlin
dependencies {
    val barkous = "com.sqidram.barkousframework:barkous-spring-boot-starter:<version>"
    implementation(barkous) { capabilities { requireFeature("web") } }
    implementation(barkous) { capabilities { requireFeature("data") } }
    implementation(barkous) { capabilities { requireFeature("security") } }

    testImplementation("com.sqidram.barkousframework:barkous-archunit:<version>")
    testImplementation("org.springframework.modulith:spring-modulith-core")
}
```

With Maven, add the Spring Boot starters of the features you use (`spring-boot-starter-webmvc`,
`spring-boot-starter-data-jpa`...): the starter switches on what it finds.

Barkous runs on Spring Boot 4.2 and Java 25.

| Feature | Library | What you get |
|---------|---------|--------------|
| always | | `CommandBus`, `QueryBus`, `DomainEventPublisher`, domain services (jMolecules `@Service`) as beans |
| `web` | Spring MVC | error answers, `PageQuery` parameters, `CrudRestController` |
| `data` | Spring Data JPA | safe search on JPA (`JpaSearchFactory`), `JpaCrudService` |
| `mongodb` | Spring Data MongoDB | safe search on documents (`MongoSearchFactory`) |
| `elasticsearch` | Spring Data Elasticsearch | safe search on a search engine (`ElasticsearchSearchFactory`) |
| `neo4j` | Spring Data Neo4j | safe search on the nodes of a graph (`Neo4jSearchFactory`) |
| `cassandra` | Spring Data Cassandra | search by key and index on wide columns (`CassandraSearchFactory`) |
| `redis` | Spring Data Redis | search by exact value on hashes (`RedisSearchFactory`) |
| `security` | OAuth2 resource server | JWT check, identity provider presets, `@PreAuthorize` |
| `restClient` | OpenFeign | token relay, error decoding |
| `oauth2Client` | OAuth2 client | application tokens for the REST clients |
| `batch` | Spring Batch | job launcher, job summaries, exit codes |

No `@ComponentScan` is needed.

## How to build an application

[`example/`](example/README.md) is a complete application: a school that enrolls students, keeps
the catalog of courses, records grades and computes report cards. Its README explains each part
with diagrams. This section gives the main ideas.

### One package per business module

Each direct sub-package of the application is a **module**: `student`, `grading`, `course`... A
module has a public part, that other modules may use, and an `internal` part, that only the module
itself uses:

```
com.example.order
├── OrderCatalog              public API, only when other modules must call it
├── domain                    plain Java
│   ├── aggregate             public: the aggregates and their typed ids
│   ├── valueobject           public
│   ├── event                 public: other modules listen to these events
│   ├── service               domain services, hidden
│   └── repository            repository ports, hidden
└── internal                  hidden
    ├── application           command, query, listener, port...
    ├── persistence           entity, repository, adapter
    └── web                   controller
```

The `platform` module holds the shared technical code (configuration, clock...). Every module may
use it; it does not know the business modules.

### Inside a module: the rings

```mermaid
flowchart LR
    C["Controller<br/>(infrastructure)"] -->|"CommandBus / QueryBus"| H["Handler<br/>(application)"]
    H --> D["Aggregate + domain service<br/>(domain, plain Java)"]
    H --> R["Repository port<br/>(domain)"]
    A["JPA adapter<br/>(infrastructure)"] -.->|implements| R
```

- The domain is plain Java: aggregates, value objects, events, domain services (jMolecules
  `@Service`, declared as beans by Barkous) and repository ports.
- The application ring holds the commands, queries, their handlers and the event listeners. A
  handler runs in a transaction.
- The infrastructure holds the controllers, JPA entities and adapters.
- Simple reference data uses the ready-made CRUD (`JpaCrudService`, `CrudRestController`).

### How modules talk to each other

There are three ways. Pick the one that fits, in this order:

```mermaid
flowchart LR
    student -- "1. event<br/>StudentEnrolledEvent" --> grading
    grading -- "2. call<br/>CourseCatalog" --> course
    course -. "3. reversed port<br/>CourseDeletionCheck" .-> grading
```

| Way | When | How |
|-----|------|-----|
| **1. Event** | A module tells that something happened. It does not know who reacts. | The event lives in `domain.event` of the module that publishes it. The other module reacts in an `@ApplicationModuleListener`. |
| **2. Call** | A module needs an answer now. | The called module offers an interface in its root package (`CourseCatalog`), marked `@ApplicationRing`. |
| **3. Reversed port** | A module needs an answer from modules that depend on it. | It declares an interface in its root package (`CourseDeletionCheck`); the other modules implement it. No cycle. |

Some rules hold for the three ways:

- **No cycle**: if `grading` uses `course`, then `course` must not use `grading`. Use an event or a
  reversed port to go the other way.
- **Ids, not objects**: an aggregate keeps the typed id of an aggregate of another module
  (`StudentId`), never the object itself, and never a JPA relation across modules.
- **Events are not lost**: with the Spring Modulith event publication registry, each event is
  stored in the database, in the same transaction as the change. It stays there until every
  listener has handled it, and is sent again after a crash.
- **An event belongs to the module that publishes it**, never to the module that listens. A new
  listener must not change the publisher.

## Check the architecture

Two tests check the whole application on every build. Add them to your tests:

```kotlin
testImplementation("com.sqidram.barkousframework:barkous-archunit:<version>")
testImplementation("org.springframework.modulith:spring-modulith-core")
```

**ArchUnit** checks the rings and the names inside each module:

```java
@AnalyzeClasses(packages = "com.example", importOptions = ImportOption.DoNotIncludeTests.class)
class ArchitectureTest {
    @ArchTest static final ArchRule barkous = BarkousArchitectureRules.all();

    // Optional: keep each library in the adapters that wrap it
    @ArchTest static final ArchRule jpa =
            BarkousArchitectureRules.libraryOnlyIn("jakarta.persistence..", "..internal.persistence..");
}
```

Mark your packages with the jMolecules rings (`@DomainRing`, `@ApplicationRing`,
`@InfrastructureRing`) in `package-info.java`. The rules then check that:

- the rings only depend inward (domain, then application, then infrastructure); a ring put on
  `domain` also covers `domain.aggregate`, `domain.service`...;
- the domain uses no Spring, JPA, Jackson...;
- the application uses no infrastructure library;
- adapters go through ports: a controller (`@PrimaryAdapter`) never calls a `@SecondaryAdapter`;
- no class calls a controller;
- the `internal` packages of a module are only used by that module;
- the `platform` module does not depend on the business modules;
- commands, queries and events are immutable;
- handlers live in the application ring;
- the jMolecules DDD rules hold (aggregates reference each other by id...);
- the naming convention below holds.

Put the public API of a module in `@ApplicationRing`: without a ring, the rules cannot see that a
domain calls it.

**[Spring Modulith](https://spring.io/projects/spring-modulith)** checks the modules: no cycle, and
a module only uses the public part of another one. Tell it which part is public with the Barkous
strategy, in `application.yaml`:

```yaml
spring.modulith.detection-strategy: com.sqidram.barkousframework.archunit.BarkousModuleDetectionStrategy
```

With it, the public part of a module is its root package, `domain.aggregate`, `domain.valueobject`
and `domain.event`, and the `platform` module is fully open. You do not need any `@NamedInterface`.

```java
class ModularityTest {
    static final ApplicationModules MODULES = ApplicationModules.of(MyApplication.class);

    @Test void modulesRespectTheirBoundaries() { MODULES.verify(); }

    // Diagrams of the modules in build/spring-modulith-docs
    @Test void writeTheModuleDocumentation() { new Documenter(MODULES).writeDocumentation(); }
}
```

The two tools work together: ArchUnit sees inside a module, Spring Modulith sees between modules.
The [example](example/README.md#what-the-build-checks) lists the mistakes each one catches.

### Naming convention

The package tells what a class is; a class with a technical role ends with that role.
`BarkousArchitectureRules.namingConventions()` checks it on every build:

| Kind | Package | Name |
|------|---------|------|
| Aggregate root | `domain.aggregate` | business noun: `Student` |
| Value object | `domain.valueobject` | business noun: `Email`, `Grade` |
| Domain event | `domain.event` | `...Event` |
| Domain service | `domain.service` | `...Service` |
| Repository (port) | `domain.repository` | `...Repository` |
| Command and its handler | `application.command` | `...Command`, `...Handler` |
| Query and its handler | `application.query` | `...Query`, `...Handler` |
| Event listener | `application.listener` | `...Listener` |
| Secondary adapter | `...adapter` | `...Adapter` |
| JPA entity | `persistence.entity` | `...Entity` |
| MongoDB or Elasticsearch document | `persistence.document` | `...Document` |
| Neo4j node | `persistence.node` | `...Node` |
| Cassandra row | `persistence.row` | `...Row` |
| Redis hash | `persistence.hash` | `...Hash` |

## REST APIs

**Paging**: `?page=0&size=20&sort=name,desc`. The `sort` parameter can be repeated. A list is
answered with:

```json
{
  "content": [ { "id": "...", "name": "Ada Lovelace" } ],
  "page": { "number": 0, "size": 20, "totalElements": 1, "totalPages": 1 },
  "sort": [ { "property": "name", "direction": "DESC" } ]
}
```

**Search**: `?q=name:startWith:Al,credits:gte:5:or`, that is `field:operator:value[:logic]`.

- Operators: `eq`, `like`, `contains`, `startWith`, `endWith`, `gt`, `gte`, `lt`, `lte`.
- Logic: `and` (default), `andNot`, `or`, `orNot`.
- A value holds any character except `,` and `:` (`email:eq:ada@example.org`). A query that does
  not follow the form gets a 400: it is never read as "no filter".
- Only `@Queryable` fields can be searched and sorted. `@Queryable(operators = ...)` limits the
  operators, `@Queryable(sortable = false)` forbids sorting. Anything else gets a 400.
- Limits: `barkous.search.max-criteria` (10), `max-value-length` (100), `max-page-size` (100).

The search contract belongs to the read model, not to the storage. Put `@Queryable` on the
`@QueryModel` record that clients see. `path` tells where a value is stored when the name differs
(`@Queryable(path = "teacher.name") String teacherName`). A ready-made CRUD entity
(`PersistentEntity`) is its own read model, so it may carry `@Queryable` too. The rule
`queryableFieldsDescribeAReadModel()` refuses it anywhere else.

```mermaid
flowchart LR
    Q["?q=name:startWith:Al"] --> S["SearchSchema of StudentView<br/>kernel: whitelist, types, limits"]
    S --> SQ["SearchQuery<br/>checked and typed"]
    SQ --> B{"SearchBackend"}
    B --> J["JPA<br/>Specification"]
    B --> MO["MongoDB<br/>Criteria"]
    B --> ES["Elasticsearch<br/>Query DSL"]
    B --> N["Neo4j<br/>Cypher"]
    B --> C["Cassandra<br/>CQL, no ALLOW FILTERING"]
    B --> R["Redis<br/>secondary indexes"]
    B --> M["InMemory<br/>tests, reference"]
```

- The kernel reads, checks and converts the query (`SearchSchema`). A `SearchBackend` only
  translates it for one storage. Each backend tells what it can run (`SearchCapabilities`): a
  query that needs more gets a 400, and the `search-fields` answer only lists what is allowed.
- A `Searcher` joins the two. Create it once, at startup: a `@Queryable` field that the storage
  cannot answer stops the application (unknown path, other type, operator the storage cannot run,
  and the checks of each storage below).
- Each storage has its factory bean, with the same use:
  `searches.searcher(StudentView.class, StudentDocument.class)`. With JPA, the repository is
  given too: `searches.searcher(StudentView.class, repository, StudentEntity.class)`.
- `search(filter, page)` answers a page with a total. `scroll(filter, cursor)` answers the next
  results and a cursor, without total: it works with every storage, and it is the only way with
  Cassandra.
- In plain Java tests, `InMemorySearchBackend` runs the same queries on a list. It is the
  reference behaviour: the same contract test (`SearchBackendContract`) runs on every backend,
  against a real server in Docker.

| Storage | Operators | `or` / `not` | Sort | Autocomplete | Paging | Checked at startup |
|---------|-----------|--------------|------|--------------|--------|--------------------|
| JPA | all | yes | yes | yes | page and total | path and type, through embedded values and to-one relations |
| MongoDB | all | yes | yes | yes | page and total | path and type |
| Elasticsearch | all | yes | yes | yes (total exact up to 40,000) | page and total | path and type; a searched text is a `Keyword` field; no `Nested` field |
| Neo4j | all | yes | yes | yes | page and total | path and type; properties of the node only, no relationship |
| Cassandra | `eq`, `gt`, `gte`, `lt`, `lte` | no | no | no | cursor only | path and type; each column is a key or has an index (SAI); a partition key only takes `eq` |
| Redis | `eq` | no | no | no | page and total | path and type; each property is `@Indexed` |

Text operators behave the same everywhere: `eq` is exact; `contains`, `startWith` and `endWith`
ignore case and take `%` and `_` as plain text; `like` keeps case and its `%` and `_` wildcards. A
condition on a missing value is false, even when negated.

A read model can live in another storage than the data it copies: the `directory` module of the
example keeps the students in Elasticsearch, fed by the events of the student module.

**Errors** always have the same JSON body (`ErrorPayload`, with a correlation id also written in
the logs):

| Status | When |
|--------|------|
| 400 | invalid input, wrong search, refused business rule (`DomainException`) |
| 401 / 403 | no valid token / missing role |
| 404 | `NotFoundException` |
| 500 / 503 | technical error (`InfrastructureException`), details stay in the logs |

### Database sessions: open-in-view is off

Spring Boot turns on `spring.jpa.open-in-view` by default. It keeps the database session open
until the HTTP answer is written, so a lazy relation can still be loaded in the controller or by
Jackson. Barkous turns it off, because it:

- runs hidden SQL queries outside any transaction, often one per row (N+1);
- keeps a pooled connection for the whole request, even during a slow remote call;
- hides code that only works by chance.

Every read and write already runs in a transaction, which closes before the controller maps the
result:

```mermaid
sequenceDiagram
    participant C as Controller
    participant B as Bus or CRUD service
    participant DB as Database

    C->>B: command, query or CRUD call
    Note over B,DB: transaction open
    B->>DB: SQL
    DB-->>B: rows
    Note over B,DB: transaction closed
    B-->>C: view or entity (detached)
    C->>C: map to JSON, no SQL here
```

- **Commands and queries**: the bus opens the transaction (read-only for a query). The read model
  returns views (records), not JPA entities.
- **Ready-made CRUD**: `JpaCrudService` opens the transaction itself (read-only for the reads), so
  a subclass needs no `@Transactional`. The entity leaves the service detached:
  - a lazy relation read by the mapper must be loaded first. List it in `fetchedRelations()`, and
    add `@BatchSize` on it so a page loads it in one query, not one query per row:

    ```java
    @Override
    protected Set<String> fetchedRelations() {
        return Set.of("topics");
    }
    ```

    A lazy relation that is not listed fails with `LazyInitializationException` (a 500 answer);
  - `PUT` and `PATCH` save a detached entity in a new transaction (JPA `merge`). `PATCH` reads it
    first, in another transaction: add a `@Version` field to refuse a change made by someone else
    in between.

An application can still set `spring.jpa.open-in-view: true`, but it should not need it.

## Security

Security is **on by default**: the application is an OAuth2 resource server and every request needs
a valid JWT, except `barkous.security.public-paths`. A web application without the security feature
refuses to start.

Any OpenID Connect provider works. Keycloak is the one recommended by Sqidram.

```yaml
spring.security.oauth2.resourceserver.jwt:
  issuer-uri: https://idp.example.com/realms/my-realm
  audiences: my-api
barkous.security.identity-provider:
  type: keycloak      # keycloak | entra-id | generic
  client-id: my-api   # Keycloak: also reads the roles of this client
```

| Type | User name from | Roles from |
|------|----------------|------------|
| `keycloak` | `preferred_username`, `email`, `sub` | `realm_access.roles`, `resource_access.<client-id>.roles` |
| `entra-id` | `preferred_username`, `upn`, `email`, `oid`, `sub` | `roles` |
| `generic` | `email`, `preferred_username`, `username`, `sub` | `roles` |

Change the claims with `principal-claims` and `roles-claims`, or declare your own
`IdentityProviderProfile` bean. If your users and rights live in your own system, implement the
`UserDirectory` port.

In code: `@PreAuthorize("hasRole('STUDENT_ADMIN')")` and
`@AuthenticationPrincipal AuthenticatedUser user`.

**Without security**: `barkous.security.enabled=false` is only accepted with the `local`, `dev` or
`test` profile. Every request then runs as `barkous.security.dev-user`.

**CORS**: no origin is allowed by default. List the web applications that may call the API:

```yaml
barkous.security.cors:
  allowed-origins: https://app.example.com,http://localhost:5173   # scheme://host[:port]
  allowed-origin-patterns: https://*.example.com                    # sub-domains of one domain
```

The application refuses to start when an origin is `*` or `null`, has a path or a trailing slash,
or when a pattern matches every site. With `allow-credentials: true`, `*` is also refused in
`allowed-headers`, `allowed-methods` and `exposed-headers`.

**A public API** that any web site may call says it on purpose:

```yaml
barkous.security.cors:
  allow-any-origin: true   # Access-Control-Allow-Origin: *
```

It is safe for an API that uses Bearer tokens: the browser never sends the token by itself. It is
refused with `allow-credentials: true` and with a list of origins, and a warning is logged at
startup.

**Calling other services**: the `restClient` feature sends the token of the current user with each
Feign call. Outside a user request (a batch), add `oauth2Client` and set
`barkous.rest-client.oauth2.client-registration-id` to a `client_credentials` registration.

## Run the example

See [`example/README.md`](example/README.md#run-it): Docker starts PostgreSQL, Elasticsearch and
Keycloak, and a
few `curl` commands go from a new course to a report card.

## Build

You need a JDK 17 or later to start Gradle. The project is built with Java 25, downloaded
automatically if needed.

```sh
./gradlew build           # compile, tests, architecture rules, format check
./gradlew spotlessApply   # format the code
```

Docker must run for the full build. The search backends are tested on real MongoDB,
Elasticsearch, Neo4j, Cassandra and Redis servers (Testcontainers), and the API tests of the
example use Elasticsearch. Without Docker, the backend tests are skipped and the example API tests
fail.

## Continuous integration

GitHub Actions check every pull request and every push to `develop` and `main`:

```mermaid
flowchart LR
    PR["Pull request<br/>to develop or main"] --> B["Build<br/>format, tests, coverage,<br/>Semgrep, new dependencies"]
    PR --> S["Secrets<br/>gitleaks on the new commits"]
    B --> R["Quality report<br/>run summary + PR comment"]
    B --> G{"CI gate"}
    S --> G
    G -->|"all green"| M["Merge"]
```

| Workflow | Job | What it checks | Blocks |
|----------|-----|----------------|--------|
| Build | Format | `./gradlew spotlessCheck` (fix with `spotlessApply`) | yes |
| Build | Build and tests | `./gradlew build`: tests, integration tests, architecture rules; the storage backends and the example run on real servers in Docker (Testcontainers) | yes |
| Build | Coverage of the new code | pull request only: 80% of the changed lines are tested ([diff-cover](https://github.com/Bachmann1234/diff_cover)) | yes |
| Build | Static analysis | [Semgrep](https://semgrep.dev): Java, FindSecBugs, secrets, OWASP Top 10, GitHub Actions rules | new ERROR and WARNING findings only |
| Build | SonarQube | push to `develop` only: static analysis, coverage and quality gate on the project's SonarQube server ([see below](#sonarqube)) | no, a section of the quality report |
| Build | New dependencies | pull request of a public repository: no dependency with a high vulnerability | yes |
| Build | Quality report | joins every result in the run summary and in one pull request comment | no |
| Secrets | gitleaks | the commits of each push, on every branch, and of each pull request | yes |
| CI gate | CI gate | the branch name, then waits for every other check | yes |
| Security | every Monday | gitleaks on the whole history, full Semgrep report | yes |
| Security | Known vulnerabilities | OWASP Dependency-Check, fails from CVSS 7; on each push to `develop` and `main`, and every Monday | yes |

### Branches and pull request rules

```mermaid
gitGraph
    commit
    branch develop
    commit
    branch feat/search-limit
    commit
    commit
    checkout develop
    merge feat/search-limit
    checkout main
    merge develop tag: "release"
```

- `develop` is the default branch: every change goes there first, through a pull request.
- `main` holds the released versions: it only gets a pull request from `develop` (or a `hotfix/`
  branch).
- `develop` and `main` only change through a pull request. They cannot be deleted or force-pushed.
- The branch is named `<type>/<description>`, in lower case. Types: `feat`, `fix`, `hotfix`,
  `chore`, `docs`, `refactor`, `test`, `perf`, `ci`, `build`, `release`. For instance:
  `fix/search-limit`. Dependabot branches, and `develop` to `main`, are accepted as they are.
- The only required check is **CI gate**. It waits for all the other checks and fails when one of
  them fails, so a new workflow is required without changing the rules.
- Every review comment must be resolved. Merge with squash or rebase: the history stays linear.

These rules live in [`.github/rulesets/`](.github/rulesets/), one file per branch. Import them once
in **Settings > Rules > Rulesets > New ruleset > Import a ruleset**, or with the GitHub CLI:

```sh
gh api repos/sisram-fr/barkous-framework/rulesets --method POST --input .github/rulesets/develop.json
gh api repos/sisram-fr/barkous-framework/rulesets --method POST --input .github/rulesets/main.json
```

Rulesets are free on public repositories (a private repository needs a paid plan).

### SonarQube

The SonarQube server is the Community edition: it analyses one branch only, so it runs on each push
to `develop`, after the merge. Pull requests keep Semgrep. The server is behind Cloudflare Access:
the job opens a local tunnel with `cloudflared access tcp` and a service token, then runs
`./gradlew sonar` with the classes and JaCoCo reports of the build. Both steps live in the action
[`.github/actions/sonarqube`](.github/actions/sonarqube/action.yml). When a secret is missing (a
fork, Dependabot), the analysis is skipped.

The README badge shows the quality gate of `develop`. GitHub cannot fetch the badge of SonarQube
behind Cloudflare Access, so the build reads the quality gate through the tunnel. Then the job
**Quality gate badge** draws `quality-gate.svg` and pushes it to the `badges` branch. That branch
holds this file only. The job may write to the repository, so it gets no secret.

The SonarQube section of the quality report gives the result of the quality gate, the failed
conditions, the main measures (issues, security hotspots, coverage, duplications, lines of code)
and a link to the dashboard. It never blocks.

Set up in **Settings > Secrets and variables > Actions**:

| Name | Kind | Value |
|------|------|-------|
| `SONAR_CI_HOSTNAME` | variable | the host name protected by the Cloudflare Access service token (a URL such as `https://sonar.example.org/` also works) |
| `CF_ACCESS_CLIENT_ID` | secret | Client ID of the Cloudflare service token |
| `CF_ACCESS_CLIENT_SECRET` | secret | Client Secret of the Cloudflare service token |
| `SONAR_TOKEN` | secret | a SonarQube *Project Analysis Token* for the project key set in `build.gradle.kts` |

### Reports and false positives

- Every report is kept as an artifact of the run. When the repository is public, Semgrep and OWASP
  also appear in the **Security** tab (code scanning is free for public repositories only).
- Semgrep: skip a file in `.semgrepignore`; a false positive gets a `nosemgrep` comment with the
  reason.
- gitleaks: local test data is allowed in `.gitleaks.toml`; an old secret, already revoked, goes in
  `.gitleaksignore` with its fingerprint; a false positive gets a `gitleaks:allow` comment.
- OWASP needs a free [NVD API key](https://nvd.nist.gov/developers/request-an-api-key) in the
  `NVD_API_KEY` secret of the repository. False positives go in
  `config/dependency-check-suppressions.xml`, with a reason.

Locally:

```sh
gitleaks git . --config .gitleaks.toml
pipx install semgrep==1.190.0
semgrep scan --config p/default --config p/java --config p/findsecbugs --config p/secrets \
  --config p/owasp-top-ten --metrics=off
NVD_API_KEY=... ./gradlew dependencyCheckAggregate --no-configuration-cache --no-parallel   # report in build/reports/dependency-check
```

Actions are pinned by commit SHA; Dependabot keeps them and the dependencies up to date.

## Contributing

Ideas and fixes are welcome: open an issue, or fork the project and send a pull request. Follow
the [pull request rules](#branches-and-pull-request-rules): a pull request to `develop`, a branch named `<type>/<description>`, tests for the
new code, and the checklist of the pull request template.

By contributing, you agree that your contribution is published under the Apache License 2.0.
Every Java file starts with the licence line; `./gradlew spotlessApply` adds it to a new file.
Adding or upgrading a library means updating [`THIRD-PARTY-LICENSES.md`](THIRD-PARTY-LICENSES.md).

## License

Barkous is an original work by Said LASRAM (sqidram), written from scratch. It is licensed under
the [Apache License 2.0](LICENSE). See [`NOTICE.md`](NOTICE.md) and the licenses of the libraries
it uses in [`THIRD-PARTY-LICENSES.md`](THIRD-PARTY-LICENSES.md).

## Contact

Said LASRAM · [![LinkedIn][linkedin-shield]][linkedin-url]

Project: [github.com/sisram-fr/barkous-framework](https://github.com/sisram-fr/barkous-framework)

<p align="right">(<a href="#readme-top">back to top</a>)</p>

[sonarqube-shield]: https://raw.githubusercontent.com/sisram-fr/barkous-framework/badges/quality-gate.svg
[sonarqube-url]: https://sonarqube.sqidram.com/dashboard?id=com.sqidram.barkousframework%3Abarkous-framework
[jenkins-shield]: https://jenkins.sqidram.com/buildStatus/icon?job=barkous-framework%2Fmain
[jenkins-url]: https://jenkins.sqidram.com/job/barkous-framework/
[license-shield]: https://img.shields.io/badge/License-Apache_2.0-blue.svg
[license-url]: LICENSE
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
