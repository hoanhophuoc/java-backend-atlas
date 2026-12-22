---
id: 02.migration-spring-boot-3-to-4
title: Migrating from Spring Boot 3 to 4
part: 02-spring-boot-4-2
chapter: 7
level: senior
status: outline
verified_at: null
versions:
  java: '25'
  spring-framework: 7.1.1
  spring-boot: 4.2.1
sources: []
prerequisites: []
related: []
tags:
- spring-boot
- migration
---

# Migrating from Spring Boot 3 to 4

> **Status:** outline — structure only, no verified claims yet.
> Author this chapter via `meta/authoring-protocol.md` (research packet → draft → independent verification).

## 1. Why it matters / mental model

- **Why it matters:** Boot 4 is a major ecosystem move (Jakarta baseline, modular starters, Jackson 3, Framework 7, Hibernate 7, Security 7); a missed rename or removed API blocks the build at the worst time.
- **Mental model:** migration as a dependency-and-API dependency graph: BOM/plugin → starters/modules → packages/imports → behavior/config → tests → deployment/runtime.
- **Learning outcomes:** assess migration risk; replace removed APIs/starters; migrate Jackson configuration; convert tests; validate behavior and rollback.
- **Prerequisites / artifact:** chapters 02–04 and Spring/JPA/Security basics; produce a migration checklist and a small migrated sample app.

## 2. How it works (deep dive)

- Pre-migration inventory: Java version, Boot BOM, starters, third-party libraries, Jackson usage, custom auto-configuration, test annotations, deprecated properties.
- Boot 4 module/package layout: technology modules under `org.springframework.boot.<tech>`, test modules, starters (`webmvc`, `validation`, etc.), classic starters as temporary bridge.
- Spring Framework 7 removals/deprecations: Jackson 2 fallback, legacy path matching options, `AntPathMatcher`, XML MVC namespace, `RestTemplate`, Servlet/Jakarta baseline.
- Jackson 3 migration: `tools.jackson` vs `com.fasterxml.jackson.annotation`, `JsonMapper`/`XmlMapper`, `@JacksonComponent`/`@JacksonMixin`, customizers, property moves (`spring.jackson.json.*`).
- Test migration: `@MockBean`/`@SpyBean` removal, `@SpringBootTest` MockMvc behavior, test module starter names and imports.
- Hibernate 7/Spring Data 4/Security 7 touchpoints, configuration property changes, logging/metrics differences, and runtime verification.

## 3. Modern usage (java 25 / spring-framework 7.1.1 / spring-boot 4.2.1)

- **Version-pinned setup:** Boot 4.2.1 BOM, Java 25 toolchain, Gradle 9.9.4; use `spring-boot-starter-webmvc`, `spring-boot-starter-validation`, and `spring-boot-starter-webmvc-test` in the target sample.
- **Guided labs:** migrate a Boot 3-style controller/test sample to Boot 4 patterns; convert Jackson 2 customization to Jackson 3; replace `RestTemplate` with `RestClient`; run before/after tests.
- **Best practices:** migrate in small commits; keep a compatibility checklist; test each layer; avoid dual Boot 3/4 artifacts.
- **Code module (planned):** `code/java-boot-3-to-4-migration/` — not written.

## 4. What changed, deprecated, or removed

- Starter/module renames and removals, package moves, test module conventions, classic starters.
- Jackson 2 deprecated/default shift, renamed annotations/customizers, property moves, mapper bean replacement.
- Removed/deprecated Framework 7/Boot 4 APIs and configuration properties; `RestTemplate`/`TestRestTemplate` deprecation.
- Hibernate/Spring Data/Security changes relevant to a Boot 3 → 4 migration; verify exact versions in release notes.

## 5. Alternatives and trade-offs

- **Big-bang upgrade vs incremental migration:** big-bang is fast for small apps but risky; incremental uses compatibility bridges/classic starters but prolongs dual maintenance.
- **Classic starter vs focused starter:** classic reduces immediate rename work; focused starter is the target state.
- **Jackson 3 now vs Jackson 2 stopgap:** Jackson 3 is the target; a temporary Jackson 2 module may help but adds migration debt.
- **Rewrite vs refactor:** rewrite only when the app is small or architecture is already changing; otherwise migrate in place with tests.
- **When not to migrate yet:** if critical dependencies lack Boot 4 support, build a spike and wait or isolate them behind an adapter.

## 6. Decision guide

| Situation | Prefer | Avoid / note |
|---|---|---|
| Small app with good tests | Direct Boot 4 upgrade in one branch | Mixing feature work with migration |
| Large app with many modules | Incremental module-by-module migration | Big-bang cutover without rollback |
| Custom Jackson module/annotation | Migrate to Jackson 3 equivalents | Leaving deprecated `tools.jackson`-unaware code |
| Many test failures on annotations | Replace `@MockBean`/`@SpyBean`, add `@AutoConfigureMockMvc` | Ignoring slice/test module changes |
| Blocking third-party library | Isolate adapter and track vendor support | Forcing unsupported module in production |

## 7. Production checklist

- [ ] Dependency graph checked for Boot 4-compatible versions and removed libraries.
- [ ] All starters/modules and package imports migrated; no deprecated `spring-boot-starter-web` in new code.
- [ ] Jackson 3 configuration/customizers/properties migrated and serialization tests pass.
- [ ] Test suite migrated (`@MockitoBean`, test starters/imports) and integration tests pass.
- [ ] Runtime config, metrics, health, and deployment smoke tests pass after upgrade.
- [ ] Rollback plan and staged rollout are documented.

## 8. Pitfalls

1. **Migrating code before dependencies** — compile errors pile up; align BOM/third-party versions first.
2. **Missing transitive package moves** — auto-configuration classes moved under technology modules; update imports/exclusions.
3. **Jackson annotation misconception** — annotations stay `com.fasterxml.jackson.annotation` while core/databind use `tools.jackson`; mixed imports cause subtle failures.
4. **`@SpringBootTest` MockMvc surprise** — tests assuming implicit MockMvc fail after Boot 4; add `@AutoConfigureMockMvc`.
5. **Keeping classic starters forever** — they are a bridge, not the target architecture.
6. **No behavior baseline** — without pre-migration characterization tests, silent config/HTTP changes go unnoticed.

## 9. Verified example

Path: `code/` — not written yet.

- **Planned lab:** Boot 4.2.1 sample showing old-vs-new starter/test/Jackson patterns, with tests for web validation, JSON serialization, and client calls.
- **Evidence required at verification:** Gradle build/test output, migration diff checklist, and before/after behavior evidence.

## 10. Self-check

1. What is the safe order for a Boot 3 → 4 migration?
2. Which test annotations and starter names change in Boot 4?
3. How do Jackson 3 package and annotation names differ?
4. How would you roll back a failed migration?

## 11. Sources

- **Target official sources:** Spring Boot 4.0 migration guide, Boot 4.2 release notes, Spring Framework 7.0/7.1 release notes, Boot 4.2 reference and application properties, Jackson 3 migration notes.
- **Volume books:** Pro Spring Boot 4; Learning Spring Boot 4; Cloud Native Spring in Action.
- **Packet plan:** create `sources/excerpts/02-migration-spring-boot-3-to-4.md` with exact migration excerpts and locators.

## 12. Changelog

- 2026-12-17: created (outline).
- 2026-12-22: detailed chapter-specific outline added (plan only, no verified claims).
