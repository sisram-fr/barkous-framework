---
name: new-arch-rule
description: Add or change an architecture rule of Barkous in BarkousArchitectureRules (ArchUnit). The skill covers the rule, its test with good and bad fixtures, the proof by fault injection in the example, the table of example/README.md and the docs in English and French. Use it when the maintainer asks for a new architecture check, a naming rule, a placement rule, a dependency rule or a ring rule, or asks why a mistake is not caught by the build.
---

# Add an architecture rule

`CLAUDE.md` says: each rule has a test with good and bad fixtures, and a new rule is proven by
fault injection. A rule is not done until all of the steps below are done.

Files:

- Rules: `barkous-archunit/src/main/java/com/sqidram/barkousframework/archunit/BarkousArchitectureRules.java`
- Test: `barkous-archunit/src/test/java/com/sqidram/barkousframework/archunit/BarkousArchitectureRulesTest.java`
- Fixtures: `barkous-archunit/src/test/java/com/sqidram/barkousframework/archunit/good/` and `.../bad/`
  (module rules: `modules/` and `badmodules/`)
- Proof table: `example/README.md`, section "What the build checks"
- Docs: `docs/en/modules/ROOT/pages/architecture-checks.adoc` and the same file in `docs/fr`

## 1. Check that it is new

- Read `all()` and the existing rules. A naming rule may belong in `namingConventions()`.
- Some mistakes are already caught by Spring Modulith (`ModularityTest`), for example a cycle or
  the use of a hidden package. Look at the table of `example/README.md` first.

## 2. Write the rule

- One `public static ArchRule` method with a name that reads as a sentence
  (`domainIsPlainJava`, `handlersLiveInTheApplication`).
- A one-line javadoc in easy English that says what the rule wants.
- End with `.as("...")`, a short sentence in plain words: it is the message of the failure.
- Add `.allowEmptyShould(true)` when an application may have no class of that kind.
- Base it on jMolecules annotations, kernel types or package names (`..domain.aggregate..`),
  never on the classes of the example.
- Add it to `all()`, so that every application gets it.

## 3. Test it with fixtures

- A **good** fixture under `good/` that follows the rule. The test
  `aWellBuiltApplicationPassesEveryRule` must stay green.
- A **bad** fixture under `bad/` that breaks the rule and only that rule, when possible.
- Every new fixture package gets a `package-info.java` with `@NullMarked` (and its ring if it
  starts one).
- A test in `BarkousArchitectureRulesTest`, named as a sentence:

```java
@Test
void aggregatesMustLiveInTheAggregatePackage() {
    assertThat(violated(BarkousArchitectureRules.aggregatesLiveInTheAggregatePackage(), BAD))
            .isTrue();
}
```

Run `./gradlew :barkous-archunit:test`.

## 4. Prove it by fault injection

1. Make the mistake in `example/student` (for example, move a handler out of
   `application.command`).
2. Run `./gradlew :example:student:test --tests '*ArchitectureTest'` (or the whole example
   build) and check that it **fails with the message of the rule**. Keep the line of the failure.
3. Remove the mistake with `git checkout -- example/` or by hand. Check that `git status` shows no
   change in `example/`.
4. Run the test again: it must pass.

Never commit the mistake. If the build does not fail, the rule is wrong: fix it before going on.

## 5. Record the proof

In `example/README.md`, table "Each mistake below was made on purpose in this example", add a row:
the mistake in plain words, and `yes` in the ArchUnit column (and in the Spring Modulith column if
`ModularityTest` also failed).

## 6. Document it

- `architecture-checks.adoc`, section "The rules of `BarkousArchitectureRules`": the rule, why it
  exists, a short example. Add it in `docs/en` and `docs/fr`, with the same ids.
- Section `[#proven-by-fault-injection]`: the same row as in `example/README.md`, in both
  languages.
- If the rule is about naming, also update `naming.adoc` (both languages), the naming table of
  `CLAUDE.md` and the javadoc table above `namingConventions()`.

## 7. Check

Run the `verify` skill.
