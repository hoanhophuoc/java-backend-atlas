---
id: 06.rest-api-design-principles
title: REST API Design Principles
part: 06-api-design
chapter: 1
level: middle
status: outline
verified_at: null
versions:
  java: '27'
  spring-boot: 4.2.1
sources: []
prerequisites: []
related: []
tags:
- api
- rest
---

# REST API Design Principles

> **Status:** outline — structure only, no verified claims yet.
> Author this chapter via `meta/authoring-protocol.md` (research packet → draft → independent verification).

## 1. Why it matters / mental model

- **Why it matters:** APIs are long-lived contracts; inconsistent resources, status codes, pagination, and errors make every client integration harder.
- **Mental model:** HTTP resource model + uniform interface + representation negotiation + explicit contract; design around use cases and resources, not database tables.
- **Learning outcomes:** design resource URLs/methods/status; use idempotency/caching; define error/pagination/versioning conventions; review APIs for consistency.
- **Prerequisites / artifact:** chapter 04 MVC/REST, HTTP basics; lab with an API design review and a small contract-first spec.

## 2. How it works (deep dive)

- Resources/URIs: nouns, hierarchy, identifiers, query vs path, sub-resources, actions/commands caveats, URI stability.
- HTTP semantics: safe/idempotent methods, status code families (200/201/202/204/3xx/400/401/403/404/409/422/429/5xx), headers (Location, ETag, Retry-After).
- Representations/content negotiation: JSON media types, problem+json, versioning, field naming, timestamps, null/optional conventions, bulk operations.
- Idempotency and retries: idempotency keys, PUT vs POST, duplicate detection, safe retries, concurrency/preconditions (`If-Match`).
- Pagination/filtering/sorting: offset/cursor, page metadata/links, bounded page size, filter grammar, error behavior on invalid queries.
- Caching/conditional requests: Cache-Control, ETag/If-None-Match, Last-Modified, CDN/proxy behavior, invalidation.
- Errors/observability/security boundaries: uniform ProblemDetail shape, correlation IDs, rate limiting, auth status codes, no internal details.
- API review checklist and anti-patterns (RPC-in-REST, verbs in URLs, leaking DB schema, returning 200 on error).

## 3. Modern usage (java 27 / spring-boot 4.2.1)

- **Version-pinned setup:** Boot 4.2.1, Spring MVC, ProblemDetail, `@Valid`, OpenAPI 3.1 spec; Java 27 toolchain.
- **Guided labs:** design a resource model and endpoint table; implement 201/Location, 204, 409, idempotency key, ETag; review a bad API and refactor it.
- **Best practices:** consistent naming/status/error format; document idempotency/versioning/pagination; validate inputs; bound responses; avoid exposing internals.
- **Code module (planned):** `code/java-rest-api-design/` — not written.

## 4. Latest capabilities in the pinned version (current APIs only)

- Spring Framework 7.1.1 and Spring Boot 4.2.1 MVC, `RestClient`, HTTP interfaces, and ProblemDetail.
- Resource modeling, status codes, idempotency, caching, and versioning with current APIs.

## 5. Alternatives and trade-offs

- **REST vs RPC (gRPC/GraphQL):** REST fits resource-oriented HTTP caching/simplicity; gRPC fits typed high-performance RPC; GraphQL fits client-shaped graphs.
- **URI vs header/media-type versioning:** URI is visible/cacheable; headers/media types keep URLs stable but add complexity.
- **Offset vs cursor pagination:** offset is simple for small/admin data; cursor is stable for large/live collections.
- **Strict vs permissive response fields:** strict DTOs clarify contracts; permissive maps ease evolution but hurt type safety/docs.
- **When not to expose CRUD endpoints:** model business use cases/commands when invariants span aggregates; avoid generic database mirrors.

## 6. Decision guide

| Situation | Prefer | Avoid / note |
|---|---|---|
| Create resource | POST → 201 + Location | Returning 200 without resource identity |
| Replace resource idempotently | PUT with full representation | PUT for partial updates |
| Delete | DELETE → 204/404 | 200 with fake success |
| Large/live list | Cursor pagination + bounded limit | Unbounded offset pages |
| Validation/business conflict | 400/409/422 with ProblemDetail | 200 + `{success:false}` |
| Retried client write | Idempotency key + stored result | Assuming network never retries |

## 7. Production checklist

- [ ] Resource naming, status codes, error shape, and versioning are documented.
- [ ] All list endpoints bounded/paginated with stable ordering.
- [ ] Idempotency and concurrency rules documented for write endpoints.
- [ ] Caching/conditional headers configured where useful.
- [ ] API contract reviewed for security, validation, and internal detail leakage.

## 8. Pitfalls

1. **Status code 200 for all outcomes** — hides errors from clients/monitoring; use correct 4xx/5xx.
2. **Leaking database entities/columns** — couples API to schema and exposes sensitive fields; use DTOs.
3. **Verbs in resource URLs for CRUD** — inconsistent; reserve action endpoints for true commands.
4. **Unbounded collections** — memory/latency/database overload; cap page size and require filters.
5. **Breaking change without versioning/retirement** — client outages; define compatibility and retirement policy.

## 9. Verified example

Path: `code/` — not written yet.

- **Planned lab:** endpoint/contract design plus implementation snippets for 201/Location, 204, 409, idempotency key, ETag; review checklist artifact.
- **Evidence required at verification:** tested controller behavior, contract/spec artifact, and official RFC/Spring citations.

## 10. Self-check

1. Which HTTP methods are safe and idempotent, and why does it matter?
2. When do you return 400, 404, 409, and 422?
3. How do offset and cursor pagination differ at scale?
4. How should an API signal versioning and retirement?

## 11. Sources

- **Target official sources:** RFC 9110 (HTTP semantics), RFC 9457 (Problem Details), OpenAPI 3.1 spec, Spring Framework 7.1.1 MVC/versioning docs, Zalando guidelines.
- **Volume books:** API Design Patterns; Designing Web APIs.
- **Packet plan:** create `sources/excerpts/06-rest-api-design-principles.md` with RFC/official excerpts and book locators.

## 12. Changelog

- 2026-12-17: created (outline).
- 2026-12-22: detailed chapter-specific outline added (plan only, no verified claims).
- 2026-12-23: migrated outline to Java 27 / Spring Boot 4.2.1 latest-only coverage.
