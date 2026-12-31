---
name: verify
description: Run every Barkous check before saying a change is done or before a commit or a pull request. The checks are the full Gradle build with the test count, the Antora docs build with no warning, gitleaks on the changed files and the search for the long dash. Use it when the maintainer asks to check, verify, validate or test everything, and at the end of any code or docs change.
---

# Verify a change

`CLAUDE.md` says: before saying "done", `./gradlew clean build --no-build-cache` must pass, and
the number of tests is reported. This skill runs that build and the other checks of the CI that
can run on this machine.

## Run it

```bash
bash .claude/skills/verify/verify.sh
```

Options:

- `--skip-build`: skip Gradle. Use it only when the change touches the docs alone.
- `--skip-docs`: skip Antora. Use it only when nothing under `docs/` changed.
- A last argument names the base branch for the changed files (default `origin/develop`).

Run `git fetch` first, so that the base branch is up to date.

The full build takes several minutes. Run it in the background and wait for the end. Do not poll
the output.

## What it checks

| Step | Same as the CI job | Fails when |
|------|--------------------|------------|
| Docker | the build runner | Docker Desktop is stopped |
| `./gradlew clean build --no-build-cache` | Build and tests, Format (Spotless) | a test fails, a file is not formatted, a Java file has no licence header |
| Test count | | (report only) |
| `cd docs && npm ci && npm run build` | Build the site | Antora logs a warning (broken xref, missing id) |
| Long dash | | a changed file holds U+2014 |
| gitleaks (`ghcr.io/gitleaks/gitleaks:v8.30.1`) | gitleaks | a changed file looks like it holds a secret |

## When a step fails

- **Spotless**: run `./gradlew spotlessApply`, then run the skill again.
- **Docker is stopped**: say so to the maintainer. The backend contract tests are skipped and
  the API tests of the example (Elasticsearch) fail. Never report the build as green in that case.
- **gitleaks, false positive** (minified third-party code, for example): add the path to the
  allowlist of `.gitleaks.toml` with a comment that explains why. Never allowlist a real secret.
  A real secret must be removed, and the maintainer must rotate it.
- **Long dash**: replace it with a colon, a comma or two sentences.
- **Antora warning**: a section linked from another page needs an explicit id (`[#errors]`),
  the same in `docs/en` and `docs/fr`.

## Not covered here

Semgrep and SonarQube run in the CI only. A `.hbs` template with triple braces (`{{{x}}}`) is
blocked by Semgrep: use double braces.

## Report

Tell the maintainer, in French:

- the result of each step;
- the test line, for example `396 tests, 0 failures, 0 errors, 15 skipped`, compared with the
  last known count when there is one;
- every step that could not run, and why.
