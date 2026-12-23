# AGENTS.md

Guidance for coding agents working in `artan-commons-utils`.

## Project Overview

- Artifact: `ir.artanpg.commons:commons-utils` (parent: `artan-parent`).
- Java 21 (preview features enabled), Maven (`./mvnw`), JUnit 5 + AssertJ.
- Source root package: `ir.artanpg.commons.utils`.
- Purpose: miscellaneous utility classes (strings, arrays, collections, jalali time, etc.).

## Build & Test

- Compile: `./mvnw -q compile`
- Run tests + coverage: `./mvnw verify -Pexecute-tests`
- Checkstyle: `./mvnw validate -Pformat`
- Full check (tests + style): `./mvnw clean verify -Pexecute-tests,format`
- Local build requires a JDK 21 **temurin** toolchain in `~/.m2/toolchains.xml` (see `README.md`).

## Code Style

- Follow `src/checkstyle/checkstyle.xml`; the `format` profile fails the build on violations.
- Match the existing style; prefer clear, readable code over clever code.
- Avoid reflection unless absolutely necessary.
- Keep changes minimal and focused on the requested task.

## Documentation Rules

1. Documentation must be written in English.
2. No line may exceed 80 characters.
3. Start each new paragraph with `<p>` (do not close it with `</p>`).
4. Insert a blank line before each new paragraph.
5. Wrap the words `null` and `empty` in `{@code }`.
6. Do not change the formatting or style of existing code.
7. The `@author` value must be taken from `CONTRIBUTORS.md`: in each new chat,
   ask which contributor to use from the names listed there. Use only the
   contributor's first and last name, never the email address.

## Test Writing Rules

All unit tests must follow `CONTRIBUTING.md` and these rules strictly:

1. Implement test scenarios using the BDD style.
2. Name test scenario methods as
   `<MethodUnderTest>_Should<ExpectedBehavior>_When<Condition>`.
3. Implement scenarios as `@Nested` classes, one per method of the class under
   test, in the same order as the source methods.
4. No comment is needed to separate `@Nested` classes from each other.
5. Every test scenario method must have a short, concise English
   `@DisplayName` describing what the scenario covers.
6. Use AssertJ for assertions, specifically static imports from
   `org.assertj.core.api.BDDAssertions`.
7. Avoid reflection in test scenarios where possible.
8. Use Awaitility instead of `Thread.sleep` when a test needs to wait.
9. For exception scenarios, always verify the message with `.hasMessage()`.
10. Use `.as()` with a complete yet concise description in assertions.
11. Place helper methods and test doubles at the end of the test class, after
    all `@Nested` classes.
12. Separate sections inside test methods with `// given`, `// when`, and
    `// then` comments. If a scenario has no given part, still add an empty
    `// given` comment. If when and then are the same, use `// when & then`.
13. Follow the rules defined in `src/checkstyle/checkstyle.xml`.
14. Aim for 100% coverage enforced by JaCoCo.
15. Test class names must end with `Tests`.
16. Every test class must have Javadoc in this format, where the author is
    taken from `CONTRIBUTORS.md` (ask which contributor in each new chat; use
    only the full name, never the email):

    ```java
    /**
     * Unit tests for {@link ClassName}.
     *
     * @author <Full Name>
     */
    ```

17. For exception scenarios, include the exception class name after
    `ShouldThrow` in the method name.
18. For methods that check a string is non-empty, cover `null`, `""`, and
    `"   "` scenarios.
19. If the class under test uses secondary classes and you need to understand
    their structure, ask for those classes instead of assuming or guessing.
20. Mark test methods that trigger
    "Passing 'null' argument to parameter annotated as non-null" warnings with
    `@SuppressWarnings("DataFlowIssue")` at the method level.
21. Define variables in the `// given` section on a single line where possible.
22. Separate helper methods and classes from the last test scenario with this
    comment block:

    ```java
    // -------------------------------------------------------------------------
    // Helpers and test doubles
    // -------------------------------------------------------------------------
    ```

23. Do not add Javadoc or comments to helper methods and classes.

## Do / Don't

- Do add tests under `src/test/java` for new behavior.
- Do not edit generated files or anything under `target/`.
- Do not commit, push, or change `pom.xml` versions unless explicitly asked.
- Do not reformat unrelated code.

## Project Structure

- `src/main/java/ir/artanpg/commons/utils/` — utility classes (incl. `time/` jalali API).
- `src/test/java/ir/artanpg/commons/utils/` — JUnit tests.
- `src/checkstyle/` — Checkstyle config and suppressions.
