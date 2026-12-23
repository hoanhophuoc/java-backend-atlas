---
chapter: 02.auto-configuration-and-starters
verifier: researcher-web (fresh-context web-source verifier) + code/build check
date: 2026-12-22
result: pass
---

# Verification: Auto-Configuration and Starters

A fresh-context `researcher-web` subagent independently checked the chapter's
version-sensitive claims against the live official Spring Boot 4.2 reference, 4.2.1
Javadoc URLs, the Spring Boot 4.0 migration guide, the Spring Boot 4.2 release notes,
and the Spring modularization blog. Code compilation, tests, generated metadata, and
snippet-to-file correspondence were checked directly against the local module and
research packet.

## Claims checked

| # | Claim | Source | Match? | Notes |
|---|---|---|---|---|
| 1 | Opt-in via one `@EnableAutoConfiguration` or `@SpringBootApplication` on a primary `@Configuration` class | Boot 4.2: Auto-configuration | yes | Reference says add one or the other; only ever add one |
| 2 | Non-invasive back-off for user beans; applied after user-defined beans are registered | Auto-configuration; EnableAutoConfiguration Javadoc | yes | Confirmed verbatim |
| 3 | Discovery through `META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports`; one class per line; `#` comments; `$` nested classes; no component scanning, explicit `@Import` instead | Boot 4.2: Creating Your Own Auto-configuration | yes | Confirmed verbatim |
| 4 | `@AutoConfiguration` is `@Configuration(proxyBeanMethods = false)`, located via `ImportCandidates`, since 2.7.0; `before`/`after`/`beforeName`/`afterName`; meta-annotation needs name attributes; ordering affects bean-definition order, not creation order | AutoConfiguration Javadoc; reference | yes | Confirmed verbatim |
| 5 | `AutoConfiguration.replacements` maps old class to new class; imports file lists only the replacement | Boot 4.2: Creating Your Own Auto-configuration | yes | Confirmed verbatim |
| 6 | Condition annotations: `@ConditionalOnClass` ASM parsing and `@Bean` return-type caveat, nested `@Configuration` isolation, `name` in composed annotations; `@ConditionalOnMissingBean` return-type default, processed-so-far caveat, auto-configuration recommendation; `@ConditionalOnProperty` defaults and collection caveat; `@ConditionalOnBooleanProperty` since 3.5.0, default true, `matchIfMissing=false`; `@ConditionalOnExpression` early initialization caveat; resource and web conditions | Boot 4.2: Creating Your Own Auto-configuration; condition Javadocs | yes | Confirmed verbatim |
| 7 | Exclusions via annotation `exclude`/`excludeName`, `spring.autoconfigure.exclude`, combined use; only class name is public API; `--debug` conditions report; `ConditionEvaluationReportLoggingListener` | Auto-configuration reference; EnableAutoConfiguration Javadoc; Application Properties | yes | Confirmed |
| 8 | `@ConditionalOnMissingBean` ignores non-autowire/non-default candidates; class-level versus method-level prevents `@Configuration` registration as a bean | ConditionalOnMissingBean Javadoc; reference | yes | Wording checked against "prevents registration of the `@Configuration` class as a bean" |
| 9 | Boot 4 modularization: module/package/starter/test-module naming; Flyway/Liquibase starters; `web`→`webmvc`, `web-services`→`webservices`, `aop`→`aspectj`, `oauth2*`→`security-oauth2*`; classic starters; dual Boot 3/4 support discouraged; `DataSourceAutoConfiguration` package; Undertow removed | 4.0 Migration Guide; modularization blog; Boot 4.2 reference | yes | Confirmed; chapter avoids claiming the core `spring-boot-autoconfigure` jar was deleted |
| 10 | Boot 4.2: `RestTemplate`/`TestRestTemplate` and `RestTemplateAutoConfiguration` deprecated; Pulsar support/starter deprecated; `spring-boot-amqp` renamed to `spring-boot-rabbitmq` with `org.springframework.boot.rabbitmq` packages; `spring-boot-starter-amqp` generic AMQP 1.0; RabbitMQ AMQP 1.0 starter; AMQP 0.9 starter; Pulsar 2.0.8 final under Spring; sorting faster | Spring Boot 4.2 Release Notes | yes | Verifier flagged AMQP 0.9 starter detail; chapter updated with `spring-boot-starter-rabbitmq`, `spring-boot-starter-amqp-test`, and unchanged `spring.rabbitmq.*` properties |
| 11 | Starter conventions: single or split module; do not start module names with `spring-boot`; unique config namespace (not `server`, `management`, `spring`); empty starter jar; must reference `spring-boot-starter`; optional library dependencies; plain-text field Javadoc; record `@param`; `spring-boot-autoconfigure-processor` metadata | Boot 4.2: Creating Your Own Auto-configuration | yes | Confirmed verbatim |
| 12 | Testing: `ApplicationContextRunner` for non-web contexts; web runners; `FilteredClassLoader`; `AutoConfigurations`; runner does not work in native image | Boot 4.2: Creating Your Own Auto-configuration; ApplicationContextRunner Javadoc | yes | Confirmed verbatim |
| 13 | Book citations (`Pro Spring Boot 4`, `Learning Spring Boot 4`, `Spring Start Here`) match cited topics and PDF page locators in the packet | Local research packet and extracted texts | yes | Book citations are plain text; placeholder URLs were removed before verification |
| 14 | Frontmatter versions match `versions.yaml` (`java=25`, `spring-framework=7.1.1`, `spring-boot=4.2.1`); 16 official source ids + 3 book ids exist; prerequisites/related ids valid | Registry and `book/` tree | yes | `verify_kb.py` and `verify_sources.py` pass |

## Version-specific checks

- [x] Pinned versions match `sources/registry/versions.yaml` (Java 27, Spring Framework 7.1.1, Spring Boot 4.2.1); Boot 4.2.1 BOM resolves Framework 7.1.1 (verified by the module build).
- [x] New/deprecated/removed items match official Boot 4.0 migration guide and Boot 4.2 release notes.
- [x] Caveat recorded: `/4.2/` reference pages and `/4.2.1/api/java/` pages identify themselves as 4.2 development / "Spring Boot 4.2.0 API"; the chapter cites the 4.2.1 API URLs and 4.2 reference URLs without quoting the banner as a version fact.

## Code checks

- [x] Snippets match `code/java-auto-configuration-and-starters/` (`GreetingAutoConfiguration`, `GreetingProperties`, build dependencies, imports file, generated metadata).
- [x] Build/test output captured: `(cd code/java-auto-configuration-and-starters && ./gradlew clean build --console=plain)` -> BUILD SUCCESSFUL; JUnit XML reports 9 tests, 0 skipped, 0 failures, 0 errors on Temurin 25.0.5.1+2-LTS / Gradle 9.9.4.
- [x] Tests cover default beans, property binding, user-bean back-off, boolean property disable, missing-class back-off, real imports-file discovery, property exclusion, annotation exclusion, and generated imports/metadata resources.
- [x] Deterministic assertions only; no timing-dependent tests.

## Findings

1. [minor, fixed] Placeholder `https://example.invalid/no` book links in the draft were removed; book citations are plain-text locators with PDF pages.
2. [minor, fixed] Boot 4.2 AMQP table row did not name `spring-boot-starter-rabbitmq` for AMQP 0.9; added that starter, `spring-boot-starter-amqp-test`, generic AMQP 1.0 wording, and unchanged `spring.rabbitmq.*` properties. Packet updated with exact release-note excerpts.
3. [minor, fixed] §4 modularization row and §3.4 wording could imply the core `spring-boot-autoconfigure` jar was removed; clarified that core annotations/conditions remain in `spring-boot-autoconfigure` and technology auto-configurations moved to focused modules.
4. [minor, fixed] Pitfall 1 stated a specific "registered twice" consequence not explicit in the documentation; reworded to the documented discovery/ordering contract.
5. [minor, fixed] Added "Book:" prefix to book citations for consistent inline citation style.

## Verdict

pass — no blocking findings. The fresh-context verifier found no invented API or substantive mismatch in the twelve claim groups; all version-sensitive claims, Boot 4.0/4.2 changes, starter conventions, condition semantics, and testing caveats were confirmed against official sources. The code module builds cleanly with 9 passing tests. Chapter marked `verified` with `verified_at: 2026-12-22`.

## Latest-only revision verification (2026-12-23)

- **Direction:** latest-only migration to Java 27 and Spring Boot 4.2.1 / Framework
  7.1.1, current APIs only.
- **Sources checked (2026-12-23):** Spring Framework 7.1.1 and Spring Boot 4.2.1
  reference docs/Javadoc/release notes plus official JEP facts for Java 27. Independent
  web verifier confirmed the pinned baseline; verifier fixes were applied (JEP 533
  `Joiner` defaults; Boot Set/Map binding claim limited to indexed property
  harmonization in chapter 05).
- **Code:** `./gradlew test build` passes on Temurin 27.0.1.1; 9 tests.
- **Result:** pass; chapter and packet updated in place for re-verification.
