# Session 2026-12-22 — Chapter 02 IoC Container, Dependency Injection, and Bean Lifecycle

## Done

- Authored and independently verified `book/02-spring-boot-4-2/02-ioc-container-and-beans.md`
  (`02.ioc-container-and-beans`, junior, `java=25`, `spring-framework=7.1.1`,
  `spring-boot=4.2.1`):
  - Research packet `sources/excerpts/02-ioc-container-and-beans.md` built from live
    Spring Framework 7.0/7.1/7.1.1 reference docs, javadocs, release notes, Spring Boot
    4.2 docs, and three in-scope books (Pro Spring Boot 4, Learning Spring Boot 4,
    Spring Start Here). Book locators are explicitly PDF page numbers.
  - Coverage: IoC/DI mental model, `BeanFactory`/`ApplicationContext`, bean definitions
    and naming/overriding, constructor vs setter injection, `@Autowired`/`@Primary`/
    `@Fallback`/`@Qualifier`, component scanning, `@Configuration`/`@Bean`/CGLIB/lite
    mode, scopes and prototype injection, lifecycle callback order, Framework 7.0/7.1
    changes (`javax.*` removal, `BeanRegistrar`/`BeanRegistry`, `containsBean`, etc.),
    Boot 4.2 defaults (`allow-bean-definition-overriding=false`,
    `allow-circular-references=false`, `lazy-initialization=false`), alternatives,
    decision guide, production checklist, pitfalls, verified example, self-check,
    sources, changelog.
  - Added 26 official source entries to `sources/registry/official-sources.yaml`
    (86 -> 112 tier-1 sources): Spring Framework reference pages, 7.0/7.1 release notes,
    `BeanRegistrar`/`BeanRegistry`/`Fallback` javadocs, and Boot 4.2 reference/property
    pages. Chapter cites 27 official ids (including existing 7.1 release notes) + 3 books.
- Built verified example `code/java-ioc-container-and-beans/`:
  - Gradle 9.9.4 wrapper, Kotlin DSL, Java 27 toolchain, Boot 4.2.1 BOM +
    `spring-boot-starter` and test starter; resolves Spring Framework 7.1.1.
  - `IocDemoApplication` + `app/` classes: `MessageFormatter`, `FormalMessageFormatter`,
    `GreetingService`, `GreetingConfiguration`.
  - Tests (12 total, deterministic): `BootContextTest` (1), `InjectionTest` (4),
    `BeanNamingAndOverrideTest` (3), `BeanRegistrarTest` (1),
    `ScopesAndLifecycleTest` (3).
  - `(cd code/java-ioc-container-and-beans && ./gradlew clean test --rerun-tasks
    --console=plain)` -> BUILD SUCCESSFUL, 12 tests, 0 failures/errors/skipped on
    Temurin 25.0.5.1+2-LTS.
- Independent fresh-context reviewer subagent checked draft vs packet, registry, book
  extracts, live official sources, and code: PASS, no blocking findings. Five minor
  findings fixed:
  1. "mirror order" -> "same order" for destruction callbacks (docs wording).
  2. Added `.description("New counter per lookup")` to the `BeanRegistrar` snippet.
  3. `static class ManagedResource` in the lifecycle snippet to match test code.
  4. Reworded singleton-per-bean-definition sentence.
  5. Marked book locators explicitly as PDF pages in packet/frontmatter/citations.
  Recorded in `meta/verifications/02-ioc-container-and-beans.md`; chapter set to
  `status: verified`, `verified_at: "2026-12-22"`.
- Bookkeeping: updated `meta/coverage-matrix.md` row 2, `book/02-spring-boot-4-2/README.md`,
  root `README.md` phase summary, `meta/STATE.md` (9 verified / 77 outline, registries
  112 official sources, verified chapter/code list, gates), and
  `meta/sessions/NEXT-SESSION.md`.

## Verification

- 27 cited official URLs HTTP-checked live: 200/200.
- `python3 scripts/verify_kb.py` — 86 chapters | statuses: 9 verified, 77 outline | errors: 0.
- `python3 scripts/verify_sources.py` — 22 version rows, 112 official sources.
- `python3 -m unittest discover -s tests -v` — 69 tests, OK.
- `.venv/bin/zensical build` — no issues.
- `(cd code/java-ioc-container-and-beans && ./gradlew clean build --console=plain)` —
  BUILD SUCCESSFUL; `--rerun-tasks` test run 12 tests, 0 failures.
- `git diff --check` — clean.

## Open / notes

- Next chapter: `book/02-spring-boot-4-2/03-auto-configuration-and-starters.md`
  (`02.auto-configuration-and-starters`), then the rest of volume 02 and remaining
  volumes.
- Verifier caveats: module configures no Spotless/Checkstyle beyond `test`; Hibernate
  Validator 9.2 `BeanProvider` claim is based on Framework release notes, not exercised
  against the HV library.
- Bookmark backlog: 47 `_Review/Suggested` remain; bookmark repo `Projects/Bookmark`
  at local commit `e657c56` (not pushed). Raw Chrome export still contains deletion-list
  IDs 1184 and 83 until owner re-imports curated file.
- Branch `phase-0-foundation`; local commit only, no push.
