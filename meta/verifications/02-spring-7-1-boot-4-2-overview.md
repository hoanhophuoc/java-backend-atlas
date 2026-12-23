---
chapter: 02.spring-7-1-boot-4-2-overview
verifier: researcher-web (fresh-context subagent)
date: 2026-12-17
result: pass
---

# Verification: Spring Framework 7.1 and Spring Boot 4.2: What's New

## Claims checked

| # | Claim | Source | Match? | Notes |
|---|---|---|---|---|
| 1 | Boot 4.2.0 date and requirements (Java 17–27, Framework 7.1.0+, Gradle 8.14+/9.x, Maven 3.6.3+, Tomcat 11/Jetty 12.1, GraalVM 25) | Spring requirements, release record | yes | |
| 2 | Boot 4.2 features: AMQP 1.0 starters/rename, OTel conventions/OTLP, LDAP SSL bundle, Buildpacks cache/builder, nested-jar startup, WebFlux multipart limits, Kafka admin namespaces, GraphQL methods | Boot 4.2 release notes | yes | |
| 3 | RestTemplate/TestRestTemplate/Pulsar deprecations; forwarded-header property migration and header naming | Boot 4.2 release notes | yes | |
| 4 | Framework 7.1 baselines Jackson 3.1, Hibernate 7.4, HtmlUnit 5.4 | Framework 7.1 notes | yes | |
| 5 | HandlerMappingIntrospector removed, DefaultPreFlightRequestHandler | Framework 7.1 notes | yes | |
| 6 | Unhandled-exception problem details | Framework 7.1 notes, Error Responses doc | **no -> fixed** | Rendering unhandled exceptions as problem details is **opt-in** via `WebMvcConfigurer#configureProblemDetails` + `renderUnhandledExceptions(true)` (default false); chapter and packet corrected |
| 7 | Framework 7.1 additions QUERY, multipart converter, JdbcClient batch, JsonUnit, JPA 4/Hibernate 8 support | Framework 7.1 notes | yes | |
| 8 | Framework 7.1 breaking changes: timeouts, MIME parsing, static root, RestClient defaults, JAXB, PropertySource, binding depth 100/5 | Framework 7.1 notes | yes | |
| 9 | Framework 7.1 deprecations and removal timing (RestTemplate removal planned Framework 8.0) | Framework 7.1 notes | yes | |
| 10 | `spring-boot-starter-web` deprecated in favor of `webmvc` | Boot build-systems docs, modularization blog | yes | Rename is a Boot 4.0 change, not new in 4.2; chapter wording adjusted |
| 11 | Maven Central has spring-boot-gradle-plugin 4.2.0 and spring-core 7.1.0 | Maven Central | yes | |

## Version-specific checks

- [x] Pinned versions match `sources/registry/versions.yaml` (verified 2026-12-17)
- [x] Deprecated/removed list matches official release notes
- [x] New features described match official docs

## Code checks

- [x] Snippets correspond to files in `code/spring-boot-4-2-overview/`
- [x] `./gradlew build` -> BUILD SUCCESSFUL (bootJar + MockMvc test)
- [x] Dependencies resolve Spring Boot 4.2.0 via BOM and `spring-boot-starter-webmvc`

## Findings

1. [fixed] Problem-detail rendering for unhandled exceptions is opt-in (`renderUnhandledExceptions(true)`), not default; fixed in TL;DR, deep dive, usage, pitfalls, self-check and packet.
2. [fixed] Starter rename attributed to Boot 4.0 migration, not 4.2-specific.

## Verdict

pass — all claims supported after fixes.

## Refresh re-verification (2026-12-22)

- **Trigger:** Spring Boot 4.2.1 / Spring Framework 7.1.1 patch releases.
- **Verifier:** fresh-context subagent (`general`, session
  `ses_d648810d9ffeUxwlN337le8tDI`), read-only.
- **Result:** pass.
- **Claims re-checked:**
  - Spring Boot 4.2.1 published 2026-12-18T09:49:46Z; gRPC reflection disabled by
    default (`spring.grpc.server.reflection.enabled=true` restores it);
    `spring.grpc.server.inbound.message.max-size` and `inbound.metadata.max-size`
    accept `-1` for unlimited; dependency upgrades match the 4.2.1 BOM POM.
  - Spring Framework 7.1.1 published 2026-12-17T18:01:15Z; web data-binding
    default nesting depth 5 (was 100 in 7.1.0), plain `DataBinder`/`BeanWrapper`
    and constructor binding default 100; excess request parameters that match a
    target property yield 400 in MVC/WebFlux (7.1.0 ignored property paths and
    returned 500 for constructor binding); `setMaxNestedPathDepth()` /
    `setMaxNestedConstructorDepth()`; Hibernate Validator 9.2 `BeanProvider` SPI
    support; `@ConcurrencyLimit` timeout support.
  - System Requirements page re-checked 2026-12-22: still labels Spring Boot
    4.2.0; Java 17–27, Framework 7.1.0+, Gradle 8.14+/9.x, Maven 3.6.3+,
    Tomcat 11.0.x/Jetty 12.1.x, GraalVM 25+. Wording kept as "4.2 line requires
    Framework 7.1.0+; 4.2.1 manages 7.1.1".
- **Code:** `(cd code/spring-boot-4-2-overview && ./gradlew clean build)` ->
  BUILD SUCCESSFUL (1 MockMvc test, 0 failures); `dependencies` resolves
  `spring-boot-dependencies:4.2.1`, `spring-core:7.1.1`, `spring-webmvc:7.1.1`.
- **Gates:** `python3 scripts/verify_kb.py`, `python3 scripts/verify_sources.py`,
  `python3 -m unittest discover -s tests`, `.venv/bin/zensical build` -> pass.
- **Findings:** no blocking findings; locator updated to include
  `Attention Required`.

## Latest-only revision verification (2026-12-23)

- **Direction:** latest-only migration to Java 27 and Spring Boot 4.2.1 / Framework
  7.1.1, current APIs only.
- **Sources checked (2026-12-23):** Spring Framework 7.1.1 and Spring Boot 4.2.1
  reference docs/Javadoc/release notes plus official JEP facts for Java 27. Independent
  web verifier confirmed the pinned baseline; verifier fixes were applied (JEP 533
  `Joiner` defaults; Boot Set/Map binding claim limited to indexed property
  harmonization in chapter 05).
- **Code:** `./gradlew test build` passes on Temurin 27.0.1.1; 1 tests.
- **Result:** pass; chapter and packet updated in place for re-verification.
