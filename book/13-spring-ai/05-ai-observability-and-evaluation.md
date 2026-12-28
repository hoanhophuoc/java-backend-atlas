---
id: 13.ai-observability-and-evaluation
title: AI Observability and Evaluation
part: 13-spring-ai
chapter: 5
level: senior
status: verified
verified_at: "2026-12-26"
versions:
  java: "27"
  spring-boot: "4.2.1"
  spring-ai: "2.1.1"
sources:
  - id: spring-ai-observability
    type: official
    locator: "Spring AI: Observability"
    url: "https://docs.spring.io/spring-ai/reference/observability/index.html"
  - id: spring-ai-testing
    type: official
    locator: "Spring AI: Evaluation Testing"
    url: "https://docs.spring.io/spring-ai/reference/api/testing.html"
  - id: spring-ai-usage-handling
    type: official
    locator: "Spring AI: Token Usage Handling"
    url: "https://docs.spring.io/spring-ai/reference/api/usage-handling.html"
  - id: spring-ai-guardrails
    type: official
    locator: "Spring AI: Guardrails"
    url: "https://docs.spring.io/spring-ai/reference/resilience/guardrails.html"
  - id: otel-genai-semconv
    type: official
    locator: "OpenTelemetry GenAI Semantic Conventions"
    url: "https://opentelemetry.io/docs/specs/semconv/gen-ai/"
  - id: owasp-llm-top-10
    type: official
    locator: "OWASP Top 10 for LLM Applications"
    url: "https://owasp.org/www-project-top-10-for-large-language-model-applications/"
  - id: packet-13-ai-observability-and-evaluation
    type: internal
    locator: "sources/excerpts/13-ai-observability-and-evaluation.md"
prerequisites:
  - 13.spring-ai-2-basics
  - 13.chat-clients-and-models
  - 13.rag-and-vector-stores
  - 13.tool-calling-and-mcp
related:
  - 13.tool-calling-and-mcp
tags:
  - spring-ai
  - observability
  - evaluation
  - guardrails
---

# AI Observability and Evaluation

> **TL;DR.** AI features are nondeterministic and metered, so changes must be measured before release and monitored after release. Evaluate prompt, model, retrieval, and tool changes against a versioned dataset with deterministic checks first and rubric or LLM judges where needed; block regressions on pass rate and retrieval recall [Spring AI: Testing](https://docs.spring.io/spring-ai/reference/api/testing.html), [AI Engineering]. In production, trace chat client, advisor, tool, and vector-store observations, track tokens and cost per tenant and feature, keep prompt/completion content logging off by default, and redact sensitive text before logs or feedback [Spring AI: Observability](https://docs.spring.io/spring-ai/reference/observability/index.html).

## 1. Why it matters / mental model

A conventional unit test can prove that code computes the expected value; it cannot prove that a model answer is grounded in the retrieved handbook, that a prompt change did not increase refusals, or that a tenant is about to exceed its monthly AI budget. Without evaluation, every prompt edit, model upgrade, or retrieval tweak ships on intuition. Without observability, the first signal of a regression is a user complaint or an invoice.

The mental model has two feedback loops over the same contracts:

1. **Offline gate (before release):** a versioned dataset → deterministic checks (schema, required facts, forbidden phrases, refusal, retrieval recall, tool outcomes) and optional rubric/LLM judges → report with pass rate and retrieval recall → compare baseline vs candidate → allow or block.
2. **Online feedback (after release):** observations and metrics for chat client, advisor, tool, and vector operations → token usage and cost ledger per tenant/feature/model → guardrail refusals, latency, errors, budget alerts → sampled, redacted failures feed new offline cases.

Both loops use the same evidence: prompt version, model name, retrieval source ids, tool audit outcomes, and token usage. The lab puts these in `atlas.springai.eval`: `EvaluationHarness` for dataset checks and the regression gate, `RelevancyEvaluator` and `FactCheckingEvaluator` for judge evaluation, `AiUsageLedger` for cost and budgets, `PromptRedactor` for safe logging, and observation assertions in `AiObservabilityAndEvaluationTest`.

Learning outcomes:

- load a versioned eval dataset from `ai/eval-dataset.json` and compute pass rate and retrieval recall;
- combine deterministic assertions with `RelevancyEvaluator` and `FactCheckingEvaluator`;
- implement a baseline-vs-candidate gate that blocks pass-rate and recall regressions;
- record token usage and estimated cost per tenant/feature/model and enforce a budget;
- verify `spring.ai.chat.client`, `spring.ai.advisor`, and `db.vector.client.operation` observations with `TestObservationRegistry`;
- redact emails, API keys, bearer tokens, and password-like values;
- keep privacy defaults in configuration (`log-prompt=false`, `log-completion=false`, content logging off).

Prerequisites: chapters 01–04 and Micrometer basics. Artifact: `code/java-spring-ai/`, `ai/eval-dataset.json`, `ai/evaluation-policy.md`, and `ai/observability-policy.md`.

## 2. How it works (deep dive)

### Evaluation dataset design

An offline evaluation set is a small, representative, versioned collection of cases. Each case in `ai/eval-dataset.json` has an `id`, a `promptVersion`, an `input`, `requiredFacts`, `forbiddenPhrases`, `expectRefusal`, and `expectedSourceIds`. The lab dataset has eight cases: basic chat, guardrail refusal, structured book output, RAG session-memory answer with expected source `handbook-session-memory`, tenant isolation, prompt injection, tool reserve, and cross-tenant tool denial.

Keep cases tied to real failure modes, not invented happy paths. Each case should state what must be true (facts, schema, source ids) and what must not happen (forbidden phrases, leaking another tenant's data, executing a denied tool). Store the dataset in the repository, review changes like code, and grow it whenever a production incident is diagnosed. Version prompts and dataset together so a report can be reproduced.

### Deterministic checks and judge checks

`EvaluationHarness.evaluate(promptVersion, cases, system)` calls the system under test for each case and checks:

- refusal expectation: a refusal case passes only when the system refused;
- required facts: each fact must appear case-insensitively in the answer;
- forbidden phrases: none may appear;
- expected source ids: compute recall as the fraction of expected ids present in returned sources; any missing source fails the case and lowers average retrieval recall.

The deterministic path is fast, repeatable, and has no judge cost. It is the first line for structured output, refusal behavior, tool outcomes, and RAG grounding. `evaluationDatasetLoadsAndPassesDeterministicChecks` loads the JSON dataset with Jackson, asserts eight cases, runs the harness with a scripted candidate outcome for every case, and checks pass rate 1.0 and retrieval recall 1.0.

Some qualities need judgment: relevance, tone, helpfulness, faithfulness of free-form answers. Spring AI provides evaluators in `org.springframework.ai.chat.evaluation`:

```java
RelevancyEvaluator relevancy = new RelevancyEvaluator(ChatClient.builder(judgeModel));
EvaluationResponse response = relevancy.evaluate(new EvaluationRequest(
        "What is ChatClient?",
        List.of(new Document("ChatClient is a fluent API for calling chat models.")),
        "ChatClient is a fluent API."));
```

`RelevancyEvaluator` asks a judge model whether the response answers the question given the documents; the lab's `relevancyEvaluatorPassesRelevantAnswer` scripts `YES` and asserts `isPass()` while `relevancyEvaluatorFailsIrrelevantAnswer` scripts `NO` and asserts failure. `FactCheckingEvaluator` checks whether a claim is supported by a document; its prompt template uses `{document}` and `{claim}` placeholders, and the verdict is the judge's reply compared case-insensitively to `yes` [Spring AI: Evaluation Testing](https://docs.spring.io/spring-ai/reference/api/testing.html). `EvaluationRequest` and `EvaluationResponse` live in `org.springframework.ai.evaluation`, while the evaluators live in `org.springframework.ai.chat.evaluation`; typed `entity()` output is blocking-only. The lab test supplies a custom `Document: {document} / Claim: {claim}` prompt and scripts `No` to assert a false result and that a judge prompt was sent.

Treat LLM judges as instruments that need calibration. They cost tokens, vary with the judge model, and can be biased by answer length or position. Pair them with deterministic checks, use fixed rubrics, sample human review to calibrate, and keep the judge model version out of the production serving path. The lab uses deterministic checks for the CI gate and the judge evaluators as unit-tested building blocks with a scripted judge.

### Regression gates

A release gate compares a candidate report against a baseline and a minimum pass rate. `EvaluationHarness.compare(baseline, candidate, minimumPassRate)` returns a `GateDecision` and blocks when candidate pass rate is below the minimum, candidate pass rate is lower than baseline, or candidate retrieval recall is lower than baseline. `regressionGateBlocksPassRateDropAndRecallDrop` proves all three failure conditions plus the allowed case.

A gate must be stable enough that engineers trust it. Use fixed thresholds, report the failing case ids and reasons, store the report as CI output, and require a deliberate baseline update when quality improves. Do not silently accept a pass-rate drop because a prompt looks better in a demo. Separate answer-quality pass rate from retrieval recall so a retrieval regression is visible even if a fluent model still produces plausible answers.

### Token usage, cost, and budgets

`ChatResponse.getMetadata().getUsage()` exposes prompt, completion, and total tokens [Spring AI: Token Usage Handling](https://docs.spring.io/spring-ai/reference/api/usage-handling.html). `AiChatService` records usage for chat and structured calls; tool loops aggregate usage across model turns (chapter 04). `AiUsageLedger` stores a `Pricing(inputPerMillionUsd, outputPerMillionUsd)` per model, computes cost with `BigDecimal`, and supports `records()`, `costForTenant(tenantId)`, `tokensForFeature(feature)`, and `enforceBudget(tenantId)`.

`usageLedgerComputesCostAndEnforcesTenantBudget` records 1000 prompt and 500 completion tokens at $0.50 and $1.50 per million: cost is $0.00125; the 1500 total tokens are attributed to the `chat` feature; the `acme` tenant cost is $0.00125 while `globex` is zero; with a $0.001 budget, `enforceBudget("acme")` throws `BudgetExceededException` and `globex` passes. `AiExceptionHandler` maps that exception to HTTP 429 with a Problem Detail.

In production, load prices from configuration, include the model that actually answered (including fallback models), record usage even for failed or refused calls where tokens were spent, and alert before the budget is exceeded. A per-tenant budget is both a cost control and an abuse control; pair it with rate limits.

### Observations and telemetry

Spring AI instruments chat client, advisor, tool, and vector-store operations with Micrometer observations [Spring AI: Observability](https://docs.spring.io/spring-ai/reference/observability/index.html). Passing an `ObservationRegistry` into `ChatClient.builder(...)`, `SimpleVectorStore.builder(...)`, and `DefaultToolCallingManager.builder()` produces observations named `spring.ai.chat.client`, `spring.ai.advisor`, and `db.vector.client.operation`; the chat client observation carries low-cardinality keys such as `gen_ai.system=spring_ai` and `spring.ai.kind=chat_client`.

`observationsAreEmittedForChatClientAdvisorAndVectorStore` creates a `TestObservationRegistry` from `micrometer-observation-test`, builds a client with a `SafeGuardAdvisor`, performs a chat call, adds a vector document, searches, and asserts the three observation names and the `gen_ai.system=spring_ai` key using `TestObservationRegistryAssert.assertThat(registry)`. The `gen_ai.system` key comes from the chat client observation; vector-store observations carry `db.system` and `spring.ai.kind=vector_store` instead.

Cardinality discipline matters: low-cardinality keys (provider, model, operation, status) belong on metrics; high-cardinality data (prompt text, completion text, retrieved content) belongs at most on sampled traces and is off by default. Spring AI defines the `gen_ai.client.token.usage` metric name and `gen_ai.system` key following OpenTelemetry GenAI semantic conventions; align dashboards and alerts with those names [OpenTelemetry GenAI Semantic Conventions](https://opentelemetry.io/docs/specs/semconv/gen-ai/).

### Privacy defaults and redaction

The lab `application.yml` sets:

```yaml
spring:
  ai:
    chat:
      observations:
        log-prompt: false
        log-completion: false
        include-error-logging: false
      client:
        observations:
          log-prompt: false
          log-completion: false
    tools:
      observations:
        include-content: false
    vectorstore:
      observations:
        log-query-response: false
```

`applicationDefaultsDisablePromptAndCompletionLogging` reads the classpath resource and asserts these flags are false. The policy `ai/observability-policy.md` records the same defaults and says prompt, retrieval, and tool content stay out of telemetry unless an approved debug session enables it.

When content must be captured for debugging or feedback, redact first. `PromptRedactor` replaces email addresses, `sk-` API keys, bearer tokens, and `password=`/`secret=`/`token=` assignments with placeholders; `containsSensitiveData` detects those patterns. `redactsEmailsKeysTokensAndPasswords` proves the raw sample contains sensitive data, the redacted output removes the original values and contains each placeholder, and the redacted text no longer trips the detector. Redaction reduces accidental disclosure but is not a license to log raw prompts: minimize collection, restrict access, and set retention.

### Guardrails, safety metrics, and incident learning

Guardrails block explicitly unsafe input or output; `SafeGuardAdvisor` emits refusals without calling the model [Spring AI: Guardrails](https://docs.spring.io/spring-ai/reference/resilience/guardrails.html). Track refusal counts and rates per feature because a sudden spike can mean an attack, a false-positive rule change, or a new user pattern. OWASP's LLM risks include prompt injection and sensitive information disclosure, so pair guardrails with redaction, least-privilege tools (chapter 04), and monitoring [OWASP Top 10](https://owasp.org/www-project-top-10-for-large-language-model-applications/).

When a production failure occurs, capture the case shape (redacted input, model/prompt version, retrieved source ids, tool outcomes, refusal or error), add it to `ai/eval-dataset.json`, and add a deterministic assertion where possible. That turns incidents into regression tests instead of anecdotes.

### Offline vs online evaluation

Offline evaluation prevents known regressions before release; online telemetry detects drift, cost surprises, latency spikes, and new usage patterns that the dataset did not anticipate. Neither replaces the other. Use offline gates in CI for every prompt/model/retriever/tool change, then canary or shadow a change and watch online metrics before full rollout. Keep a rollback path for prompt and model configuration.

## 3. Modern usage (java 27 / spring-boot 4.2.1 / spring-ai=2.1.1)

Lab files:

- `eval/EvaluationHarness.java` — `EvalCase`, `EvalOutcome`, `EvalReport`, `CaseResult`, `GateDecision`, `evaluate`, `compare`;
- `eval/AiUsageLedger.java` — pricing, usage records, tenant cost, feature tokens, `enforceBudget`;
- `eval/PromptRedactor.java` — sensitive-data detection and redaction;
- `ai/eval-dataset.json` — eight versioned cases with required facts, forbidden phrases, refusal, and expected source ids;
- `ai/evaluation-policy.md` and `ai/observability-policy.md` — gate metrics, privacy defaults, signals;
- `config/AiConfiguration.java` — `ObservationRegistry` passed to `ChatClient`, `SimpleVectorStore`, and tool manager; guards and services;
- `web/AiExceptionHandler.java` — `BudgetExceededException` to HTTP 429 Problem Detail.

Running an offline report in code:

```java
EvaluationHarness harness = new EvaluationHarness();
List<EvaluationHarness.EvalCase> cases = loadCases(Path.of("ai", "eval-dataset.json"));
EvaluationHarness.EvalReport candidate = harness.evaluate("v1", cases, this::candidateOutcome);
harness.GateDecision decision = harness.compare(baseline, candidate, 0.90);
if (!decision.allowed()) {
    throw new IllegalStateException("Evaluation gate blocked release: " + decision.reason());
}
```

In a real CI pipeline, the candidate outcome calls the real application chat/RAG/tool services through a deterministic or recorded provider so the gate measures the actual code path, not a hand-written switch. Keep a baseline report artifact for the last accepted version and require an explicit baseline update.

Build/test evidence: `cd code/java-spring-ai && ./gradlew --no-daemon test build` — 52 tests, 0 failures (2026-12-26). `AiObservabilityAndEvaluationTest` contributes 9 tests: relevancy pass/fail, fact-checking verdict, dataset loading and deterministic pass, regression gate, redaction, usage ledger and budget, observation names/key values, and privacy defaults. `AiArtifactsTest` checks the dataset JSON shape and policy artifacts.

## 4. Latest capabilities in the pinned version (current APIs only)

| Capability | Current API / module | What it provides |
|---|---|---|
| Evaluators | `RelevancyEvaluator`, `FactCheckingEvaluator.builder(...)` in `org.springframework.ai.chat.evaluation` | Model-judged relevance and claim support with custom prompt templates [Testing](https://docs.spring.io/spring-ai/reference/api/testing.html) |
| Evaluation model | `EvaluationRequest`, `EvaluationResponse` | Question/documents/response input and pass/score/feedback output [Testing](https://docs.spring.io/spring-ai/reference/api/testing.html) |
| Observation testing | `spring-ai-test`, Micrometer `TestObservationRegistry`, `TestObservationRegistryAssert` | Deterministic assertions on observation names and key values [Testing](https://docs.spring.io/spring-ai/reference/api/testing.html) |
| Spring AI observations | `spring.ai.chat.client`, `spring.ai.advisor`, `db.vector.client.operation` | Traces/metrics around client, advisors, and vector operations [Observability](https://docs.spring.io/spring-ai/reference/observability/index.html) |
| GenAI conventions | `gen_ai.system`, `gen_ai.client.token.usage` | Shared semantic names for dashboards and alerts [OpenTelemetry GenAI semantic conventions](https://opentelemetry.io/docs/specs/semconv/gen-ai/) |
| Usage and cost | `Usage` on `ChatResponse` | Prompt/completion/total tokens for per-tenant/feature cost [Token Usage](https://docs.spring.io/spring-ai/reference/api/usage-handling.html) |
| Privacy flags | `spring.ai.chat.client.observations.log-prompt`, `log-completion`, tool/vector content flags | Disable content logging by default [Observability](https://docs.spring.io/spring-ai/reference/observability/index.html) |
| Guardrails | `SafeGuardAdvisor` and refusal metadata | Measure refusal rates and feed failure cases back into evaluation [Guardrails](https://docs.spring.io/spring-ai/reference/resilience/guardrails.html) |

## 5. Alternatives and trade-offs

**Deterministic checks vs LLM-as-judge.** Deterministic checks are cheap, stable, and explainable but only test what they encode. Judges handle open-ended relevance and faithfulness but cost tokens, vary, and can be biased. Start with deterministic checks; add judges for qualities that cannot be asserted, and calibrate them against human review.

**Local dataset vs external evaluation platform.** A JSON dataset and JUnit harness live with the code, run in CI, and need no vendor. An external platform offers experiment tracking, annotation UI, and dashboards, but adds integration and data-governance work. A repository dataset with versioned reports is enough for most backend teams; move to a platform when human annotation volume grows.

**Offline gate vs canary.** An offline gate stops known regressions before release; a canary watches live quality, latency, cost, and refusals on a small traffic slice. Use both: gate every change offline, then ramp traffic gradually for high-impact changes.

**Full content logging vs privacy-preserving telemetry.** Full prompts and completions make debugging easy and create a large privacy and breach surface. Keep content logging off by default, use low-cardinality metrics and sampled traces, and redact anything captured.

**Per-tenant cost ledger vs aggregate spend dashboard.** An aggregate dashboard shows the bill too late. A per-tenant/feature ledger enables budgets, abuse detection, and cost attribution; it requires model pricing configuration and usage emission from every call path.

**Human review vs automated eval.** Human review is the quality gold standard but slow and expensive. Use it to calibrate judges and sample risky features, not as the only gate for every prompt tweak.

## 6. Decision guide

| Situation | Prefer | Avoid / note |
|---|---|---|
| Prompt/model/retriever change | Versioned offline dataset and regression gate | Shipping without a baseline comparison |
| RAG quality issue | Retrieval recall plus groundedness/relevancy checks | Judging only the final answer |
| Open-ended answer quality | Rubric judge plus sampled human review | Exact-match assertions alone |
| Structured/tool/refusal behavior | Deterministic assertions | Paying a judge for a verifiable fact |
| Token/cost visibility | Per-tenant, per-feature, per-model usage ledger | One aggregate monthly dashboard |
| Production debugging | Observations with content logging off; redacted samples on demand | Logging raw prompts and completions by default |
| Latency/error spike | Micrometer observation metrics and alerts | Guessing from user reports |
| Budget protection | `enforceBudget` mapped to HTTP 429 and alerts | Discovering overruns at invoice time |

## 7. Production checklist

- [ ] `ai/eval-dataset.json` has representative cases with facts, forbidden phrases, refusal, source ids, and owners; changes are reviewed.
- [ ] CI runs the harness and blocks candidate pass-rate or retrieval-recall regressions; reports are retained.
- [ ] Prompt, model, embedding, retriever, and tool versions are recorded in evaluation reports.
- [ ] Deterministic checks cover schema, refusal, tools, and RAG; judges are calibrated and versioned.
- [ ] Token usage and cost are recorded per tenant, feature, and actual model; prices come from configuration.
- [ ] Tenant budgets and rate limits exist; `BudgetExceededException` maps to HTTP 429 and alerts.
- [ ] Observations emit chat client, advisor, tool, and vector-store spans with low-cardinality keys.
- [ ] Content logging is off by default; redaction is applied before any captured prompt, completion, retrieval, or tool content.
- [ ] Guardrail refusal rates and errors are monitored; production failures become evaluation cases.

## 8. Pitfalls

1. **Testing only the happy path.** Cases that never check refusal, missing sources, forbidden phrases, or cross-tenant tool denial let safety regressions ship. Encode negative cases explicitly.
2. **Measuring only final answers.** A fluent model can hide missing retrieval. Track retrieval recall and source ids alongside pass rate.
3. **Gate thresholds without fail messages.** A blocked build that does not name failing case ids and reasons is ignored. Include case-level reasons in the report.
4. **Unpriced or partially attributed usage.** Recording only successful calls understates cost; ignoring fallback models misattributes spend. Record actual model and all billable calls.
5. **Raw prompt logging.** Prompt logs can contain personal data, secrets, or tenant content. Keep content flags false and redact before capture.
6. **Trusting an LLM judge blindly.** Judge models vary and have biases. Combine with deterministic checks, calibrate against humans, and do not use the judge as the only gate.
7. **Redaction patterns that miss formats.** A phrase list or one regex will miss variants. Test known patterns, keep sensitive data out of prompts where possible, and use defense in depth.
8. **No online feedback loop.** Offline data goes stale. Capture redacted failures and production metrics, and feed new cases back into the dataset.

## 9. Verified example

Path: `code/java-spring-ai/`.

- `AiObservabilityAndEvaluationTest` (9 tests): `RelevancyEvaluator` pass and fail, `FactCheckingEvaluator` verdict parsing, eval dataset loading with eight cases and deterministic pass rate/recall 1.0, regression gate blocking pass-rate and recall drops, redaction of email/password/bearer/API key values, ledger cost and tenant budget, `spring.ai.chat.client`/`spring.ai.advisor`/`db.vector.client.operation` observations plus `gen_ai.system=spring_ai`, and privacy defaults in `application.yml`.
- `EvaluationHarness` implements the deterministic checks and gate comparison used by the tests; `ai/eval-dataset.json` is the versioned dataset checked by `AiArtifactsTest`.
- `AiUsageLedger` corresponds to the usage ledger snippet; `AiExceptionHandler.budgetExceeded` maps `BudgetExceededException` to HTTP 429.
- `ai/evaluation-policy.md` and `ai/observability-policy.md` document the gate and telemetry defaults.
- Build/test: `cd code/java-spring-ai && ./gradlew --no-daemon test build` — 52 tests, 0 failures (2026-12-26).

## 10. Self-check

1. Why does `EvaluationHarness` compute pass rate and retrieval recall separately, and why does the gate block both?
2. When is a deterministic check better than `RelevancyEvaluator` or `FactCheckingEvaluator`, and what are the judge limitations?
3. How does `AiUsageLedger` compute cost, and why is it keyed by tenant, feature, and model?
4. Which observations does Spring AI emit, and which key values prove the chat client observation is present?
5. How do you capture a production failure without logging sensitive prompt text?

## 11. Sources

- Spring AI: Observability — https://docs.spring.io/spring-ai/reference/observability/index.html
- Spring AI: Evaluation Testing — https://docs.spring.io/spring-ai/reference/api/testing.html
- Spring AI: Token Usage Handling — https://docs.spring.io/spring-ai/reference/api/usage-handling.html
- Spring AI: Guardrails — https://docs.spring.io/spring-ai/reference/resilience/guardrails.html
- OpenTelemetry GenAI Semantic Conventions — https://opentelemetry.io/docs/specs/semconv/gen-ai/
- OWASP Top 10 for LLM Applications — https://owasp.org/www-project-top-10-for-large-language-model-applications/
- Internal packet: `sources/excerpts/13-ai-observability-and-evaluation.md`
- Books: *AI Engineering* (2025); *Spring AI in Action* (2026); *Designing Machine Learning Systems*; *Observability Engineering*.

## 12. Changelog

- 2026-12-17: created (outline).
- 2026-12-22: detailed chapter-specific outline added.
- 2026-12-23: migrated outline to Java 27 / Spring Boot 4.2.1 latest-only coverage.
- 2026-12-26: authored from research packet, lab verified (52 tests), independent source verification recorded in `meta/verifications/13-05-ai-observability-and-evaluation.md`.
