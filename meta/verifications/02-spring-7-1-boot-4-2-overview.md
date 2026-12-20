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
