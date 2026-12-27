---
chapter: 13.ai-observability-and-evaluation
verifier: independent researcher-web source check (fresh context)
date: 2026-12-26
result: pass
---

# Verification: AI Observability and Evaluation

## Claims checked

| # | Claim | Source | Match? | Notes |
|---|---|---|---|---|
| 1 | Observations `spring.ai.chat.client`, `spring.ai.advisor`, `db.vector.client.operation`; chat keys `gen_ai.system=spring_ai` and `spring.ai.kind=chat_client`; `ObservationRegistry` in ChatClient and SimpleVectorStore builders | Spring AI Observability | yes with caveat | Vector-store observations use `db.system` and `spring.ai.kind=vector_store`, not `gen_ai.system`; `spring.ai.tool` and `gen_ai.client.operation` are also emitted. |
| 2 | Privacy properties and defaults | Spring AI Observability | yes | All seven property names confirmed with default `false`; prompt/completion content is not exported by default. |
| 3 | `RelevancyEvaluator`, `FactCheckingEvaluator` in `org.springframework.ai.chat.evaluation`; `{document}`/`{claim}` prompt; `EvaluationRequest`/`EvaluationResponse` | Spring AI Evaluation Testing | yes with correction | Evaluators are in `spring-ai-client-chat`; `EvaluationRequest`/`EvaluationResponse` are in `org.springframework.ai.evaluation`. |
| 4 | `spring-ai-test` and `TestObservationRegistry` testing support | spring-ai-test module README; Micrometer observation test | yes with correction | `TestObservationRegistry` is `io.micrometer.observation.tck.TestObservationRegistry` from `micrometer-observation-test`; `spring-ai-test` supplies contract and vector test utilities. |
| 5 | `Usage` exposes prompt/completion/total tokens | Spring AI Token Usage Handling | yes | Usage is cumulative across multi-step flows such as tool loops. |
| 6 | `gen_ai.client.token.usage` metric | Spring AI observability / OTel GenAI conventions | yes with correction | The cited Micrometer GenAI URL returns 404; the metric is an OpenTelemetry GenAI convention name defined and emitted by Spring AI (`AiObservationMetricNames.TOKEN_USAGE`). Spring AI 2.1 still emits this name. |

## Version-specific checks

- [x] Pinned versions match `sources/registry/versions.yaml`: Java 27, Spring Boot 4.2.1, Spring AI 2.1.1.
- [x] No legacy observability/evaluation API is used; Micrometer observations and current evaluator APIs only.
- [x] Privacy defaults are recorded as `false` and matched by `application.yml`.

## Code checks

- [x] Snippets correspond to `eval/EvaluationHarness.java`, `eval/AiUsageLedger.java`, `eval/PromptRedactor.java`, `ai/eval-dataset.json`, `application.yml`, and `config/AiConfiguration.java`.
- [x] `AiObservabilityAndEvaluationTest` (9 tests) covers relevancy pass/fail, fact-checking verdict, dataset load and deterministic pass, gate blocking, redaction, ledger/budget, observations, and privacy defaults.
- [x] `AiArtifactsTest` (3 tests) covers policy artifacts, dataset JSON shape, and the knowledge sample.
- [x] `./gradlew --no-daemon clean test build` — 52 tests, 0 failures.

## Findings

1. [blocking, applied] The source attributed for `gen_ai.client.token.usage` (`https://docs.micrometer.io/micrometer/reference/reference/gen-ai.html`) returns 404 and is not a Micrometer GenAI page. Replaced with OpenTelemetry GenAI Semantic Conventions, noted that Spring AI defines/emits `gen_ai.client.token.usage`, and updated the official source registry (removed the broken entry, added `otel-genai-semconv`).
2. [minor, applied] Clarified that `gen_ai.system=spring_ai` comes from the chat client observation while vector-store observations carry `db.system`; corrected evaluator and `EvaluationRequest`/`EvaluationResponse` package descriptions and the Micrometer/spring-ai-test attribution.
3. [minor, applied] Added the `spring-ai-test` module source and relabeled `api/testing.html` as Evaluation Testing in the packet, chapter, and registry.

## Verdict

pass after corrections — evaluation and observability claims match Spring AI 2.1 and OpenTelemetry documentation; the broken metric source was replaced, package/key nuances were corrected, and the lab passes 52 tests.
