---
name: dependency-update
description: Add, remove or upgrade a library, a Gradle plugin, Gradle itself, a GitHub action, a Docker image of a test, or an npm package of the docs in Barkous. The skill keeps the version catalog, THIRD-PARTY-LICENSES.md, the SHA pins of the actions and the docs in step, and runs the full build. Use it when the maintainer asks to update, bump or upgrade dependencies, to add a library, or when a security alert names a library.
---

# Update a dependency

## Where versions live

| What | Where |
|------|-------|
| Java libraries and plugins | `gradle/libs.versions.toml` only. Never write a version in a `build.gradle.kts`. A library managed by the Spring Boot or Spring Cloud BOM has no version in the catalog. |
| Convention plugins | `buildSrc/` (its libraries also come from the catalog) |
| Gradle | `./gradlew wrapper --gradle-version <x>`, then check `gradle/wrapper/gradle-wrapper.properties` |
| GitHub actions | `.github/workflows/*.yml`, pinned by commit SHA with the version in a comment |
| Test images (Testcontainers) | the `...ContractTest` and `...ApiTest` classes, with a pinned tag |
| Docs (Antora) | `docs/package.json` with exact versions, and `docs/package-lock.json` (`npm install`) |
| Vendored files | `docs/supplemental-ui/js/vendor/mermaid.min.js`, fonts |

## Steps

1. **Read the release notes** of every new version. Note breaking changes and the minimum Java,
   Spring Boot or Gradle version. Barkous is on Java 25, Spring Boot 4.2, Spring Cloud 2026.0 and
   Spring Modulith 2.2: Spring Cloud and Spring Modulith must match the Spring Boot line.
2. **Change the version** in the right place (table above).
3. **A GitHub action**: get the SHA of the release tag, for example with
   `gh api repos/<owner>/<repo>/git/ref/tags/<tag>`. For an annotated tag, follow it to the commit.
   Write `uses: owner/repo@<sha> # vX.Y.Z`. The runner stays `ubuntu-24.04`.
4. **Build**: run the `verify` skill. Fix what breaks. Do not turn off a test or a rule to make it
   pass.
5. **Licences**: update `THIRD-PARTY-LICENSES.md`:
   - take the versions from the resolved classpath, for example
     `./gradlew :barkous-spring-boot-starter:dependencies --configuration runtimeClasspath`;
   - for a new library: its name, version, licence and link, in the right table (framework
     modules, example, build tools, docs);
   - a removed library is removed from the file;
   - check the licence of every new library. A licence that is not permissive (GPL, AGPL,
     SSPL...) or that is not known: stop and ask the maintainer before using the library.
   - a vendored file (Mermaid, fonts) also goes in `NOTICE.md` and in `license.adoc` (both
     languages).
6. **Docs**: if a minimum version changes (Java, Spring Boot, Gradle), update `README.md`,
   `README.fr.md`, `getting-started.adoc` and `build.adoc` (both languages) and `CLAUDE.md`.

## Report

Tell the maintainer, in French: each version before and after, the breaking changes found, what
was changed to follow them, and the test count of the build.
