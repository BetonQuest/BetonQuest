---
name: write-changelog
description: Maintain CHANGELOG.md (user-facing) and API-CHANGELOG.md (developer-facing) correctly. Use when adding, changing, deprecating, removing, or fixing something that should be documented in a changelog.
---

# Write a Changelog Entry

## Checklist (do in order)
1. Choose the changelog (`CHANGELOG.md` vs. `API-CHANGELOG.md`)
2. Put it in the current `Unreleased` section
3. Choose the correct subsection
4. Append it at the end of that subsection's list
5. Formulate it as a continuation of the subsection title
6. Check formatting, audience, and diff

## 1. Choose the right changelog

| Changelog          | Audience                                 | Content                                                                                                                                                                |
|--------------------|------------------------------------------|------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| `CHANGELOG.md`     | End users, quest authors, server admins  | New/changed/removed actions, conditions, objectives, placeholders, items, conversations, config options, commands, integrations, user-visible behavior, and bug fixes. |
| `API-CHANGELOG.md` | Developers using the `api`/`lib` modules | Changes to public classes, interfaces, methods, signatures, visibility, constructors, contracts, deprecations, and removals in `code/api` and `code/lib`.              |

- If a change affects both end users and developers, add one tailored entry to **both** changelogs.
- Internal-only changes (refactors, tests, CI, internal cleanup) normally get no changelog entry unless they change
  user-visible or public API behavior.
- `CHANGELOG.md`: describe what the user/quest author notices, in simple English.
- `API-CHANGELOG.md`: write technically and precisely. Use concrete method signatures (e.g.
  `` `Class::method(Type)` ``), affected classes/methods, argument types, and overloads.

## 2. Always use the current `Unreleased` section
- Both files start with the unreleased section near the top of the file:
  `## [Unreleased] - ${maven.build.timestamp}`
- Add new entries **only** inside that section.
- Never add to or edit released sections like `## [3.3.0] - 2026-11-08`.
- Do not rename or remove existing headings, change the timestamp placeholder, or create duplicate version/heading
  entries. Use the existing empty headings as they are.

## 3. Pick the correct subsection

Under `## [Unreleased]` in `CHANGELOG.md`:
- `### Added` – new features, elements, options, commands, or capabilities.
- `### Changed` – changes to existing behavior, syntax, values, integrations, or messages.
- `### Deprecated` – still available, but discouraged and usually replaced by something else.
- `### Removed` – removed or replaced features/elements/options; mention the replacement if one exists.
- `### Fixed` – bug fixes (previously broken behavior that now works).
- `### Security` – security-relevant fixes; do not leak exploit details or reproduction steps.

Under `## [Unreleased]` in `API-CHANGELOG.md`:
- Split by module first: `### API` (`code/api`) and `### Library` (`code/lib`).
- Under each, use `#### Added`, `#### Changed`, `#### Deprecated`, `#### Removed`.
- There are no `Fixed` or `Security` subsections there. A pure internal bug fix with no public API/library surface or
  contract change normally needs no entry in `API-CHANGELOG.md`. If a fix changes public API behavior/contract, document
  it in the appropriate existing subsection (`Changed` usually fits).
- Don't put a public API change in `### Library` or a library-only change in `### API`.

## 4. Placement inside the subsection
- Append the new bullet at the **end** of the bullet list in that subsection, directly before the next heading.
- Do not prepend to the top and do not sort alphabetically; existing entries keep their order.
- If the subsection is empty, add the bullet directly under its heading.
- Use nested bullets only to group closely related changes under one topic, matching existing examples; otherwise one
  bullet per logical change.

## 5. Formulate the entry
- Treat the subsection title as the start of the sentence where possible. Each bullet should read naturally after
  `Added`, `Changed`, `Deprecated`, `Removed`, or `Fixed`; under `Fixed`, describing the previously broken behavior is
  fine.
    - Good under `Added`: ``- `world` placeholder to get properties from a specific world`` → read as “Added `world`
      placeholder…”
    - Bad: ``- Added new `world` placeholder…`` (repeats the heading)
    - Good under `Fixed`: ``- `function` condition did not resolve identifiers properly``
    - Good under `Deprecated` (API):
      ``- `Conversations::cancel(OnlineProfile)` in favor of `Conversations::cancel(OnlineProfile, boolean)` ``
- Start lowercase unless the first word is a code identifier or proper noun.
- Wrap code identifiers in backticks: quest elements, config keys, commands, placeholders, class and method names.
- One concise line; no trailing period.
- Describe the user-facing effect, not the implementation detail (for `CHANGELOG.md`), and include the concrete
  technical detail/signature (for `API-CHANGELOG.md`).
- Avoid vague phrases like “fixed a bug” or “improved behavior”; state what was wrong/changed and, if useful, the
  replacement.

Examples from the existing changelogs:
- `Added`: ``- `heal` action to change the current health of a player``
- `Changed`: ``- `round` subroutine now accepts an optional `precision` parameter to control decimal places``
- `Removed`: ``- `burning` condition was replaced with `state FIRE` ``
- API `Added`: ``- `ConditionManager::test` overload to test conditions against a `TestStrategy` ``
- API `Changed`: ``- constructor of `FallbackConfigurationSection` from `public` to `protected` ``

## 6. Final check
- Entry is inside `## [Unreleased]`, in the correct subsection, appended at the end of its list.
- Wording continues the subsection title, uses backticks where needed, has no trailing period, and is not duplicated.
- Both changelogs are updated when user-facing and API-facing impacts exist.
- Review `git diff -- CHANGELOG.md API-CHANGELOG.md` and confirm no released section was modified.
