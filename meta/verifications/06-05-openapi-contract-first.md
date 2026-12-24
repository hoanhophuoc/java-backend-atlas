---
chapter: 06.05-openapi-contract-first
verifier: independent researcher-web source check (fresh context)
date: 2026-12-23
result: pass
---

# Verification: OpenAPI and Contract-First Design

## Claims checked

| # | Claim | Source | Match? |
|---|---|---|---|
| 1 | OpenAPI 3.2.1 is the latest published OpenAPI Specification (10 Sep 2026) with paths, webhooks, components, schemas, security schemes. | OpenAPI 3.2.1 specification | yes |
| 2 | springdoc-openapi 3.3.1 supports Boot 4.2.x (built on Boot 4.2.0), exposes /v3/api-docs and Swagger UI; springdoc.api-docs.version=OPENAPI_3_1 selects 3.1 output. | springdoc 3.3.1 release and documentation | yes |
| 3 | NetworkNT JSON Schema Validator 3.0.9 supports JSON Schema 2020-12 with Jackson 3, SchemaRegistry.withDefaultDialect, and Schema.validate(JsonNode) returning List<Error>. | NetworkNT json-schema-validator documentation/source | yes |
| 4 | Contract validation catches shape drift; additive optional fields are compatible while removing/changing fields or methods is breaking. | OpenAPI 3.2.1; lab contract guard | yes |
| 5 | Boot 4.2.1 BOM manages Jackson 3.1.9; contract tests use MockMvc and springdoc endpoint. | Boot 4.2.1 BOM; Lab OpenApiContractTest local run | yes |
| 6 | Lab verifies OpenAPI 3.2.1 declaration, live Book and Problem schema validation, springdoc /v3/api-docs, baseline accepted, removed Book.title rejected. | OpenApiContractTest local run | yes |

## Code and gates

- [x] Lab tests for this chapter pass on Java 27 / Spring Boot 4.2.1 (`code/java-api-design/`).
- [x] `./gradlew --no-daemon test build` in `code/java-api-design` — 28 tests, 0 failures.
- [x] Repository gates run after bookkeeping update.

## Findings

No blocking findings. Clarified springdoc 3.3.1 is built on Boot 4.2.0 and supports the 4.2.x line; contract guard described as lab detection not a full OpenAPI diff standard. The independent verifier could not read local workspace files; claim lists and official URLs were supplied and checked against public official sources, and lab behavior was checked by the local test run.

## Verdict

pass — chapter is authored from current-only evidence and marked `verified` with `verified_at: 2026-12-23`.
