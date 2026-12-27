## 1. Project Essence
- **Core Purpose:** Advanced RPG Quest Scripting Plugin for Minecraft.
- **Key Tech Stack:** Java (Maven), Paper API, CI/CD (GitHub Actions), MkDocs (Documentation).
- **Additional Verification:** Checkstyle, PMD, NullAway, Qodana, SpotBugs, EditorConfig.

## 2. Module Map
- `code/api`: Stable interfaces for third-party developers.
- `code/core`: Main logic, event handling, and data management.
- `code/lib`: Shared utilities and internal abstractions. Default implementations for api interfaces.
- `code/compatibility`: Multiple integrations with other plugins.
- `code/mc_*`: Version-specific implementations for different Minecraft versions.
- `code/build`: Plugin assembly and entry module; produces the final `BetonQuest.jar`.
- `code/testing`: Optional test-support elements, bundled only with the `Bundled-Tests` profile.
- `code/server-testing`: Manual Paper server integration test harness and server-side test suite; depends on the built
  BetonQuest plugin artifact and is excluded from normal build and release workflows.

### 2.1. Module Dependencies
- `code/lib` depends on `code/api`.
- `code/core` depends on `code/lib`.
- `code/compatibility` depends on `code/core`.
- `code/mc_*` depends on `code/core`; `code/mc_1_21_4` additionally depends on `code/mc_1_20_6`.
- `code/testing` depends on `code/core`.
- `code/build` depends on `code/core`, `code/mc_*`, and `code/compatibility`.

Never make a lower module depend on a higher one. Version- or platform-specific code belongs in its own module, not in
`code/api` or `code/lib`.

## 3. Entry Points

### 3.1. Implementation
- `BetonQuestPlugin.java` (`code/build`): Actual plugin main class from `plugin.yml`; extends `BetonQuest`.
- `BetonQuest.java` (`code/core`): Plugin lifecycle and component bootstrap.
- `QuestManager.java` (`code/core`): Responsible for loading and managing quest packages.
- `BetonQuestComponents.java` (`code/core`): Registers the default core components.
- `IntegrationManager.java` (`code/core`): Manages integration with other plugins.

### 3.2. API
- `BetonQuestApi.java` (`code/api`): The public API for third-party developers.
- `CoreComponentLoader.java` (`code/api`): Provides a component system for the plugin.
- `BetonQuestLogger.java` (`code/api`): Provides logging functionality.
- `CoreQuestRegistry.java` (`code/api`): Fundamental registry for quest elements.
- `ProfileProvider.java` (`code/api`): Provides access to profiles.
- `Instruction.java` (`code/api`): Essential interface for all script instructions.

### 3.3. Documentation & Misc
- `docs/`: The entire documentation and reference material.
- `docs/Documentation/Reference/`: The reference documentation.
- `docs/Participate/Process/Docs/Style-Definitions.md`: The style guide for documentation.
- `docs/Participate/Process`: How to contribute to the project.
- `docs/Participate/Process/AI-Usage.md`: Guidelines for AI usage.
- `.junie/rules/`: Always apply those rules when necessary.
- `.junie/skills/`: Use the matching skills when required.
- `mkdocs.yml`: The configuration file for MkDocs.
- `.github/`: GitHub Actions workflows and configuration.
- `CHANGELOG.md`: A user-facing log of changes to the project.
- `API-CHANGELOG.md`: A developer-facing log of changes to the public API.

## 4. Working on the Codebase

Before editing, do this in order:
1. Read this file, the relevant `.junie/rules/`, and the relevant `docs/Participate/Process` pages: `AI-Usage.md`,
   `Submitting-Changes.md`, `Code/Checking-Requirements.md`, and for docs `Docs/Guidelines.md` and
   `Docs/Style-Definitions.md`.
2. Locate the code and trace its callers, registrations, compatibility modules, tests, and docs. Do not change a method
   without knowing who calls it.
3. Find at least one existing upstream implementation of the same pattern and follow it.
4. Choose the smallest change that solves the root cause. State any assumption you cannot verify.

## 5. Testing & Quality
- **Frameworks:** JUnit Jupiter (JUnit 6 via parent POM), Mockito.
- **Conventions:** Test methods are named using `snake_case`. Integration tests are suffixed with `IT`. Tests should be
  independent and precise rather than exhaustive.
- **Null safety:** NullAway is enforced. Assume non-null by default and annotate nullable parameters, return values, and
  fields with `@Nullable` from `org.jetbrains.annotations`.
- **Utilities:**
    - `BetonQuestLoggerExtension`: Injects mocks for `BetonQuestApi`, `BetonQuestLogger`, and `BetonQuestLoggerFactory`.
    - `BukkitSchedulerMock`: Simulates server ticks and asynchronous tasks.
    - `@VisibleForTesting` (JetBrains): Marks package-private elements that are accessible for testing purposes only.
- **Verification:** Make sure the project passes all checks before committing.
    - Code changes can be verified locally using `./mvnw verify` (Windows: `.\mvnw.cmd verify`).
    - Use `-P Test-None` to skip tests or `-P Test-All` to run all tests. Targeted builds need `-pl <module> -am`.
    - Documentation changes can be verified using `pip install ./docs` and `mkdocs build --strict`.
    - Run `./mvnw editorconfig:format` to fix formatting violations automatically.

## 6. Don'ts
- **DO NOT** use features from newer Java versions than Java 17.
- **DO NOT** add dependencies or change dependency versions in POM files unless explicitly requested.
- **DO NOT** add inline code comments; use Javadoc where applicable (required PMD markers like `/* default */` are
  allowed).
- **DO NOT** introduce new singletons or static global access; use constructor injection and the component system
  instead.
- **DO NOT** use reflection if avoidable by better structure or modularization.
- **DO NOT** create or manage threads manually (e.g., `new Thread(...)`, `ExecutorService`, or `CompletableFuture` for
  scheduling); use the Paper/Bukkit scheduler API (`Bukkit.getScheduler()` with `runTask`, `runTaskLater`,
  `runTaskTimer`, and their async variants) instead if not clearly stated otherwise.

## 7. Glossary
- **Quest Package:** The primary organizational unit. A folder containing a `package.yml` in `QuestPackages/`. It
  encapsulates all related script files and elements. *Reference:* `docs/Documentation/Basics/Packages-&-Templates.md`
- **Identifier:** A unique name for an element. Format: `package>identifier` for global access or `identifier` for local
  access. Supports relative pathing. *Reference:* `docs/Documentation/Reference/Definition-Encyclopedia.md#identifiers`
- **Element:** A generic term for any definable scripting component, such as Actions, Conditions, Objectives, Items, or
  Conversations. *Reference:* `docs/Documentation/Reference/Definition-Encyclopedia.md#elements`
- **Instruction:** A single-line string defining the logic of an element. It is the core functional unit of the BQ
  scripting language. *Reference:* `docs/Documentation/Reference/Definition-Encyclopedia.md#syntax`
- **Objective:** A goal a player must complete. Objectives must be explicitly started, track progress, and can trigger
  actions upon completion. *Reference:* `docs/Documentation/Basics/Scripting-Elements.md#objectives`
- **Action:** A command that executes an effect. Note: Historically called "Events" in older versions. *Reference:*
  `docs/Documentation/Basics/Scripting-Elements.md#actions`
- **Condition:** A logic check that returns a boolean (`true`/`false`) result to control flow. *Reference:*
  `docs/Documentation/Basics/Scripting-Elements.md#conditions`
- **Point:** A numeric player variable used for counters in general. Can be per profile or global. *Reference:*
  `docs/Documentation/Basics/Scripting-Elements.md#points`
- **Tag:** A persistent string marker to track quest status. Bound to a specific package, personal or global.
  *Reference:* `docs/Documentation/Basics/Scripting-Elements.md#tags`
- **Context:** Defines the execution scope of an element: `online` (player must be logged in), `offline` (player can be
  away), or `independent` (no player required). *Reference:*
  `docs/Documentation/Reference/Definition-Encyclopedia.md#context`
- **Placeholder:** A variable that can be used in an instruction. Note: Historically called "Variables" in older
  versions. *Reference:* `docs/Documentation/Reference/Placeholders-List.md`

## 8. Disclosure
- Always disclose AI usage in pull requests.
