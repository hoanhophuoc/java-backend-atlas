# AI Observability Configuration

Applies to Spring AI 2.1.1 on Spring Boot 4.2.1 and Java 27.


## Defaults

- `spring.ai.chat.client.observations.log-prompt=false`
- `spring.ai.chat.client.observations.log-completion=false`
- `spring.ai.chat.observations.log-prompt=false`
- `spring.ai.chat.observations.log-completion=false`
- `spring.ai.chat.observations.include-error-logging=false`
- `spring.ai.tools.observations.include-content=false`
- `spring.ai.vectorstore.observations.log-query-response=false`

## Signals

Spring AI emits `spring.ai.chat.client`, `spring.ai.advisor`, `gen_ai.client.operation`, `spring.ai.tool`, and `db.vector.client.operation` observations. Low-cardinality keys belong on metrics; high-cardinality keys stay on traces.

Track `gen_ai.client.token.usage` and estimated cost from `Usage` per tenant and feature. Keep prompt, retrieval, and tool content out of telemetry unless an approved debug session explicitly enables it. Redact sensitive data before logs or feedback storage.
