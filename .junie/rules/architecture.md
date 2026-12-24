# Architecture & Code Conventions

- **Module Direction:** Respect the module dependencies in `AGENTS.md` section 2.1. Never make a lower module depend
  on a higher one. Version- or platform-specific code belongs in its own `code/mc_*` or `code/compatibility` module,
  not in `code/api` or `code/lib`.
- **Package Placement:** Put code in the domain package it belongs to. Do not add general-purpose helpers to `util`;
  prefer an existing domain abstraction.
- **Existing Patterns:** Reuse existing component, factory, registry, and constructor-injection patterns. Follow the
  `AGENTS.md` Don'ts for singletons, static access, comments, dependencies, and reflection.
- **Public API:** Keep `code/api` changes intentional and additive where possible. Update Javadoc and
  `API-CHANGELOG.md` (see `.junie/skills/write-changelog/SKILL.md`); avoid breaking third-party signatures without a
  documented reason.
- **Consistency:** Match surrounding nullness annotations, logger usage, exception types, imports, and formatting.
  Follow `.junie/rules/nullsafety.md`, `.junie/rules/testing.md`, and `.junie/rules/documentation.md`; NullAway,
  Checkstyle, PMD, SpotBugs, and EditorConfig enforce many of these.
