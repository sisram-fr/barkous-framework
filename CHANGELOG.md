# Changelog

Every change that users can see is listed here. The format follows
[Keep a Changelog](https://keepachangelog.com/en/1.1.0/), and the versions follow
[Semantic Versioning](https://semver.org/).

Before a release: rename `[Unreleased]` to `[<version>] - <date>`, then open a new empty
`[Unreleased]` section. The release workflow takes the text of the version section.

## [Unreleased]

### Added

- `barkous-kernel`: the types of DDD and CQRS in plain Java (aggregates, value objects, domain
  events, commands, queries and their buses), paging, errors, and a safe search language that
  does not depend on the storage.
- `barkous-spring-boot-starter`: one auto-configuration per feature, each switched on by itself:
  `web`, `data` (JPA, ready-made CRUD and search), `mongodb`, `elasticsearch`, `neo4j`,
  `cassandra`, `redis` (a search backend for each storage), `security` (OAuth2 resource server),
  `restClient`, `oauth2Client` and `batch`.
- `barkous-archunit`: `BarkousArchitectureRules` (rings, ports and adapters, naming and
  placement) and `BarkousModuleDetectionStrategy` for Spring Modulith.
- The example application `example/student`, and the documentation site in English and French.
- The release workflow: a `v*` tag on `main` publishes the libraries to GitHub Packages.
