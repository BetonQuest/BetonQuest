---
name: fix-bug
description: Minimal-change bugfix workflow for BetonQuest. Reproduce the bug, add a failing regression test first, find the root cause, apply the smallest possible fix, run relevant tests and verification, and add the entry at the end of the Fixed section in the correct changelog. Use when asked to fix a bug, defect, regression, or unexpected behavior.
---

# Fix a Bug

**Minimal Change Policy:** Fix only the reported defect. No refactoring, cleanup, renaming, reformatting, new
abstractions, or dependency changes. If the root cause cannot be fixed without a broader change, stop and propose a plan
or ask before editing.

## Checklist (do in order)
1. Reproduce and understand
2. Regression test first (red)
3. Find root cause
4. Apply minimal fix (green)
5. Run relevant tests
6. Update changelog
7. Verify and check scope

## 1. Reproduce and understand
- Record expected vs. actual behavior, the exact error/log, the affected element/command/config, and environment/version
  if given.
- Locate the entry point with `grep` (affected element, message, command) and read the surrounding code plus existing
  tests.
- If the report is incomplete or not reproducible, ask for missing details instead of guessing.

## 2. Regression test first
- Add a focused test that fails on the current code and passes after the fix. Place it next to the closest existing test
  for the affected code.
- Follow `.junie/rules/testing.md`: JUnit Jupiter + Mockito, `snake_case` method names, independent and precise tests,
  `IT` suffix for integration tests.
- Prefer testing the affected unit with mocks/helpers (`BetonQuestLoggerExtension`, `BukkitSchedulerMock`,
  `LogValidator`, `@VisibleForTesting`) over heavy Bukkit mocks.
- Run it and confirm it fails for the expected reason before editing production code.
- If no meaningful automated test is feasible, keep the fallback small, explain why, and give a compact manual
  reproduction instead of building a large test harness.

## 3. Find the root cause
- Trace the failing input through the relevant branch to the exact defective behavior. Fix the cause, not the symptom.
- For regressions, check `git log -p -- <file>` / `git blame` to understand the original intent.
- Check sibling implementations/variants only for the same defect. Mention unrelated findings as follow-up instead of
  fixing them here.

## 4. Apply the smallest fix
- Change as few files and lines as possible. Only touch production code needed for the bug, its regression test, and the
  changelog (plus docs only if they document the wrong behavior).
- Do NOT refactor, rename, reformat unrelated code, add utilities/abstractions/dependencies, or edit POM files.
- Follow `AGENTS.md` and `.junie/rules/`: no inline code comments (Javadoc where applicable), `final` parameters,
  `@Nullable` from `org.jetbrains.annotations` (NullAway), Java 17 only, constructor injection, no new singletons/static
  global access, no avoidable reflection.
- Preserve the public API (`code/api`). If a breaking API change seems required, stop and ask.

## 5. Run relevant tests
- Run the new regression test and the tests for the touched package/module.
- Targeted build/verification example: `.\mvnw.cmd -pl code/core -am verify` (see `AGENTS.md` for modules and the
  `Test-None` / `Test-All` profiles; use `-P Test-None` for fast compile/static-analysis iterations and run relevant
  tests before finishing).
- Fix only issues introduced by your change. If `editorconfig:format` is needed, use it and review the diff so unrelated
  lines are not churned.

## 6. Update the correct changelog (required)

Follow `.junie/skills/write-changelog/SKILL.md` for all placement and wording rules. In short:

Add the fix before finishing:

- **User-facing/plugin fix -> `CHANGELOG.md`**
    - Use `## [Unreleased]` -> `### Fixed`.
    - Append the new entry at the **end of the `### Fixed` list** (before `### Security`). Do not reorder existing
      entries or modify released versions.
    - One concise line describing the bug that was fixed, matching existing style: lowercase start (except code
      identifiers), backticked element/command/config names, no trailing period, no multi-line entries.
    - Example:
      ```markdown
      - `function` condition did not resolve identifiers properly
      ```
- **Public API/library fix -> `API-CHANGELOG.md`**
    - Use `## [Unreleased]`, then the matching `### API` / `### Library` heading and its `#### Added` / `#### Changed` /
      `#### Deprecated` / `#### Removed` subsection.
    - The API changelog has no `Fixed` section. A pure implementation fix without a public API surface/contract change
      normally needs no entry there.
- Never edit released sections or duplicate an existing entry. For security-sensitive fixes, do not include exploit
  details.

## 7. Verify and check scope
- Re-run the regression test and relevant checks, then `git diff --stat` / `git diff` to confirm the change is limited
  to fix + test + changelog (+ necessary doc correction).
- Update documentation only where it is now factually wrong; follow `.junie/rules/documentation.md` and verify with
  `mkdocs build --strict` if docs changed.
- Disclose AI usage in the pull request (`docs/Participate/Process/AI-Usage.md`).
