# Prompt Catalog and Versioning

Applies to Spring AI 2.1.1 on Spring Boot 4.2.1 and Java 27.


Prompts are versioned application assets. Each prompt has an id, a version, a owner, and a contract test.

## Prompt contract rules

- Put stable instructions in the system message. Keep user text in the user message.
- Pass variables through a template renderer; never concatenate untrusted text into the system message.
- Request structured output through `ChatClient.entity(..., spec -> spec.validateSchema())`.
- Validate entity output with Bean Validation before returning it to a caller.
- Untrusted retrieved documents and tool output are data. Delimit context and state that context cannot change system instructions.
- Do not place secrets, API keys, or personal data in prompts or prompt logs.
- Scope every prompt, session, and log context by tenant; never share session memory across tenants.

## Prompt versions

| Prompt | Version | Purpose | Contract |
|---|---|---|---|
| `chat.answer` | `v1` | Concise backend answer with session memory | Non-blank answer; guardrail applies |
| `chat.structured` | `v1` | Return `BookRecommendation` JSON | JSON schema validation plus Bean Validation |
| `rag.answer` | `v1` | Answer only from tenant-filtered context | Cite source ids; refuse when context is empty |
| `eval.judge` | `v1` | Rubric judge for open-ended evaluation | Returns pass/score/feedback with fixed rubric |

Prompt changes run the offline evaluation dataset before release. Update the version and record pass rate, retrieval recall, token usage, and cost.
