---
name: docs-page
description: Add, change, move or remove a page of the Barkous documentation, the Antora site in docs/ in English and French. The skill keeps both languages in step, with the same file names, the same section ids and the same navigation, and checks that the site builds with no warning. Use it for any change under docs/, and whenever a behaviour, a rule, a property or a module of Barkous changes, because the docs must follow.
---

# Change the documentation

The site is built with Antora from `docs/`:

```
docs/
  antora-playbook.yml
  package.json                         npm run build / npm run serve
  en/antora.yml                        version "en" (default)
  en/modules/ROOT/nav.adoc
  en/modules/ROOT/pages/*.adoc
  fr/antora.yml                        version "fr" (prerelease: the language picker)
  fr/modules/ROOT/nav.adoc
  fr/modules/ROOT/pages/*.adoc
  supplemental-ui/                     theme, logo, fonts, Mermaid
```

## The rules

1. **Both languages, every time.** A page has the **same file name** in `docs/en` and
   `docs/fr`. Change both in the same change. Never leave one language behind.
2. **Same ids.** A section linked from another page gets an explicit id, written in English and
   the same in both languages:

   ```asciidoc
   [#errors]
   == Errors
   ```

   ```asciidoc
   [#errors]
   == Les erreurs
   ```

   Link to it with `xref:rest-api.adoc#errors[...]`. Never rely on the generated ids
   (`_errors`), because they change with the title, so they differ between languages.
3. **Navigation.** A new page goes in `nav.adoc` of both languages, at the same place.
4. **Easy English.** Short sentences, common words, one idea per sentence. The French page says
   the same thing in good French. It is not a word-for-word translation.
5. **Code stays in English** in both languages: code, code comments, property names, class names.
6. **No long dash** (U+2014). Use a colon, a comma or two sentences.
7. **Diagrams are Mermaid** blocks (`flowchart`, `sequenceDiagram`, `classDiagram`):

   ```asciidoc
   [source,mermaid]
   ----
   flowchart LR
     A --> B
   ----
   ```

8. **Theme templates** (`supplemental-ui/**/*.hbs`): use double braces `{{x}}`, never triple
   braces. Semgrep blocks the triple ones.
9. **Facts from the code.** Check every class name, property, default value and command in the
   code before writing it. Do not invent.

## Which pages to touch

| Change | Pages |
|--------|-------|
| An architecture rule | `architecture-checks.adoc`, maybe `naming.adoc` |
| A property | `configuration.adoc` and the page of the feature |
| A feature or an auto-configuration | `features.adoc` and the page of the feature |
| A search backend | `search-backends.adoc`, `features.adoc` |
| The example | `example.adoc`, and also `example/README.md` |
| The build or the CI | `build.adoc`, `ci.adoc` |
| A new library | `license.adoc` if it is bundled in the repository |

The short `README.md` and `README.fr.md` only change when the quick start or the requirements
change. Keep only the SonarQube badge, the technology badges and the LinkedIn link.

## Build and check

```bash
cd docs && npm ci && npm run build
```

It must end with **no warning** (the build runs with `--log-failure-level=warn`, so a warning
fails it). Common warnings: an `xref` to a page or an id that does not exist, or a page that
exists in one language only.

To look at the result: `npm run serve`, then open `http://localhost:8081`.

Then check that the two languages have the same files:

```bash
diff <(cd docs/en/modules/ROOT/pages && ls) <(cd docs/fr/modules/ROOT/pages && ls)
```

The CI job "Build the site" (`.github/workflows/docs.yml`) runs the same build on every pull request
that touches `docs/`.
