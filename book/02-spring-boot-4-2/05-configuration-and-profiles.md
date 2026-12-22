---
id: 02.configuration-and-profiles
title: Configuration Properties, Profiles, and Validation
part: 02-spring-boot-4-2
chapter: 5
level: middle
status: outline
verified_at: null
versions:
  java: '25'
  spring-boot: 4.2.1
sources: []
prerequisites: []
related: []
tags:
- spring-boot
- config
---

# Configuration Properties, Profiles, and Validation

> **Status:** outline — structure only, no verified claims yet.
> Author this chapter via `meta/authoring-protocol.md` (research packet → draft → independent verification).

## 1. Why it matters / mental model

- **Why it matters:** most production incidents start with wrong configuration, an active profile mismatch, or a property that silently fails to bind.
- **Mental model:** externalized property sources flow through Environment → binder → `@ConfigurationProperties` objects and `Environment` lookups; profiles filter which beans/config activate.
- **Learning outcomes:** order property sources; bind typed config records; design profiles safely; validate config at startup; test config overrides.
- **Prerequisites / artifact:** chapter 02 IoC, chapter 03 auto-configuration; build a typed, validated config module with profile-specific tests.

## 2. How it works (deep dive)

- Property sources and precedence: command line, env vars, config files, profile-specific files, defaults, test property sources; how overrides win.
- `@ConfigurationProperties`: relaxed binding rules, constructor binding, records, nested/maps/lists, validation, `@Validated`, defaults, metadata Javadoc.
- Profiles: `@Profile`, `spring.profiles.active`, include/group, profile expressions, config tree imports, ordering, and anti-patterns of environment-specific beans.
- Startup failure analysis and binding diagnostics; `application.yaml` vs `.properties`; placeholders; secret handling and encrypted/sourced config.
- Testing configuration: `ApplicationContextRunner`, `@SpringBootTest(properties=...)`, profile activation, test slices, and avoiding real secrets.
- Operational concerns: refresh/restart semantics, externalized config in containers, config drift, and safe defaults.

## 3. Modern usage (java 25 / spring-boot 4.2.1)

- **Version-pinned setup:** Boot 4.2.1 BOM, Java 25 toolchain, `spring-boot-starter`, `spring-boot-starter-validation`; config classpath with YAML/properties profiles.
- **Guided labs:** bind a validated record from env/file/CLI overrides; run one context per profile and prove bean selection with `ApplicationContextRunner`; induce a binding failure and read the report.
- **Best practices:** prefer typed properties over scattered `@Value`; validate at startup; keep profiles small; externalize secrets; document every key.
- **Code module (planned):** `code/java-configuration-and-profiles/` — not written.

## 4. What changed, deprecated, or removed

- Boot 4 property/source changes and modular starter impact on config classes.
- Deprecated or renamed configuration properties relevant to the chapter; document replacements.
- `@ConfigurationProperties` binding behavior, record/constructor support, and validation constraints in the pinned line.

## 5. Alternatives and trade-offs

- **`@ConfigurationProperties` vs `@Value`:** typed, testable, validated config vs quick single-value injection; avoid scattered `@Value` for groups.
- **Profiles vs property files vs external config service:** profiles are simple for builds/environments; external config adds runtime flexibility but new failure modes.
- **YAML vs properties:** YAML groups structure; properties are flat and explicit; pick one convention per repo.
- **When not to use profiles:** do not encode arbitrary business variants in profiles; use explicit feature properties or strategy beans.

## 6. Decision guide

| Situation | Prefer | Avoid / note |
|---|---|---|
| Group of related settings | Validated `@ConfigurationProperties` record/class | Many scattered `@Value` fields |
| Environment-specific infrastructure | Profile-specific property files with same keys | `@Profile` on core domain beans |
| Missing/invalid config | Fail fast at startup with binding error | Silent fallback to risky defaults |
| Secrets in production | External/secret manager injection | Committing secrets to YAML/properties |

## 7. Production checklist

- [ ] Every configuration key is typed, documented, and validated at startup.
- [ ] Defaults are safe for production; secrets never live in git.
- [ ] Active profiles and override order are visible in startup diagnostics.
- [ ] Tests cover default, profile, and invalid-config cases.
- [ ] Config changes have an operational rollout/rollback plan.

## 8. Pitfalls

1. **Silent binding failures** — wrong relaxed names or missing setters leave defaults; use validation and binder tests.
2. **Profile explosion** — overlapping profiles create unpredictable bean sets; use groups and explicit activation tests.
3. **Secret leakage** — logging config or actuator endpoints can expose credentials; mask and restrict.
4. **Testing with production-like defaults only** — test invalid and overridden values too.
5. **Assuming config refresh works everywhere** — restart/refresh semantics depend on components; document them.

## 9. Verified example

Path: `code/` — not written yet.

- **Planned lab:** typed config record with nested settings and validation; profile-specific bean selection; override precedence test; invalid property failure test.
- **Evidence required at verification:** Gradle build/test output, binding failure report, and deterministic context tests.

## 10. Self-check

1. What is the property-source precedence order in Spring Boot?
2. How does relaxed binding map environment variables to property names?
3. When should you use profiles versus a normal typed property?
4. How do you prove configuration binds and validates correctly in tests?

## 11. Sources

- **Target official sources:** Spring Boot 4.2 externalized configuration, profiles, `@ConfigurationProperties`, validation, testing, application properties appendix, release notes/migration guide.
- **Volume books:** Pro Spring Boot 4; Learning Spring Boot 4; Cloud Native Spring in Action.
- **Packet plan:** create `sources/excerpts/02-configuration-and-profiles.md` with verbatim excerpts and PDF locators.

## 12. Changelog

- 2026-12-17: created (outline).
- 2026-12-22: detailed chapter-specific outline added (plan only, no verified claims).
