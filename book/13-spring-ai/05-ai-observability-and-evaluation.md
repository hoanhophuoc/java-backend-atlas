---
id: 13.ai-observability-and-evaluation
title: AI Observability and Evaluation
part: 13-spring-ai
chapter: 5
level: senior
status: outline
verified_at: null
versions:
  java: '25'
  spring-boot: 4.2.1
  spring-ai: 2.1.1
sources: []
prerequisites: []
related: []
tags:
- spring-ai
- observability
---

# AI Observability and Evaluation

> **Status:** outline — structure only, no verified claims yet.
> Author this chapter via `meta/authoring-protocol.md` (research packet → draft → independent verification).

## 1. Why it matters / mental model

- **Why it matters:** LLM apps are nondeterministic and costly; without evaluation/observability, prompt/model changes silently degrade quality, safety, and cost.
- **Mental model:** eval dataset + metrics + graders → experiment/version → regression gate + online observability (latency/tokens/cost/quality/safety) → feedback loop.
- **Learning outcomes:** build eval sets and graders; measure retrieval/answer quality; track tokens/cost/latency; evaluate prompt/model changes; implement tracing/logging/guardrails.
- **Prerequisites / artifact:** Spring AI chapters 01–04, observability/Micrometer; lab with eval harness, regression comparison, and AI observability instrumentation.
- **Code module (planned):** `code/java-ai-evaluation/` — not written.

## 2. How it works (deep dive)

- Evaluation fundamentals: offline vs online, unit/component/end-to-end, deterministic vs LLM-as-judge, human review, test set design/representativeness/size, golden data, regression/versioning.
- Metrics: retrieval recall/precision/MRR, answer correctness/groundedness/faithfulness/relevance, format/schema validity, refusal/toxicity/bias, latency p50/p95, token/cost, tool-call success.
- Graders: exact/contains/JSON/schema assertions, embedding similarity, LLM-as-judge rubrics/bias/calibration/ensembles, pairwise comparison, human annotation; combining deterministic + judge.
- Experiment workflow: prompt/model/retriever versioning, A/B/shadow evaluation, statistical significance/cost budgets, CI eval gates, thresholds vs human review, rollback.
- Online observability: request/trace spans for LLM/tool/retrieval, token usage/cost per tenant/feature, latency/error/rate-limit metrics, prompt/response sampling and privacy/redaction, feedback capture (thumbs/rating).
- Safety/guardrails: input/output filters (PII/toxicity/prompt injection), tool authorization, content policy, auditability, incident response; avoid over-blocking/false positives.
- Tracing/logging: capture model, prompt version, token counts, tool calls, retrieval docs/scores, run IDs; privacy/consent/retention; avoid logging secrets.
- Tooling: Spring AI observability (Observation/tracing), Micrometer metrics, eval datasets stored in repo/DSL, harness/JUnit parameterized tests, external eval platforms optional.

## 3. Modern usage (java 25 / spring-boot 4.2.1 / spring-ai=2.0.x)

- **Version-pinned setup:** Boot 4.2.1, Spring AI 2.0.x observability/eval support, Micrometer/OTel, JUnit 6; Java 25; fake/mock models + optional judge model.
- **Guided labs:** eval dataset with deterministic schema/retrieval checks; LLM-as-judge rubric; regression run comparing prompt versions; token/latency metrics and trace of RAG/tool calls; redaction test.
- **Best practices:** start with small real eval set; use deterministic checks where possible; version prompts/models/retrievers; gate changes in CI; track cost/quality online; redact sensitive data.
- **Code module (planned):** `code/java-ai-evaluation/` — not written.

## 4. What changed, deprecated, or removed

- Spring AI 2.0 observation/evaluation APIs and test support, Micrometer/OTel versions, Boot 4.2 observability changes; verify docs.
- Deprecated model/judge interfaces or metric conventions; verify current references.
- Provider pricing/model parameters change often; verify at research time.

## 5. Alternatives and trade-offs

- **Deterministic assertions vs LLM-as-judge:** deterministic is cheap/stable but narrow; judge handles open-ended nuance but biased/costly/variable; combine.
- **Offline eval vs online feedback:** offline prevents regressions before release; online detects real-world drift/edge cases; use both.
- **Human review vs automated eval:** human is gold but slow/expensive; automate recurring checks and sample human review.
- **Full prompt logging vs privacy-preserving metrics:** full logs help debugging but risk PII/secrets; redact/sample/summarize.
- **CI eval gate vs canary:** CI stops regressions; canary monitors live quality/safety/cost; both fit different release stages.

## 6. Decision guide

| Situation | Prefer | Avoid / note |
|---|---|---|
| Prompt/model change | Versioned eval set + regression comparison | Shipping on vibes |
| RAG quality issue | Retrieval metrics + groundedness + citations | Judging only final text |
| Cost/latency spike | Token/latency/cost metrics per feature/tenant | One aggregate dashboard only |
| Open-ended answer quality | Rubric judge + human sampling | Exact match only |
| Production feedback | Ratings/sampling + redaction/retention | Logging raw prompts/secrets |

## 7. Production checklist

- [ ] Eval set/versioning/owners and metrics defined; CI regression gate exists.
- [ ] Prompt/model/retriever changes tracked; rollback path tested.
- [ ] Token/latency/error/cost observability per feature/tenant with alerts.
- [ ] Trace tool/retrieval/model spans with correlation and redaction.
- [ ] Safety filters/audit/feedback loop and human review cadence established.

## 8. Pitfalls

1. **No eval set** — cannot detect regressions; build representative golden set early.
2. **Judge bias/hallucinated scores** — over-reliance on LLM judge; calibrate with humans/rubrics/deterministic checks.
3. **Unbounded cost/token growth** — no per-feature/tenant metrics; alert/budget/truncate/cache.
4. **Logging raw prompts/PII** — privacy/compliance risk; redact/sample/retain minimally.
5. **Eval-only or online-only** — offline misses reality, online misses regressions; combine.

## 9. Verified example

Path: `code/` — not written yet.

- **Planned lab:** JUnit-based eval dataset with deterministic + mocked judge grader; prompt version comparison; traces/metrics for RAG/tool calls; redaction test; regression threshold artifact.
- **Evidence required at verification:** Gradle test output, eval report, trace/metric evidence, and Spring AI/observability citations.

## 10. Self-check

1. What makes a useful offline eval dataset?
2. When should you use deterministic checks versus LLM-as-judge?
3. Which online metrics matter for AI cost, quality, and latency?
4. How do you safely log/trace prompts, retrieval, and tool calls?

## 11. Sources

- **Target official sources:** Spring AI 2.0 observability/testing docs, Micrometer/OTel semantic conventions for GenAI, OWASP LLM Top 10, provider token/pricing docs.
- **Volume books:** AI Engineering; Building LLM Powered Applications; Designing Machine Learning Systems; Observability Engineering.
- **Packet plan:** create `sources/excerpts/13-ai-observability-and-evaluation.md` with official excerpts and book locators.

## 12. Changelog

- 2026-12-17: created (outline).
- 2026-12-22: detailed chapter-specific outline added (plan only, no verified claims).
