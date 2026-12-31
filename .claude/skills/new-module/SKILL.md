---
name: new-module
description: Create a new business module in a Barkous application, such as a new bounded context in example/student. The skill sets up the packages, the package-info files with @NullMarked and the rings, the naming, the public API and the links to other modules. Use it when the maintainer asks to add a module, a bounded context or a domain to the example or to an application built with Barkous.
---

# Add a business module

The rules come from `CLAUDE.md` ("Architecture of an application", "Naming and placement",
"Communication between modules"). The `student` module of the example is the reference: open it
and copy its shape. For a ready-made CRUD module, copy `course` instead.

## 1. Choose the style

| Need | Style | Model to copy |
|------|-------|---------------|
| Business rules, state changes, events | DDD and CQRS | `student`, `grading` |
| Plain data with no rule | ready-made CRUD (`PersistentEntity`) | `course` |
| A copy of another module's data, made to be searched | read model fed by events | `directory` |

Ask the maintainer when the style is not clear from the request.

## 2. Create the packages

Root: `com.sqidram.example.<module>` (one lower-case word, a business noun).

```
<module>/
  package-info.java            @BoundedContext(name = "...")   public: the API of the module
  <Module>Catalog.java         @ApplicationRing interface      (only if other modules call it)
  domain/                      @DomainRing                      plain Java only
    aggregate/                 public   aggregate root + its typed id
    valueobject/               public   value objects
    event/                     public   ...Event records
    service/                   hidden   ...Service, jMolecules @Service
    repository/                hidden   ...Repository ports
  internal/                    hidden from every other module
    application/               @ApplicationRing
      command/                 ...Command, ...Handler
      query/                   ...Query, ...Handler
      listener/                ...Listener (@ApplicationModuleListener)
      port/                    role nouns
      request/ response/       (if the module has them, like student)
    persistence/               @InfrastructureRing
      adapter/                 ...Adapter (implements the domain repository)
      entity/                  ...Entity (JPA)  or document/ node/ row/ hash/ for other stores
      repository/              ...JpaRepository (Spring Data)
    web/
      controller/              ...Controller
```

Create only the packages the module uses. Never create a flat package that mixes roles: split it.

## 3. A package-info.java in every package

Each one has the licence line, a one-line doc in easy English and `@NullMarked`. The package that
starts a ring also carries the ring:

```java
// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
/** The use cases of the <module>: command handlers, query handlers and the ports they need. */
@ApplicationRing
@NullMarked
package com.sqidram.example.<module>.internal.application;

import org.jmolecules.architecture.onion.simplified.ApplicationRing;
import org.jspecify.annotations.NullMarked;
```

Rings: `@DomainRing` on `domain`, `@ApplicationRing` on `internal.application`,
`@InfrastructureRing` on `internal.persistence` (and on any other adapter package).

## 4. The rules to follow while writing the code

- The domain imports only Java, `barkous-kernel` and jMolecules. No Spring, no JPA.
- An aggregate root lives in `domain.aggregate`, with a typed id (`StudentId`).
- Commands, queries and events are immutable records.
- `@Queryable` goes on the `@QueryModel` read model, never on a JPA entity or a document.
  The only exception is a CRUD entity (`PersistentEntity`).
- Other modules get typed ids only, never objects or JPA relations.
- Talk to another module, in this order of preference:
  1. an event published in `domain.event` of the module that sends it, and heard with
     `@ApplicationModuleListener`;
  2. a call to an `@ApplicationRing` interface in the root package of the other module;
  3. a reversed port: the module that asks declares the interface in its root package, and the
     others implement it (`CourseDeletionCheck`). Use it to break a cycle.
- No cycle between modules. `platform` never uses a business module.

## 5. Tests

- The domain: plain JUnit tests, without Spring, in `src/test/.../<module>/domain`.
- The API: a `...ApiTest` like `StudentApiTest`. A listener runs in another thread: wait with
  Awaitility, never with `Thread.sleep`.
- `ArchitectureTest` and `ModularityTest` already cover every module. Do not add a module to
  them by hand.

## 6. Docs

- `example/README.md`: add the module to the table at the top, and a section with a Mermaid
  diagram if the module shows something new.
- `docs/en` and `docs/fr`, page `example.adoc`: the same change in both languages (see the
  `docs-page` skill).

## 7. Check

Run the `verify` skill. `ModularityTest` fails on a cycle or on the use of a hidden package.
`ArchitectureTest` fails on a naming or a ring mistake.
