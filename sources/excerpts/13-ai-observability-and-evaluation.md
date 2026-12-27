---
id: packet.13.ai-observability-and-evaluation
chapter: 13.ai-observability-and-evaluation
created: 2026-12-26
updated: 2026-12-26
versions: { java: "27", spring-boot: "4.2.1", spring-ai: "2.1.1" }
status: complete
---

# Research Packet: AI Observability and Evaluation

## Official excerpts (accessed 2026-12-26)

- Spring AI: Observability — https://docs.spring.io/spring-ai/reference/observability/index.html
  - Spring AI instruments chat client, advisor, tool, and vector store operations with Micrometer observations; chat client observations carry `gen_ai.system=spring_ai` and `spring.ai.kind=chat_client`, advisor observations carry `spring.ai.kind=advisor`, and vector store observations carry `db.system` and `spring.ai.kind=vector_store`. High-cardinality content keys should stay on traces or be disabled.
  - Observation names include `spring.ai.chat.client`, `spring.ai.advisor`, `spring.ai.tool`, `gen_ai.client.operation`, and `db.vector.client.operation`; token usage is exposed through observation and response metadata. Spring AI defines the `gen_ai.client.token.usage` metric name, following OpenTelemetry GenAI semantic conventions.
  - Prompt and completion logging are disabled by default; production should keep content logging off unless an approved debug session enables it.
  - Spring AI exposes properties including `spring.ai.chat.client.observations.log-prompt`, `log-completion`, `spring.ai.chat.observations.log-prompt`, `log-completion`, `include-error-logging`, `spring.ai.tools.observations.include-content`, and `spring.ai.vectorstore.observations.log-query-response`.
- Spring AI: Evaluation Testing — https://docs.spring.io/spring-ai/reference/api/testing.html
  - `RelevancyEvaluator` and `FactCheckingEvaluator` live in `org.springframework.ai.chat.evaluation`; `EvaluationRequest` and `EvaluationResponse` live in `org.springframework.ai.evaluation`. Micrometer `TestObservationRegistry` from `micrometer-observation-test` verifies observations; the `spring-ai-test` module supplies test utilities.
- Spring AI: Token Usage Handling — https://docs.spring.io/spring-ai/reference/api/usage-handling.html
  - `ChatResponse.getMetadata().getUsage()` returns `Usage` with prompt, completion, and total tokens; applications record usage per tenant/feature and compute cost from configured rates.
- Spring AI: Guardrails — https://docs.spring.io/spring-ai/reference/resilience/guardrails.html
  - Guardrails such as `SafeGuardAdvisor` can refuse unsafe input/output; track refusals and redact prompt content before logging or feedback capture.
- OpenTelemetry GenAI Semantic Conventions — https://opentelemetry.io/docs/specs/semconv/gen-ai/
  - OpenTelemetry GenAI conventions define token-usage and operation metrics/traces; Spring AI 2.1 emits `gen_ai.client.token.usage` and `gen_ai.system`. Low-cardinality keys belong on metrics and high-cardinality data on traces.
- OWASP Top 10 for LLM Applications — https://owasp.org/www-project-top-10-for-large-language-model-applications/
  - Prompt injection and sensitive information disclosure require input/output filters, secret redaction, least-privilege data handling, and monitoring.

## Books (in-scope locators)

- *AI Engineering* (2025): ch. 2 and ch. 7–8 on evaluation, LLM-as-judge, retrieval/answer metrics, cost/latency monitoring, and production feedback loops.
- *Spring AI in Action* (2026): evaluation APIs, `RelevancyEvaluator`, `FactCheckingEvaluator`, observations, and test configuration.
- *Designing Machine Learning Systems*: experiment tracking, offline/online evaluation, drift, and production monitoring.
- *Observability Engineering*: high-cardinality events, traces/metrics/logs, SLOs, and cost control.

## Lab evidence (`code/java-spring-ai/`, 2026-12-26)

- `AiObservabilityAndEvaluationTest` (9 tests): `RelevancyEvaluator` pass/fail, `FactCheckingEvaluator` verdict parsing, eval dataset loading and deterministic pass, regression gate blocking pass-rate and recall drops, prompt redaction, token/cost ledger with tenant budget, observations for chat client/advisor/vector store, and privacy defaults in `application.yml`.
- `ai/eval-dataset.json` contains 8 cases with required facts, forbidden phrases, refusal expectations, and expected source ids; `EvaluationHarness` computes pass rate and retrieval recall and compares baseline/candidate gates.
- `PromptRedactor` redacts emails, API keys, bearer tokens, and password-like assignments; `AiUsageLedger` records tokens/cost per tenant/feature/model and enforces a budget (HTTP 429 Problem Detail).
- `ai/evaluation-policy.md` and `ai/observability-policy.md` document the offline gate and telemetry defaults.
