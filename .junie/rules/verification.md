# Verification

- **Focused While Developing:** Run focused tests while developing:
  `./mvnw -B -pl code/<module> -am -Dtest='<ClassName>' test` (Windows: `.\mvnw.cmd ...`). Use `-P Test-None` only
  for fast compile/static-analysis iterations and `-P Test-All` for broad changes.
- **Final Gate:** Before finishing, run the full gate with no profiles: `./mvnw -B verify`. CI runs
  `./mvnw -P Test-All -B --projects '!:testing' verify`; test profiles do not replace the final gate.
  This test is not always required, usually module-specific tests suffice.
- **Documentation:** Verify documentation changes with `mkdocs build --strict`. (if not available, try
  `pip install ./docs`)
- **Formatting:** Run `./mvnw editorconfig:format` to fix formatting violations and review the diff so unrelated lines
  are not churned.
- **Diff Hygiene:** Check the final diff with `git diff --check` and confirm it contains only intended changes.
- **Integrity:** Do not weaken, skip, or delete tests, or disable analysis, to obtain green output. Fix the root cause
  instead.
- **Reporting:** Report exactly which commands you ran, their real results, and anything you could not run.
