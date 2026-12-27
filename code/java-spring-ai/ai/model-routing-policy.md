# Model Routing and Fallback Policy

Applies to Spring AI 2.1.1 on Spring Boot 4.2.1 and Java 27.


Model choice is configuration, not scattered constants.

## Routing

| Task kind | Model tier | Reason |
|---|---|---|
| `CLASSIFY` | cheap | Short labels, bounded output, high volume |
| `SYNTHESIZE` | strong | Long answer quality matters |
| fallback | secondary provider/model | Primary outage, timeout, or rate limit |

## Rules

- Keep a primary and fallback model behind the same `ChatModel` contract. Use `ResilientChatModel` for availability fallback.
- Set explicit timeouts, max output tokens, and bounded retry counts. Do not retry authentication or validation errors forever.
- Send retryable provider failures (HTTP 429, 503, timeout) to fallback. Send authorization failures and invalid requests to the caller.
- Preserve the prompt contract across models. Test structured output and tool support on every fallback candidate.
- Record token usage and cost per tenant, feature, and model in `AiUsageLedger`.
- Enforce a per-tenant budget; return HTTP 429 with a Problem Detail when the budget is exhausted.
- Keep model names and pricing in external configuration. Review price changes and context limits before routing traffic.
