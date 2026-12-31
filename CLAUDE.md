# Working on Barkous

Rules agreed with the maintainer. Read them before any change.

## Talking and writing

- Answer the maintainer in **French**, progress messages included.
- Code, comments, javadoc, README files and commit messages are in **easy English**: short
  sentences, common words, one idea per sentence.
- Never use the long dash character (U+2014). Use a colon, a comma or two sentences instead.
- Diagrams in the README files are **Mermaid** (`flowchart`, `sequenceDiagram`, `classDiagram`).

## Git and safety

- Do not commit unless the maintainer asks.
- Never rewrite history (`git filter-repo`, `rebase`, `push --force`) without an explicit yes.
- The repository is (or will be) **public**: no secret, no real password, no internal URL. The
  Keycloak realm and `compose.yaml` of the example hold local test data only.
- Old credentials may still be in the git history: rotating them is the maintainer's job; remind
  them, do not try to clean the history alone.

## Build

- Gradle 9.9.4 with the Kotlin DSL, a version catalog (`gradle/libs.versions.toml`) and convention
  plugins in `buildSrc`. Every version lives in the catalog.
- Java 25 (toolchain), Spring Boot 4.2, Spring Cloud 2026.0, Spring Modulith 2.2.
- Format with `./gradlew spotlessApply` (google-java-format 2.0.0, AOSP style).
- Licence: Apache 2.0. Every Java file starts with the line
  `// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).`
  Spotless writes it and refuses a file without it. Barkous is an original work (`NOTICE.md`).
- A library added, removed or upgraded: update `THIRD-PARTY-LICENSES.md`.
- Before saying "done": `./gradlew clean build --no-build-cache` must pass, and report the number
  of tests.

## Project layout

| Module | Rule |
|--------|------|
| `barkous-kernel` | Plain Java, no Spring. DDD and CQRS types, paging, search, errors. |
| `barkous-spring-boot-starter` | One auto-configuration per feature, switched on by itself. No `@ComponentScan`. |
| `barkous-archunit` | `BarkousArchitectureRules` and `BarkousModuleDetectionStrategy`. |
| `example/student` | The reference application. It must always follow every rule below. |

Root packages: `com.sqidram.barkousframework` for the framework, `com.sqidram.example` for the
example.

## Architecture of an application

- Explicit Architecture: DDD, hexagonal (ports and adapters), onion rings, CQRS.
- One package per business module. Public part: the root package, `domain.aggregate`,
  `domain.valueobject`, `domain.event`. Everything else, including `domain.service`,
  `domain.repository` and `internal`, is hidden from other modules.
- `platform` holds shared technical code; it never depends on a business module.
- The domain is plain Java: only Java, the kernel and jMolecules annotations.
- Domain services use the jMolecules `@Service`; Barkous declares them as beans.
- The public API of a module (`CourseCatalog`...) is marked `@ApplicationRing`.
- `@Queryable` goes on the `@QueryModel` read model, never on a storage model. Only a ready-made
  CRUD entity (`PersistentEntity`) may carry it. Search code stays storage-neutral in the kernel;
  each storage only adds a `SearchBackend`.
- Every new package gets a `package-info.java` with a one-line doc and `@NullMarked` (and its ring
  when it starts a new ring).

### Naming and placement

| Kind | Package | Name |
|------|---------|------|
| Aggregate root | `domain.aggregate` | business noun |
| Value object | `domain.valueobject` | business noun |
| Domain event | `domain.event` | `...Event` |
| Domain service | `domain.service` | `...Service` |
| Repository port | `domain.repository` | `...Repository` |
| Command and handler | `application.command` | `...Command`, `...Handler` |
| Query and handler | `application.query` | `...Query`, `...Handler` |
| Event listener | `application.listener` | `...Listener` |
| Application port | `application.port` | role noun |
| Secondary adapter | `persistence.adapter` (or another `adapter`) | `...Adapter` |
| JPA entity | `persistence.entity` | `...Entity` |
| MongoDB or Elasticsearch document | `persistence.document` | `...Document` |
| Neo4j node | `persistence.node` | `...Node` |
| Cassandra row | `persistence.row` | `...Row` |
| Redis hash | `persistence.hash` | `...Hash` |
| Spring Data repository | `persistence.repository` | `...JpaRepository` (`...Repository` in a CRUD module) |
| Controller | `web.controller` | `...Controller` |

No flat package with mixed roles: when a package holds two kinds of classes, split it.

### Communication between modules

1. **Event** (preferred): the event lives in `domain.event` of the module that publishes it, never
   in the listener's module. Listen with `@ApplicationModuleListener`; the event publication
   registry (`spring-modulith-events-jpa`) keeps it until it is handled.
2. **Call**: an `@ApplicationRing` interface in the root package of the called module.
3. **Reversed port**: the module that must ask declares an interface in its root package; the
   other modules implement it. Use it to avoid a cycle.

No cycle between modules. Across modules, keep typed ids (`StudentId`), never objects or JPA
relations.

## Tests and checks

- Each architecture rule has a test with good and bad fixtures in `barkous-archunit/src/test`.
- A new rule is proven by fault injection: make the mistake in the example, check the build
  fails, remove it. Record the result in the table of `example/README.md`.
- The domain is tested in plain Java, without Spring.
- Listeners run in another thread: API tests wait with Awaitility, never with `Thread.sleep`.
- A search backend passes `SearchBackendContract` on a real server (Testcontainers). A test that
  needs a capability the backend does not have is skipped, never weakened.

## Continuous integration

- Workflows: `build.yml` (format, tests, coverage of the new code, Semgrep, SonarQube on pushes to
  `develop` only, quality report),
  `secrets.yml` (gitleaks on new commits), `docs.yml` (Antora site), `ci-gate.yml`, `security.yml`
  (every Monday: whole history, full Semgrep, OWASP), `release.yml` (a `v*` tag on `main`:
  build, then GitHub Packages and the GitHub release). Shared jobs are reusable workflows named
  `_*.yml`.
- No CodeQL (no license). SARIF upload and dependency review only run when the repository is
  public.
- The build job runs Testcontainers (MongoDB, Elasticsearch, Neo4j, Cassandra, Redis): Docker is
  on the runner, the job has 40 minutes.
- SonarQube never blocks: its result is a section of the quality report.
- Semgrep blocks only new ERROR and WARNING findings. Coverage: 80% of the lines changed by a pull
  request.
- Pin every action by commit SHA, with the version in a comment. Pin the runner (`ubuntu-24.04`).

### Pull request rules

- `develop` is the default branch. Never push to `develop` or `main`: work on a branch named
  `<type>/<description>` in lower case (`feat`, `fix`, `hotfix`, `chore`, `docs`, `refactor`,
  `test`, `perf`, `ci`, `build`, `release`), and open a pull request to `develop`.
- A release is a pull request from `develop` to `main`, then a `v<version>` tag on `main`. The tag
  matches `version` of `gradle.properties` (without `-SNAPSHOT`), and `CHANGELOG.md` has its
  section. Steps: page `ci.adoc`, section `release`. Never push a tag without the maintainer.
- The rulesets of `develop` and `main` (`.github/rulesets/`) require the **CI gate** check only.
  `tags.json` protects the `v*` tags: only the maintainers create them, nobody moves them.
- `CHANGELOG.md`: a change that users can see gets a line under `[Unreleased]`.
- Fill the checklist of `.github/pull_request_template.md`.

## Documentation

- `docs/`: the full documentation, an Antora site in English (`docs/en`) and French (`docs/fr`).
  A page has the same file name in both languages; change both. A section linked from another
  page gets an explicit id (`[#errors]`), the same in both languages. Build it with
  `cd docs && npm ci && npm run build`: it must end with no warning.
- `.github/workflows/docs.yml` builds the site on pull requests and publishes it to GitHub Pages
  from `develop` (public repository only).
- `README.md` and `README.fr.md`: short. What Barkous is, a quick start, a link to the site. Keep
  only the SonarQube badge, the technology badges and the LinkedIn link.
- `example/README.md`: the example explained with diagrams, the mistakes the build catches, how to
  run it.
- Update the docs (both languages) and `example/README.md` when a behaviour, a rule or a module
  changes.

## Tooling notes

- Project skills live in `.claude/skills/`: `verify` (all the checks before "done"),
  `new-module`, `new-arch-rule`, `new-search-backend`, `docs-page`, `dependency-update`. Use
  them; keep them in step with these rules when a rule changes.

- The machine is Windows; the shell is Git Bash. In a bash heredoc, `\\` becomes `\`: write
  scripts to a file instead.
- Docker Desktop may be stopped: say so when a check (Semgrep, the example with Keycloak) could
  not run. The full build needs Docker: the backend contract tests are skipped without it, and the
  API tests of the example (Elasticsearch) fail.
