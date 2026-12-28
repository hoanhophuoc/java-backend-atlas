---
chapter: 13.spring-ai-2-basics
verifier: independent researcher-web source check (fresh context)
date: 2026-12-26
result: pass
---

# Verification: Spring AI 2.1 Fundamentals

## Claims checked

| # | Claim | Source | Match? | Notes |
|---|---|---|---|---|
| 1 | Spring AI 2.1.x builds on Spring Boot 4.2.x; BOM 2.1.1 exists | docs.spring.io/spring-ai project-setup; repo1 Maven BOM POM | yes | 2.1.x requires Java 17+ and Spring Boot 4.2.x; BOM 2.1.1 published 2026-12-17. Java 27 is compatible through Boot 4.2, not a Spring AI floor. |
| 2 | 2.1.1 is built on Boot 4.2.1, bundles MCP SDK 2.2.1, fixes CVE-2026-59490/59491/59493 | spring.io 2.1.1 release blog | yes | Exact fixes and MCP SDK version confirmed. |
| 3 | ChatClient fluent prompts, templated system/user, call, stream Flux, defaults | docs.spring.io/spring-ai Chat Client | yes | `call()` and `stream().content()` confirmed; defaults include system text, options, advisors, tools. |
| 4 | `entity`/`responseEntity` JSON mapping; `validateSchema()` retries with feedback | Spring AI Structured Output | yes | Schema generated from type; validation error appended and call retried up to 3 attempts by default; typed output is blocking-only. |
| 5 | `SafeGuardAdvisor`, `GuardrailRefusal.isRefusal`, `GuardrailRefusalException` | Spring AI Guardrails | yes | Builder takes sensitive words and failure response. Checks every message, including system text and history. `entity()` throws; `responseEntity()` returns null entity. |
| 6 | `Usage` exposes prompt/completion/total tokens | Spring AI Token Usage Handling | yes | `getPromptTokens`, `getCompletionTokens`, `getTotalTokens` confirmed. |
| 7 | `spring-ai-test` module and testing support | spring-ai-test Maven artifact and module README; Micrometer observation test | yes with correction | `api/testing.html` is the evaluation testing page (evaluators in `spring-ai-client-chat`). Test utilities live in `spring-ai-test`; Micrometer `TestObservationRegistry` is from `micrometer-observation-test`. |

## Version-specific checks

- [x] Pinned versions match `sources/registry/versions.yaml`: Java 27, Spring Boot 4.2.1, Spring AI 2.1.1.
- [x] No legacy/deprecated/removed API appears in the chapter; labs compile with `-Xlint:deprecation` with no warnings.
- [x] Current 2.1 APIs only: `ChatClient`, `entity`/`responseEntity`, `SafeGuardAdvisor`, `GuardrailRefusal`, `Usage`.

## Code checks

- [x] Snippets correspond to `code/java-spring-ai/src/main/java/atlas/springai/{chat,support,config,web}`.
- [x] `cd code/java-spring-ai && ./gradlew --no-daemon clean test build` — 52 tests, 0 failures.
- [x] `AiBasicsTest` (8 tests) covers prompts, entity mapping, schema retry, Bean Validation, streaming, guardrail refusal, `GuardrailRefusalException`, and usage; `AiWebIntegrationTest` (6 tests) covers HTTP paths.

## Findings

1. [minor, applied] The verifier corrected the testing citation: `api/testing.html` documents evaluation testing, not general test helpers. The packet and chapter now cite the `spring-ai-test` module README and Micrometer `TestObservationRegistry`; the official source registry gained `spring-ai-test-module` and `spring-ai-testing` is labeled Evaluation Testing.
2. [minor, applied] The chapter now states that `SafeGuardAdvisor` scans every message (system text included), that typed output is blocking-only, that schema validation retries up to three attempts, and that `responseEntity` returns a null entity on refusal (the service checks `GuardrailRefusal.isRefusal` before validating and throws `GuardrailRefusalException`).
3. [minor, noted] Spring AI 2.1.x documents Java 17+; Java 27 is supported through Spring Boot 4.2 requirements. The chapter pins Java 27 as the book target, not as a Spring AI minimum.

## Verdict

pass — all seven claim groups match official Spring AI 2.1 documentation and the release blog; citations and guardrail nuances were corrected and the lab passes 52 tests.
