---
id: packet.06.openapi-contract-first
chapter: 06.openapi-contract-first
created: 2026-12-23
updated: 2026-12-23
versions: { java: "27", spring_boot: "4.2.1", openapi: "3.2.1", springdoc_openapi: "3.3.1", json_schema_validator: "3.0.9" }
status: complete
---

# Research Packet: OpenAPI and Contract-First Design

## Official excerpts (accessed 2026-12-23)

- OpenAPI Specification v3.2.1 — https://spec.openapis.org/oas/v3.2.1.html
  - Version 3.2.1 published 10 September 2026; latest published version is at https://spec.openapis.org/oas/latest.html. OAS is versioned by major.minor.patch; major.minor designates the feature set and tooling supporting 3.1 should be compatible with 3.1.* patches. The specification defines OpenAPI Object, Info Object, Paths/operations, parameters, request bodies, responses, components, security schemes, and Schema Objects based on JSON Schema.
- springdoc-openapi 3.3.1 — https://springdoc.org/
  - Compatibility matrix: springdoc-openapi 3.x is compatible with Spring Boot 4; Boot 4.2.x maps to springdoc 3.2.1-3.3.x; latest stable 3.3.1.
  - `springdoc-openapi-starter-webmvc-ui` exposes the OpenAPI endpoint (`/v3/api-docs`) and Swagger UI. `springdoc.api-docs.version=OPENAPI_3_1` chooses the OpenAPI 3.1 document version.
  - Since 3.2.1 springdoc runs on Jackson 3.
- NetworkNT JSON Schema Validator 3.0.9 — https://github.com/networknt/json-schema-validator
  - Validates JSON instances against JSON Schema drafts including 2020-12; version 3.0.9 uses Jackson 3 (`tools.jackson` packages) and exposes `SchemaRegistry.withDefaultDialect(SpecificationVersion.DRAFT_2020_12)`, `Schema.validate(JsonNode)` returning `List<Error>`.
- Spring Boot 4.2 Testing Reference — https://docs.spring.io/spring-boot/4.2/reference/testing/spring-boot-applications.html
  - `@WebMvcTest` auto-configures MockMvc; `spring-boot-starter-webmvc-test` provides the test infrastructure.
- Spring Boot 4.2 Build Systems — https://docs.spring.io/spring-boot/4.2/reference/using/build-systems.html
  - `spring-boot-starter-webmvc` and `spring-boot-starter-webmvc-test` are current starter coordinates.
- Jackson 3 YAML — `tools.jackson.dataformat:jackson-dataformat-yaml` is managed through the Jackson 3 BOM imported by Boot 4.2.1; lab uses `YAMLMapper.builder().build()` to parse the contract.

## Lab evidence (`code/java-api-design/`, 2026-12-23)

- Checked-in contract `src/main/resources/openapi/book-api.yaml`: `openapi: 3.2.1`, paths `/api/books` and `/api/books/{id}`, components schemas `Book`, `BookPage`, `CreateBook`, `UpdateBook`, `Problem`, `ValidationProblem`, and `bearerAuth` security scheme; `ProblemDetail` 400/404/409/412 responses use `application/problem+json`.
- `OpenApiContractGuard` loads YAML and detects removed operations, removed response codes, removed Book properties, changed Book property types, and removed required Book fields.
- `OpenApiContractTest` (5 tests):
  - contract declares OpenAPI 3.2.1, core paths, and bearer security scheme;
  - live `GET /api/books/book-1` (v1.1) JSON validates against the contract `Book` schema with no NetworkNT validation errors;
  - live validation 400 response validates against the contract `Problem` schema;
  - `GET /v3/api-docs` returns generated OpenAPI JSON with `/api/books` GET;
  - baseline vs current contract has no breaking changes; a fixture with `Book.title` removed produces `Removed property Book.title` and `Removed required field Book.title`.

## Open questions

- None blocking. Code generation from OpenAPI (client/server generators) is documented as workflow guidance; the lab focuses on contract validation and breaking-change detection with pinned current libraries.
