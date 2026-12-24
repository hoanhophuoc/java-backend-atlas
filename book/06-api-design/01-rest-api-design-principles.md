---
id: 06.rest-api-design-principles
title: REST API Design Principles
part: 06-api-design
chapter: 1
level: middle
status: verified
verified_at: "2026-12-23"
versions:
  java: "27"
  spring-framework: "7.1.1"
  spring-boot: "4.2.1"
sources:
  - id: rfc9110
    type: official
    locator: "RFC 9110: HTTP Semantics"
    url: "https://www.rfc-editor.org/rfc/rfc9110.html"
  - id: rfc9457
    type: official
    locator: "RFC 9457: Problem Details for HTTP APIs"
    url: "https://www.rfc-editor.org/rfc/rfc9457.html"
  - id: openapi-321
    type: official
    locator: "OpenAPI Specification v3.2.1"
    url: "https://spec.openapis.org/oas/v3.2.1.html"
  - id: spring-framework-error-responses
    type: official
    locator: "Spring Framework 7.1: Error Responses"
    url: "https://docs.spring.io/spring-framework/reference/7.1/web/webmvc/mvc-ann-rest-exceptions.html"
  - id: spring-framework-71-release-notes
    type: official
    locator: "Spring Framework 7.1 Release Notes"
    url: "https://github.com/spring-projects/spring-framework/wiki/Spring-Framework-7.1-Release-Notes"
  - id: boot-42-servlet
    type: official
    locator: "Spring Boot 4.2 Reference: Servlet Web Applications"
    url: "https://docs.spring.io/spring-boot/4.2/reference/web/servlet.html"
  - id: boot-42-testing
    type: official
    locator: "Spring Boot 4.2 Reference: Testing Spring Boot Applications"
    url: "https://docs.spring.io/spring-boot/4.2/reference/testing/spring-boot-applications.html"
  - id: packet-06-rest-api-design-principles
    type: internal
    locator: "sources/excerpts/06-rest-api-design-principles.md"
prerequisites:
  - 02.web-mvc-and-rest
related:
  - 06.problem-detail-rfc9457
tags:
  - api
  - rest
---

# REST API Design Principles

> **TL;DR.** Treat each HTTP API as a long-lived contract. Model resources as nouns, use methods with their defined safety and idempotency semantics, return standard status codes and ProblemDetail errors, make writes retry-safe with idempotency keys and preconditions, bound every collection, and expose only DTOs. The lab verifies 201/204/304/409/412 behavior on Java 27 / Spring Boot 4.2.1.

## 1. Why it matters / mental model

Clients, SDKs, gateways, monitors, and caches all depend on HTTP semantics. A `200` body with `{"success": false}` hides failures from monitoring and generic clients; unbounded lists and entity-shaped responses leak storage details and create load spikes.

The working model is:

```text
resource URI + HTTP method + representation media type + precondition headers
        |                  |                    |
     nouns, stable     safe/idempotent     JSON / problem+json
```

Design from use cases and resources, not database tables. A resource is a named thing or collection with a stable representation; a command that does not fit CRUD deserves an explicit action resource or a task state, not a verb smuggled into every URL.

## 2. How it works (deep dive)

**Safe and idempotent methods.** RFC 9110 defines safe methods as read-only from the client's perspective; idempotent methods have the same effect when repeated. `GET`, `HEAD`, `OPTIONS`, and `TRACE` are safe; `GET`, `HEAD`, `PUT`, `DELETE`, and `OPTIONS` are idempotent. `POST` is neither safe nor idempotent, which is why retried creates need an application-level idempotency key [RFC 9110](https://www.rfc-editor.org/rfc/rfc9110.html).

**Status codes and headers.** Use 2xx for success, 3xx for redirects/cache validation, 4xx for client-correctable failures, and 5xx for server faults [RFC 9110](https://www.rfc-editor.org/rfc/rfc9110.html):

- `201 Created` should include `Location` identifying the created resource.
- `204 No Content` for a successful write with no response body, such as `DELETE` or a successful `PUT`.
- `304 Not Modified` for a conditional `GET` whose `If-None-Match` matches the current `ETag`.
- `400 Bad Request` for malformed syntax or invalid parameters; `404 Not Found` for a missing target resource; `409 Conflict` when the request conflicts with current state; `412 Precondition Failed` when `If-Match` does not match.
- `401` and `403` for authentication and authorization when those layers are configured; do not disguise them as generic errors.

**Preconditions and concurrency.** An `ETag` identifies a representation version. A write with `If-Match` applies only when the client holds the current version; otherwise return `412`. A conditional `GET` with `If-None-Match` returns `304` and saves bandwidth [RFC 9110](https://www.rfc-editor.org/rfc/rfc9110.html). ETags can be strong validators derived from a version counter or content hash; avoid weak validators for writes where exact state matters.

**Idempotent creates and retries.** `POST` may create two resources if a client retries after a timeout. Accept an `Idempotency-Key` header, store the key with the original outcome (status, `Location`, body), and return the stored outcome for repeats. Scope keys to a client/tenant and expire them after a documented window; the map in the lab is in-memory for clarity, while production stores the key and resource atomically in a database.

**Representations and content negotiation.** Return DTOs, not persistence entities. Define JSON field names, null/omission rules, timestamp format (such as RFC 3339 strings), and money/number precision. Use `produces`/`consumes` and media types deliberately; `application/problem+json` is the standard media type for RFC 9457 errors [RFC 9457](https://www.rfc-editor.org/rfc/rfc9457.html). Spring MVC renders `ProblemDetail`/`ErrorResponse` with RFC 9457 semantics, and `ProblemDetail.status` determines the HTTP status [Spring Framework Error Responses](https://docs.spring.io/spring-framework/reference/7.1/web/webmvc/mvc-ann-rest-exceptions.html).

**Pagination, filtering, sorting.** Every collection endpoint must be bounded and stably ordered. Offset pagination is simple for small datasets and jump-to-page UIs; cursor (keyset) pagination avoids shifting rows and deep offsets for large or live collections (chapter 04). Filter and sort parameters are a contract: allowlist fields and operators, validate types/ranges, and map them to indexed query paths.

**Caching.** `Cache-Control`, `ETag`, `If-None-Match`, and `Last-Modified` let browsers, CDNs, and proxies reuse GET responses. Cache successful GETs only when authorization and tenant scoping make it safe; invalidate or version URLs when writes change representations.

**Errors, correlation, and security.** Errors should be uniform and safe: stable `type` URIs, human-readable `title`/`detail`, and no stack traces, SQL, hostnames, or tokens. Log internal details server-side with a correlation/trace id; include a separate correlation header or extension when clients need support references. Validate and authorize before expensive work, and do not expose internal identifiers or fields.

**Contract-first.** OpenAPI 3.2.1 is the current published OpenAPI Specification (10 September 2026); it defines paths, operations, parameters, request bodies, responses, components, and security schemes [OpenAPI 3.2.1](https://spec.openapis.org/oas/v3.2.1.html). Spring Boot 4.2.1 provides `spring-boot-starter-webmvc` and the `spring-boot-starter-webmvc-test` slice with auto-configured MockMvc [Boot Testing](https://docs.spring.io/spring-boot/4.2/reference/testing/spring-boot-applications.html).

## 3. Modern usage (Java 27 / Spring Boot 4.2.1)

Create with `201` and `Location`, an idempotency key, and a DTO:

```java
@PostMapping(version = "1.1", consumes = MediaType.APPLICATION_JSON_VALUE,
        produces = MediaType.APPLICATION_JSON_VALUE)
ResponseEntity<BookResponse> create(@Valid @RequestBody CreateBookRequest request,
        @RequestHeader(value = "Idempotency-Key", required = false) String idempotencyKey) {
    if (idempotencyKey != null) {
        StoredCreation existing = idempotentCreations.get(idempotencyKey);
        if (existing != null) {
            return ResponseEntity.created(existing.location()).body(BookResponse.from(existing.book()));
        }
    }
    Book created = catalog.create(request);
    URI location = ServletUriComponentsBuilder.fromCurrentRequest()
            .path("/{id}")
            .buildAndExpand(created.id())
            .toUri();
    if (idempotencyKey != null) {
        idempotentCreations.put(idempotencyKey, new StoredCreation(location, created));
    }
    return ResponseEntity.created(location).body(BookResponse.from(created));
}
```

Conditional GET and preconditioned `PUT`:

```java
@GetMapping(value = "/{id}", version = "1.1", produces = MediaType.APPLICATION_JSON_VALUE)
ResponseEntity<BookResponse> get(@PathVariable String id,
        @RequestHeader(value = HttpHeaders.IF_NONE_MATCH, required = false) String ifNoneMatch) {
    Book book = catalog.findById(id).orElseThrow(() -> new BookNotFoundException(id));
    String etag = BookCatalog.etag(book);
    if (etag.equals(ifNoneMatch)) {
        return ResponseEntity.status(HttpStatus.NOT_MODIFIED).eTag(etag).build();
    }
    return ResponseEntity.ok().eTag(etag).body(BookResponse.from(book));
}

@PutMapping(value = "/{id}", version = "1.1", consumes = MediaType.APPLICATION_JSON_VALUE)
ResponseEntity<Void> update(@PathVariable String id,
        @Valid @RequestBody UpdateBookRequest request,
        @RequestHeader(value = HttpHeaders.IF_MATCH, required = false) String ifMatch) {
    Book updated = catalog.update(id, request, ifMatch);
    return ResponseEntity.noContent().eTag(BookCatalog.etag(updated)).build();
}
```

Use `@WebMvcTest` or `@SpringBootTest` + `@AutoConfigureMockMvc` to assert status, headers, and bodies. In Boot 4.2, `@MockitoBean` replaces the removed `@MockBean`; `@SpringBootTest` does not add MockMvc by default, so add `@AutoConfigureMockMvc` when the full context is used [Boot Testing](https://docs.spring.io/spring-boot/4.2/reference/testing/spring-boot-applications.html).

## 4. Latest capabilities in the pinned version (current APIs only)

- Spring Framework 7.1.1 / Spring Boot 4.2.1 Spring MVC with RFC 9457 `ProblemDetail` and `ErrorResponse`; `instance` is not auto-populated as of 7.1 [Spring Framework 7.1 Release Notes](https://github.com/spring-projects/spring-framework/wiki/Spring-Framework-7.1-Release-Notes).
- `spring-boot-starter-webmvc` and `spring-boot-starter-webmvc-test` with `@AutoConfigureMockMvc`, `@MockitoBean`, and `@WebMvcTest` [Boot Servlet](https://docs.spring.io/spring-boot/4.2/reference/web/servlet.html), [Boot Testing](https://docs.spring.io/spring-boot/4.2/reference/testing/spring-boot-applications.html).
- Built-in API versioning in Spring MVC (`@RequestMapping(version = ...)`, `ApiVersionConfigurer`, `StandardApiVersionDeprecationHandler`) [Spring Framework 7.1 Error Responses](https://docs.spring.io/spring-framework/reference/7.1/web/webmvc/mvc-ann-rest-exceptions.html) and API versioning docs in chapter 04.
- OpenAPI 3.2.1 as the current specification baseline [OpenAPI 3.2.1](https://spec.openapis.org/oas/v3.2.1.html).

## 5. Alternatives and trade-offs

- **REST vs RPC (gRPC/GraphQL):** REST fits resource-oriented HTTP caching and broad clients; gRPC fits typed high-throughput service RPC; GraphQL fits client-shaped graphs. See chapter 06.
- **URI vs header/media-type versioning:** URI versions are visible and easy to route/cache; header/media-type versions keep URLs stable but add negotiation complexity. Pick one strategy and document it (chapter 04).
- **Offset vs cursor pagination:** offset supports numbered pages and small datasets; cursor keeps performance stable for large/live lists (chapter 04).
- **Idempotency key vs natural key:** a client-generated key handles retries for arbitrary POSTs; a natural unique key (such as ISBN) fits resources with domain uniqueness, but conflicts still need clear `409` behavior.
- **ETag preconditions vs last-write-wins:** preconditions prevent lost updates and make retries safe; last-write-wins is simpler but overwrites concurrent changes.
- **Strict DTO vs map:** DTOs type and document the contract; maps are flexible but hide schema and invite internal leakage.

## 6. Decision guide

| Situation | Prefer | Avoid / note |
|---|---|---|
| Create resource | `POST` -> `201` + `Location` | `200` with no resource identity |
| Replace resource idempotently | `PUT` with full representation and `If-Match` | `PUT` as partial update |
| Partial update | `PATCH` with documented patch media type | Ambiguous generic JSON merge |
| Delete | `DELETE` -> `204`/`404` | `200` with fake success |
| Duplicate resource | Unique constraint -> `409` ProblemDetail | Silent overwrite |
| Retried client write | `Idempotency-Key` + stored outcome | Assuming networks never retry |
| Large/live collection | Cursor pagination + cap | Unbounded list or unbounded `limit` |

## 7. Production checklist

- [ ] Resource names, methods, status codes, error shape, and versioning are documented.
- [ ] Request and response DTOs are explicit; persistence entities never cross the API boundary.
- [ ] Every list endpoint has a bounded page size, stable ordering, and documented filters/sorts.
- [ ] Write endpoints document idempotency and concurrency preconditions.
- [ ] Caching headers and conditional requests are configured where safe.
- [ ] Error responses never expose stack traces, SQL, internal hosts, or secrets.
- [ ] Contract tests cover status, headers, bodies, and error paths.

## 8. Pitfalls

1. **`200 OK` for every outcome:** hides errors from clients, metrics, and retries; use status codes that match RFC 9110.
2. **Leaking database entities:** couples clients to schema and exposes sensitive columns; map to DTOs.
3. **Unbounded collections:** memory, latency, and database overload; require pagination and size caps.
4. **Retrying non-idempotent POSTs:** duplicate resources; store and reuse an idempotency key outcome.
5. **Ignoring preconditions:** concurrent updates overwrite each other; return `412` when `If-Match` is stale.
6. **Returning internal exception text:** leaks infrastructure details; log internally and return safe detail.

## 9. Verified example

`code/java-api-design/` runs Java 27, Spring Boot 4.2.1, Spring Framework 7.1.1, Spring MVC, validation, GraphQL, gRPC, springdoc 3.3.1, and NetworkNT 3.0.9.

- `RestApiDesignTest` (4 tests):
  - `createReturns201WithLocationAndBody`: `POST /api/books` with `X-API-Version: 1.1` returns `201`, matching `Location`, and JSON body.
  - `idempotencyKeyReturnsTheSameCreatedBook`: repeating the same `Idempotency-Key` returns the same `Location` and body.
  - `etagAndIfMatchProtectUpdates`: GET returns ETag, `If-None-Match` returns `304`, wrong `If-Match` returns `412` ProblemDetail, correct `If-Match` returns `204` with a new ETag, and the next GET shows the update.
  - `deleteReturns204AndSecondDeleteReturns404`: first delete is `204` with empty body; second delete is `404` ProblemDetail.
- `ProblemDetailTest` verifies 404/409/400/415/406/500 error behavior; `VersioningPaginationTest` verifies versioned representations and pagination.

Run:

```bash
cd code/java-api-design
./gradlew --no-daemon test build
```

The module passes 28 tests.

## 10. Self-check

1. Which HTTP methods are safe and which are idempotent?
2. When should an API return `201`, `204`, `304`, `409`, and `412`?
3. How does an idempotency key make `POST` retries safe?
4. Why must every collection endpoint be bounded and stably ordered?
5. What should an error response never contain?

## 11. Sources

| # | Source | Type | Used for | Verified |
|---|---|---|---|---|
| 1 | [RFC 9110 HTTP Semantics](https://www.rfc-editor.org/rfc/rfc9110.html) | official | Safe/idempotent methods, status codes, ETag/If-Match/If-None-Match | 2026-12-23 |
| 2 | [RFC 9457 Problem Details](https://www.rfc-editor.org/rfc/rfc9457.html) | official | `application/problem+json` and problem members | 2026-12-23 |
| 3 | [OpenAPI Specification v3.2.1](https://spec.openapis.org/oas/v3.2.1.html) | official | Current OpenAPI contract structure | 2026-12-23 |
| 4 | [Spring Framework 7.1 Error Responses](https://docs.spring.io/spring-framework/reference/7.1/web/webmvc/mvc-ann-rest-exceptions.html) and [Release Notes](https://github.com/spring-projects/spring-framework/wiki/Spring-Framework-7.1-Release-Notes) | official | ProblemDetail rendering, status mapping, `instance` behavior | 2026-12-23 |
| 5 | [Spring Boot 4.2 Servlet Web Applications](https://docs.spring.io/spring-boot/4.2/reference/web/servlet.html) and [Testing](https://docs.spring.io/spring-boot/4.2/reference/testing/spring-boot-applications.html) | official | MVC auto-configuration, Problem Details property, MockMvc test slices | 2026-12-23 |
| 6 | `sources/excerpts/06-rest-api-design-principles.md` | internal | Packet excerpts and lab evidence | 2026-12-23 |

## 12. Changelog

- 2026-12-17: created (outline).
- 2026-12-22: detailed outline added.
- 2026-12-23: migrated outline to Java 27 / Boot 4.2.1; authored and verified with packet, lab, and verification record.
