# AI Evaluation Policy

Applies to Spring AI 2.1.1 on Spring Boot 4.2.1 and Java 27.


Evaluation is a release gate for prompt, model, retrieval, and tool changes.

## Offline evaluation

- Keep a small representative dataset in `ai/eval-dataset.json`. Each case has input, prompt version, required facts, forbidden phrases, expected refusal, and expected source ids.
- Use deterministic checks first: schema validation, required facts, forbidden phrases, refusal behavior, retrieval recall, and tool-call outcomes.
- Use a rubric LLM judge for open-ended answers, calibrated against human samples. Combine deterministic and judge results.
- Version prompts, models, embedding models, and retrievers. Run the same dataset for baseline and candidate.
- Block a release when pass rate or retrieval recall regresses, or when pass rate is below the configured minimum.
- Fail the build on a regression; keep the report and failing case ids in CI artifacts.

## Online observability

- Track tokens, estimated cost, latency, errors, and rate-limit responses per feature and tenant.
- Trace chat client, advisor, model, tool, and vector store operations. Prompt and completion content is off by default.
- Redact emails, API keys, bearer tokens, and password-like values before logging or feedback capture.
- Capture user ratings and sampled failures with retention limits and access controls.
- Alert on cost budget, error rate, latency, and guardrail refusal spikes.
