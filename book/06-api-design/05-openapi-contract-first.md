---
id: 06.openapi-contract-first
title: OpenAPI and Contract-First Design
part: 06-api-design
chapter: 5
level: middle
status: verified
verified_at: "2026-12-23"
versions:
  java: "27"
  spring-boot: "4.2.1"
  openapi: "3.2.1"
  springdoc-openapi: "3.3.1"
  json-schema-validator: "3.0.9"
sources:
  - id: openapi-321
    type: official
    locator: "OpenAPI Specification v3.2.1"
    url: "https://spec.openapis.org/oas/v3.2.1.html"
  - id: springdoc
    type: official
    locator: "springdoc-openapi 3.3.1 Documentation"
    url: "https://springdoc.org/"
  - id: networknt-json-schema-validator
    type: official
    locator: "NetworkNT JSON Schema Validator 3.0.9"
    url: "https://github.com/networknt/json-schema-validator"
  - id: boot-42-testing
    type: official
    locator: "Spring Boot 4.2 Reference: Testing Spring Boot Applications"
    url: "https://docs.spring.io/spring-boot/4.2/reference/testing/spring-boot-applications.html"
  - id: boot-42-build-systems
    type: official
    locator: "Spring Boot 4.2 Reference: Build Systems"
    url: "https://docs.spring.io/spring-boot/4.2/reference/using/build-systems.html"
  - id: boot-421-bom
    type: official
    locator: "Spring Boot 4.2.1 BOM"
    url: "https://repo1.maven.org/maven2/org/springframework/boot/spring-boot-dependencies/4.2.1/spring-boot-dependencies-4.2.1.pom"
  - id: packet-06-openapi-contract-first
    type: internal
    locator: "sources/excerpts/06-openapi-contract-first.md"
prerequisites:
  - 06.rest-api-design-principles
  - 06.problem-detail-rfc9457
related:
  - 06.versioning-pagination-filtering
tags:
  - api
  - openapi
---

# OpenAPI and Contract-First Design

> **TL;DR.** An OpenAPI 3.2.1 document is the shared contract for paths, schemas, errors, examples, and security. Treat it as the source of truth for shared/public APIs: review the spec, implement controllers, validate live responses against the contract schemas in tests, inspect generated docs with springdoc 3.3.1, and fail CI on breaking schema changes. Contract-first prevents the silent drift that code-first docs allow.

## 1. Why it matters / mental model

Backend, web, mobile, SDK, and QA teams all read the API. When the contract lives only in code or a wiki, generated clients and docs drift from real responses; error shapes and auth requirements are often undocumented. OpenAPI 3.2.1 gives one machine-readable document covering paths, parameters, request bodies, responses, schemas, components, and security schemes [OpenAPI 3.2.1](https://spec.openapis.org/oas/v3.2.1.html).

Mental model:

```text
OpenAPI spec (source of truth) -> review -> implementation -> contract tests
                                             |-> generated docs (springdoc)
                                             |-> breaking-change guard in CI
                                             |-> client/server generation
```

## 2. How it works (deep dive)

**Document structure.** OpenAPI 3.2.1 defines the OpenAPI Object with `openapi`, `info`, optional `jsonSchemaDialect`, `servers`, `paths`, `webhooks`, `components`, and `security`/tags/external docs; operations contain parameters, request body, responses, and metadata [OpenAPI 3.2.1](https://spec.openapis.org/oas/v3.2.1.html). `components` holds reusable `schemas`, `responses`, `parameters`, `requestBodies`, `headers`, `securitySchemes`, and more, referenced with `$ref` such as `#/components/schemas/Book`.

**Schemas.** OpenAPI 3.x Schema Objects use JSON Schema vocabulary. In 3.2.1, model objects with `type: object`, `required`, `properties`, `additionalProperties`, constraints (`minLength`, `maximum`, `pattern`), and combine models with `allOf`/`oneOf`/`anyOf`. Use explicit types and required lists instead of weak `object` schemas. `additionalProperties: false` makes response/request contracts strict; be deliberate about compatibility when adding fields.

**Design-first vs code-first.** Design-first writes and reviews the spec before implementation, enabling parallel client work and early feedback; code-first (or annotations) generates docs from controllers for speed but risks drift unless validation is enforced in CI. For shared or public APIs use design-first; for internal prototypes code-first can be acceptable if a contract check still runs. In either case, one artifact must be authoritative.

**Spring integration.** `spring-boot-starter-webmvc` exposes controllers; `springdoc-openapi-starter-webmvc-ui:3.3.1` generates live OpenAPI documentation at `/v3/api-docs` and Swagger UI [springdoc](https://springdoc.org/). springdoc 3.x targets Spring Boot 4; its compatibility matrix lists 3.2.1-3.3.x for Boot 4.2.x, and 3.3.1 is the latest stable. `springdoc.api-docs.version=OPENAPI_3_1` selects the OpenAPI 3.1 document version; the checked-in contract in the lab uses the latest OpenAPI 3.2.1 specification. Keep generated docs and the authoritative contract aligned, and test both.

**Contract validation.** Static validation parses the spec and catches malformed references/types; NetworkNT JSON Schema Validator 3.0.9 validates JSON instances against JSON Schema 2020-12 using Jackson 3 (`tools.jackson`) and exposes `SchemaRegistry.withDefaultDialect(SpecificationVersion.DRAFT_2020_12)` plus `Schema.validate(JsonNode)` returning `List<Error>` [NetworkNT](https://github.com/networknt/json-schema-validator). In the lab, MockMvc captures real responses, Jackson parses them, and the contract's `Book` and `Problem` schemas validate the bodies. This catches missing/renamed fields and wrong JSON types before clients do.

**Breaking-change checks.** Compare the candidate spec against the published baseline in CI. Typical breaking changes: removed/renamed path or method, removed response/status code, removed response/request field, changed field type, new required request field, changed enum semantics, or changed security requirements. Additive optional response fields are generally safe. The lab's `OpenApiContractGuard` detects removed operations, removed response codes, removed/changed `Book` properties, and removed required fields; a real pipeline can use a dedicated OpenAPI diff tool pinned in CI and review its report.

**Documentation quality.** Document every status code, including ProblemDetail responses, validation errors, auth (for example bearer JWT), pagination parameters, idempotency headers, preconditions, and examples. Keep examples free of secrets and internal hostnames; use server variables rather than hard-coded production URLs. Version specs alongside API versions and document retirement/sunset plans (chapter 04).

**Code generation.** Generated clients/servers keep types aligned with schemas, but generated code can be verbose or awkward; wrap generated clients behind a small adapter and pin generator versions. Generated artifacts should be reproducible and built from the reviewed spec, not hand-edited.

**Workflow.** Spec review -> implementation -> contract tests (status, headers, body schema, errors) -> generated docs/client build -> breaking-change check -> publish/version spec -> monitor and retire. Run the checks on every pull request.

## 3. Modern usage (Java 27 / Spring Boot 4.2.1)

Dependencies in the lab (Boot BOM + current springdoc/validator):

```kotlin
implementation(platform("org.springframework.boot:spring-boot-dependencies:4.2.1"))
implementation("org.springframework.boot:spring-boot-starter-webmvc")
implementation("org.springdoc:springdoc-openapi-starter-webmvc-ui:3.3.1")
implementation("com.networknt:json-schema-validator:3.0.9")
implementation("tools.jackson.dataformat:jackson-dataformat-yaml")
```

Contract excerpt (`src/main/resources/openapi/book-api.yaml`):

```yaml
openapi: 3.2.1
info:
  title: Book API
  version: 1.1.0
paths:
  /api/books/{id}:
    get:
      parameters:
        - name: X-API-Version
          in: header
          required: true
          schema:
            type: string
            enum: ["1.1"]
      responses:
        "200":
          content:
            application/json:
              schema:
                $ref: '#/components/schemas/Book'
        "404":
          content:
            application/problem+json:
              schema:
                $ref: '#/components/schemas/Problem'
components:
  securitySchemes:
    bearerAuth:
      type: http
      scheme: bearer
      bearerFormat: JWT
  schemas:
    Book:
      type: object
      additionalProperties: false
      required: [id, title, author, year, isbn, genre, publisher]
      properties:
        id: { type: string }
        title: { type: string }
        author: { type: string }
        year: { type: integer }
        isbn: { type: string }
        genre: { type: string }
        publisher: { type: string }
```

Test response against the contract schema:

```java
JsonNode contract = OpenApiContractGuard.load(contractStream);
JsonNode bookSchema = contract.at("/components/schemas/Book");
MvcResult result = mockMvc.perform(get("/api/books/book-1").header("X-API-Version", "1.1"))
        .andExpect(status().isOk())
        .andReturn();
JsonNode response = JSON.readTree(result.getResponse().getContentAsString());

SchemaRegistry registry = SchemaRegistry.withDefaultDialect(SpecificationVersion.DRAFT_2020_12);
Schema schema = registry.getSchema(OpenApiContractGuard.toJson(bookSchema));
assertThat(schema.validate(response)).isEmpty();
```

Detect a breaking change before merge:

```java
List<String> changes = OpenApiContractGuard.breakingChanges(baselineSpec, candidateSpec);
assertThat(changes).isEmpty();
```

## 4. Latest capabilities in the pinned version (current APIs only)

- OpenAPI Specification v3.2.1 (latest published, 10 September 2026) [OpenAPI 3.2.1](https://spec.openapis.org/oas/v3.2.1.html).
- springdoc-openapi 3.3.1 for Spring Boot 4.2.x, Jackson 3, `/v3/api-docs`, and Swagger UI [springdoc](https://springdoc.org/).
- NetworkNT JSON Schema Validator 3.0.9 with JSON Schema 2020-12 and Jackson 3 API [NetworkNT](https://github.com/networknt/json-schema-validator).
- Boot 4.2.1 BOM manages Jackson 3.1.9 and current web/test starters [Boot BOM](https://repo1.maven.org/maven2/org/springframework/boot/spring-boot-dependencies/4.2.1/spring-boot-dependencies-4.2.1.pom).
- `@WebMvcTest` / `@AutoConfigureMockMvc` contract tests on Boot 4.2 [Boot Testing](https://docs.spring.io/spring-boot/4.2/reference/testing/spring-boot-applications.html).

## 5. Alternatives and trade-offs

- **Design-first vs code-first:** design-first enables review/parallel clients and explicit contracts; code-first is faster for internal APIs but needs contract validation to prevent drift.
- **OpenAPI vs Spring REST Docs:** REST Docs derives snippets from tests and produces strong examples; OpenAPI is machine-readable and drives clients/docs/validation. Combine test-derived docs with an OpenAPI contract when both matter.
- **Checked-in spec vs generated-only docs:** a checked-in contract is reviewable and diffable; generated-only docs can drift silently. Generate docs for convenience, keep an authoritative spec for shared APIs.
- **Generated client vs handwritten client:** generated clients track schema changes but may be verbose; handwritten clients are lean but require contract tests/manual updates.
- **Schema validation vs behavior tests:** schema validation catches shape/type drift; behavior tests catch status codes, headers, idempotency, and error semantics. Use both.
- **When not to over-specify:** internal throwaway prototypes can stay lightweight; shared/public/production APIs benefit from full contracts.

## 6. Decision guide

| Situation | Prefer | Avoid / note |
|---|---|---|
| Multiple clients/teams | Design-first OpenAPI 3.2.1 + review | Undocumented controller drift |
| Public contract stability | CI schema diff/breaking guard | Silent field removal/rename |
| Spring controller tests | MockMvc + schema validation + behavior assertions | Docs with no executable checks |
| Generated client needed | Generator pinned in build + wrapper | Untracked generated code |
| Error/auth docs | Explicit ProblemDetail and security schemes | Only 200-response happy path |
| Additive change | Optional field/endpoint within current version | Treating all changes as new versions |

## 7. Production checklist

- [ ] Spec covers all paths, parameters, request/response schemas, status codes, errors, auth, pagination, idempotency, and preconditions.
- [ ] Examples are valid, current, and contain no secrets/internal hosts.
- [ ] CI validates live responses against schemas and fails on breaking diffs.
- [ ] Generated docs and checked-in contract are aligned with deployed API versions.
- [ ] Spec changes require review like code; generated artifacts are reproducible.
- [ ] Contract tests cover success and ProblemDetail error responses.

## 8. Pitfalls

1. **Spec drift:** code-first docs silently diverge; validate responses against the contract and diff against a baseline in CI.
2. **Documenting only 200 responses:** clients miss 400/404/409/412 and ProblemDetail schemas; document every status the endpoint can return.
3. **Weak schemas:** `type: object` without properties/required/constraints validates nothing; define exact fields and constraints.
4. **Hard-coded servers/secrets:** leaks internal hosts/credentials; use server variables and redacted examples.
5. **Ignoring breaking diffs:** removing a field or changing a type breaks generated clients; enforce a diff check.
6. **Mismatched error content type:** contract documents `application/problem+json`, but implementation returns `application/json`; test content type and schema together.

## 9. Verified example

`code/java-api-design/` uses OpenAPI 3.2.1, springdoc-openapi 3.3.1, NetworkNT JSON Schema Validator 3.0.9, and Spring Boot 4.2.1.

- `OpenApiContractTest` (5 tests):
  - `checkedInContractIsOpenApi321AndHasCorePaths`: contract declares `openapi: 3.2.1`, `/api/books`, `/api/books/{id}` GET, and bearer security scheme.
  - `liveBookResponseValidatesAgainstContractSchema`: live v1.1 GET `/api/books/book-1` JSON validates with zero errors against `components.schemas.Book`.
  - `liveValidationProblemValidatesAgainstProblemSchema`: live 400 validation response validates against `components.schemas.Problem` and has status 400.
  - `springdocExposesGeneratedApiDocs`: `GET /v3/api-docs` returns JSON with `/api/books` GET.
  - `contractGuardAcceptsAdditiveSpecAndRejectsRemovedField`: baseline vs current has no breaking changes; a fixture removing `Book.title` yields `Removed property Book.title` and `Removed required field Book.title`.
- `src/test/resources/openapi/book-api-baseline.yaml` and `book-api-breaking.yaml` provide baseline and breaking-change fixtures.

Run:

```bash
cd code/java-api-design
./gradlew --no-daemon test build
```

The module passes 28 tests.

## 10. Self-check

1. What are the main OpenAPI 3.2.1 sections and how do `components`/`$ref` reduce duplication?
2. When do you choose design-first versus code-first?
3. How do schema validation tests catch contract drift?
4. Which schema changes are breaking for clients?
5. How should ProblemDetail errors and auth schemes appear in the contract?

## 11. Sources

| # | Source | Type | Used for | Verified |
|---|---|---|---|---|
| 1 | [OpenAPI Specification v3.2.1](https://spec.openapis.org/oas/v3.2.1.html) | official | Document structure, paths, components, schemas, security | 2026-12-23 |
| 2 | [springdoc-openapi 3.3.1](https://springdoc.org/) | official | Boot 4 compatibility, `/v3/api-docs`, OpenAPI 3.1 config, Jackson 3 | 2026-12-23 |
| 3 | [NetworkNT JSON Schema Validator](https://github.com/networknt/json-schema-validator) | official | JSON Schema 2020-12 validation API with Jackson 3 | 2026-12-23 |
| 4 | [Boot 4.2 Testing](https://docs.spring.io/spring-boot/4.2/reference/testing/spring-boot-applications.html) and [Build Systems](https://docs.spring.io/spring-boot/4.2/reference/using/build-systems.html) | official | MockMvc slice and starter names | 2026-12-23 |
| 5 | [Boot 4.2.1 BOM](https://repo1.maven.org/maven2/org/springframework/boot/spring-boot-dependencies/4.2.1/spring-boot-dependencies-4.2.1.pom) | official | Pinned dependency versions | 2026-12-23 |
| 6 | `sources/excerpts/06-openapi-contract-first.md` | internal | Packet excerpts and lab evidence | 2026-12-23 |

## 12. Changelog

- 2026-12-17: created (outline).
- 2026-12-22: detailed outline added.
- 2026-12-23: migrated outline to Java 27 / Boot 4.2.1; authored and verified with packet, lab, and verification record.
