---
id: 06.openapi-contract-first
title: OpenAPI and Contract-First Design
part: 06-api-design
chapter: 5
level: middle
status: outline
verified_at: null
versions:
  java: '25'
  spring-boot: 4.2.1
sources: []
prerequisites: []
related: []
tags:
- api
- openapi
---

# OpenAPI and Contract-First Design

> **Status:** outline — structure only, no verified claims yet.
> Author this chapter via `meta/authoring-protocol.md` (research packet → draft → independent verification).

## 1. Why it matters / mental model

- **Why it matters:** an API contract shared by backend, clients, tests, and docs prevents mismatched assumptions; contract drift is a common integration failure.
- **Mental model:** OpenAPI 3.1 document as single source or generated artifact; contract → validation/tests → generated clients/docs → breaking-change checks in CI.
- **Learning outcomes:** read/write OpenAPI 3.1; choose design-first vs code-first; generate/validate server/client/docs; add schema/example/security details; run contract checks in CI.
- **Prerequisites / artifact:** REST/ProblemDetail/validation; lab with OpenAPI spec, controller conformity, generated docs/client, and contract tests.

## 2. How it works (deep dive)

- OpenAPI 3.1 structure: `openapi`, `info`, servers, paths/operations, parameters, requestBody, responses, headers, security schemes, components/`$ref`, tags.
- JSON Schema alignment in 3.1: nullable/type arrays, `oneOf`/`anyOf`/`allOf`, required fields, examples, formats, default values; reusable schemas.
- Design-first vs code-first (annotations/springdoc generation): trade-offs, source of truth, review workflow, generated code quality.
- Spring integration: annotation scanning vs explicit spec; `@Operation`/`@Schema` if used; Spring REST Docs/OpenAPI generation alternatives; verify current library versions when researching.
- Contract validation: request/response schema tests, MockMvc/RestAssured assertions, validators, example-based tests, compatibility/breaking-change diff tools in CI.
- Documentation quality: descriptions/examples/error models/ProblemDetail/auth flows/pagination/versioning; docs portal rendering and versioned specs.
- Security: auth scheme declarations, scopes, sensitive examples, avoiding leaking internals/servers.
- Workflow: spec review → implementation → contract tests → publish → deprecation/versioned specs.

## 3. Modern usage (java 25 / spring-boot 4.2.1)

- **Version-pinned setup:** Boot 4.2.1, Spring MVC, ProblemDetail, OpenAPI 3.1 spec + chosen generator/validator (versions verified in research); Java 25.
- **Guided labs:** author spec for book API with errors/validation/auth; assert controller responses match schema; generate docs/client; detect a breaking schema diff in CI.
- **Best practices:** one source of truth; include examples and ProblemDetail schema; validate in CI; version specs with API versions; keep docs close to code.
- **Code module (planned):** `code/java-openapi-contract/` — not written.

## 4. What changed, deprecated, or removed

- OpenAPI 3.1 / JSON Schema changes; 3.0 tooling differences and migration caveats.
- Springdoc/REST Docs/OpenAPI generator version compatibility with Spring Boot 4.2/Spring Framework 7.1 (verify at research time).
- Deprecated OpenAPI keywords/formats in chosen toolchain.

## 5. Alternatives and trade-offs

- **Design-first vs code-first:** design-first enables parallel client/backend and review; code-first is faster for internal APIs but docs drift easier.
- **OpenAPI vs Spring REST Docs:** REST Docs derives docs from tests (strong examples/tests); OpenAPI gives machine-readable spec/clients; can combine.
- **Generated client vs handwritten client:** generated clients ensure schema alignment but may be verbose/awkward; wrap or customize.
- **Contract tests vs schema validation:** schema validation checks shape; behavior/contract tests check semantics/status/errors; use both.
- **When not to over-specify:** internal-only prototypes may start lightweight; public/shared APIs benefit from full contract.

## 6. Decision guide

| Situation | Prefer | Avoid / note |
|---|---|---|
| Multiple clients/teams | Design-first OpenAPI + review | Undocumented controller drift |
| Public contract stability | CI schema diff/breaking check | Changing response fields silently |
| Spring controller tests | REST Docs/MockMvc + OpenAPI validation | Docs with no executable checks |
| Generated client needed | Reliable generator pinned in build | Ad-hoc untracked generated code |
| Error/auth documentation | Explicit ProblemDetail/auth schemas | Only 200-response happy path |

## 7. Production checklist

- [ ] Spec covers all paths, params, bodies, statuses, errors, auth, and pagination.
- [ ] Examples are valid and sensitive data is not leaked.
- [ ] CI validates implementation responses against schemas and detects breaking diffs.
- [ ] Docs/spec version matches deployed API version; deprecation documented.
- [ ] Generated code/build artifacts reproducible and committed or generated on demand.

## 8. Pitfalls

1. **Spec drifts from code** — contract tests/schema validation required; code-first docs can silently diverge.
2. **Documenting only 200 responses** — clients miss 400/404/409/ProblemDetail schemas; document errors.
3. **Weak schema (`object`/no required fields)** — no real validation; define properties/types/required.
4. **Hard-coded server URLs/secrets** — docs leak internal hosts/credentials; use variables/examples.
5. **Ignoring breaking changes** — additive fields usually safe; removed/renamed/type-changed fields break clients; enforce diff checks.

## 9. Verified example

Path: `code/` — not written yet.

- **Planned lab:** OpenAPI 3.1 spec for a versioned book API, MockMvc/schema conformity tests, generated docs/client, and a breaking-change check in Gradle/CI.
- **Evidence required at verification:** Gradle test output, spec validation result, generated artifact evidence, and pinned tool docs.

## 10. Self-check

1. What are the main OpenAPI 3.1 sections and reusable components?
2. When do you choose design-first vs code-first?
3. How do contract tests catch drift between spec and controller?
4. Which schema changes are breaking for clients?

## 11. Sources

- **Target official sources:** OpenAPI Specification 3.1, JSON Schema docs, Spring REST Docs/springdoc docs, chosen validator/generator docs.
- **Volume books:** API Design Patterns; Designing Web APIs.
- **Packet plan:** create `sources/excerpts/06-openapi-contract-first.md` with official excerpts and book locators.

## 12. Changelog

- 2026-12-17: created (outline).
- 2026-12-22: detailed chapter-specific outline added (plan only, no verified claims).
