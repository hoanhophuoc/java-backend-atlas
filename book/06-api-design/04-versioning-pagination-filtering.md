---
id: 06.versioning-pagination-filtering
title: Versioning, Pagination, and Filtering
part: 06-api-design
chapter: 4
level: senior
status: verified
verified_at: "2026-12-23"
versions:
  java: "27"
  spring-framework: "7.1.1"
  spring-boot: "4.2.1"
sources:
  - id: spring-framework-api-versioning
    type: official
    locator: "Spring Framework 7.1: API Versioning"
    url: "https://docs.spring.io/spring-framework/reference/7.1/web/webmvc-versioning.html"
  - id: spring-framework-api-version-config
    type: official
    locator: "Spring Framework 7.1: API Version MVC Config"
    url: "https://docs.spring.io/spring-framework/reference/7.1/web/webmvc/mvc-config/api-version.html"
  - id: spring-framework-request-mapping
    type: official
    locator: "Spring Framework 7.1: Mapping Requests"
    url: "https://docs.spring.io/spring-framework/reference/7.1/web/webmvc/mvc-controller/ann-requestmapping.html"
  - id: spring-framework-deprecation-javadoc
    type: official
    locator: "Spring Framework 7.1.1 Javadoc: StandardApiVersionDeprecationHandler"
    url: "https://docs.spring.io/spring-framework/docs/7.1.1/javadoc-api/org/springframework/web/accept/StandardApiVersionDeprecationHandler.html"
  - id: spring-framework-configurer-javadoc
    type: official
    locator: "Spring Framework 7.1.1 Javadoc: ApiVersionConfigurer"
    url: "https://docs.spring.io/spring-framework/docs/7.1.1/javadoc-api/org/springframework/web/servlet/config/annotation/ApiVersionConfigurer.html"
  - id: boot-42-application-properties
    type: official
    locator: "Spring Boot 4.2 Application Properties"
    url: "https://docs.spring.io/spring-boot/4.2/appendix/application-properties/index.html"
  - id: boot-42-servlet
    type: official
    locator: "Spring Boot 4.2 Reference: Servlet Web Applications"
    url: "https://docs.spring.io/spring-boot/4.2/reference/web/servlet.html"
  - id: rfc9745
    type: official
    locator: "RFC 9745: The Deprecation HTTP Response Header Field"
    url: "https://www.rfc-editor.org/rfc/rfc9745.html"
  - id: rfc8594
    type: official
    locator: "RFC 8594: The Sunset HTTP Header Field"
    url: "https://www.rfc-editor.org/rfc/rfc8594.html"
  - id: packet-06-versioning-pagination-filtering
    type: internal
    locator: "sources/excerpts/06-versioning-pagination-filtering.md"
prerequisites:
  - 06.rest-api-design-principles
  - 04.postgresql-indexing-and-explain
related:
  - 06.openapi-contract-first
tags:
  - api
  - versioning
  - pagination
---

# Versioning, Pagination, and Filtering

> **TL;DR.** Prefer additive evolution; version only unavoidable breaking changes and pick one documented strategy. Spring Framework 7.1 supports `@RequestMapping(version = "1.2")` / `"1.2+"`, header/query/path/media-type resolvers through `ApiVersionConfigurer`, 400 errors for missing/unsupported versions, and `StandardApiVersionDeprecationHandler` for `Deprecation`/`Sunset`/`Link` headers. Paginate large or live collections with a stable sort plus unique tiebreaker and cursor; cap `limit` and allowlist filters/sorts.

## 1. Why it matters / mental model

APIs change. Removing a field, changing a type, tightening validation, or changing pagination semantics breaks clients unless you define what is compatible and how old versions retire. At the same time, unbounded `limit`, deep `OFFSET`, and arbitrary client-provided sort columns can overload a database or create injection risks.

Mental model:

```text
compatibility policy -> additive changes in current version
                     -> breaking change => new version (fixed/baseline mappings)
                     -> deprecation + sunset headers + docs -> retirement
list request -> allowlisted filters/sort -> capped limit -> stable cursor -> next page
```

## 2. How it works (deep dive)

**Compatibility taxonomy.** Additive optional fields, new endpoints, new optional request parameters, and new enum values for clients that tolerate them are usually compatible. Removing/renaming fields, changing types or status codes, making optional fields required, changing error shapes, or changing ordering/pagination semantics are breaking. Document the policy and a retirement window; publish specs per version (chapter 05).

**Versioning strategies.** Spring MVC supports four built-in resolvers plus custom resolvers [Spring Framework API Versioning](https://docs.spring.io/spring-framework/reference/7.1/web/webmvc-versioning.html):

- **Header** (`configurer.useRequestHeader("X-API-Version")`): clean URLs; clients must set headers; proxies/caches vary by header.
- **Query parameter** (`useQueryParam("version")`): easy to test and link; pollutes query strings/cache keys.
- **Path segment** (`usePathSegment(index)` with a path variable such as `/{version}`): visible and easy to route; requires path template and index setup.
- **Media type parameter** (`useMediaTypeParameter(MediaType, "version")`): uses content negotiation; less obvious to clients and tooling.
- **Custom `ApiVersionResolver`**: for existing platform conventions.

Pick one strategy for the API and apply it consistently. Mixing strategies makes resolution and client SDKs unpredictable.

**Spring Framework 7.1 versioning model.** An `ApiVersionStrategy` resolves the request version through `ApiVersionResolver`, parses it via `ApiVersionParser` (default `SemanticApiVersionParser` parses major/minor/patch and defaults missing minor/patch to 0), validates it, and handles deprecation hints [Spring Framework API Versioning](https://docs.spring.io/spring-framework/reference/7.1/web/webmvc-versioning.html). Configure it with `WebMvcConfigurer.configureApiVersioning(ApiVersionConfigurer configurer)`; Boot binds `spring.mvc.apiversion.*` properties and injects `ApiVersionDeprecationHandler` beans [Spring Framework API Version Config](https://docs.spring.io/spring-framework/reference/7.1/web/webmvc/mvc-config/api-version.html), [Boot Application Properties](https://docs.spring.io/spring-boot/4.2/appendix/application-properties/index.html), [Boot Servlet](https://docs.spring.io/spring-boot/4.2/reference/web/servlet.html).

**Request mappings and errors.** `@RequestMapping(version = ...)` (and `@GetMapping`, `@PostMapping`, etc. with `version`) supports a fixed version (`"1.2"`), a baseline version (`"1.2+"` matching that and supported versions above), and no version (matches any version with lowest priority) [Spring Framework Request Mapping](https://docs.spring.io/spring-framework/reference/7.1/web/webmvc/mvc-controller/ann-requestmapping.html). When multiple methods match, the highest version less than or equal to the request version wins; unversioned methods serve clients created before versioned mappings were introduced. Unsupported versions raise `InvalidApiVersionException` (400); missing versions raise `MissingApiVersionException` (400) when version is required; `NotAcceptableApiVersionException` (which inherits from `InvalidApiVersionException`) also results in 400 for unacceptable version selection [Spring Framework API Version Config](https://docs.spring.io/spring-framework/reference/7.1/web/webmvc/mvc-config/api-version.html), [Request Mapping](https://docs.spring.io/spring-framework/reference/7.1/web/webmvc/mvc-controller/ann-requestmapping.html). By default supported versions are detected from controller mappings; configure explicit supported versions and required/default behavior deliberately.

**Deprecation and sunset.** `StandardApiVersionDeprecationHandler` sets `Deprecation`, `Sunset`, and `Link` headers according to RFC 9745 and RFC 8594 [Spring Framework API Version Config](https://docs.spring.io/spring-framework/reference/7.1/web/webmvc/mvc-config/api-version.html). Configure each deprecated version with `configureVersion("1.0")` returning a `VersionSpec`; use `setDeprecationDate`, `setDeprecationLink`, `setSunsetDate`, `setSunsetLink` [VersionSpec Javadoc](https://docs.spring.io/spring-framework/docs/7.1.1/javadoc-api/org/springframework/web/accept/StandardApiVersionDeprecationHandler.html). RFC 9745 defines the `Deprecation` header and RFC 8594 defines `Sunset` [RFC 9745](https://www.rfc-editor.org/rfc/rfc9745.html), [RFC 8594](https://www.rfc-editor.org/rfc/rfc8594.html). Emit these headers on deprecated-version responses and document migration links.

**Pagination.** Offset pagination (`offset`/`limit`) is easy to understand and supports jump-to-page UIs, but rows shift when data changes and deep offsets scan/discard many rows. Cursor (keyset) pagination encodes the last seen sort key and ID, then queries rows after that key in the chosen order. It stays stable and efficient for large or live lists. Requirements for cursor pagination:

1. Allowlisted sort fields mapped to columns/expressions, with a deterministic unique tiebreaker (e.g., `id`) appended to every sort.
2. A cursor that encodes sort key + tiebreaker and is validated; reject malformed or stale cursors with 400 ProblemDetail.
3. A bounded `limit` (for example 1-50) with a server default; do not let clients request unbounded pages.
4. Consistent filter + sort + cursor semantics; changing sort invalidates old cursors.

`totalCount` is expensive on large filters; prefer `nextCursor`/has-more or cache/approximate totals when the UI needs them.

**Filtering and sorting.** Treat query params as a contract: allowlist field names, operators, and sort directions; validate formats/ranges and combine with pagination. Map allowlisted names to safe query paths or expressions; never concatenate client text into SQL or accept arbitrary column names. Ensure filters and sorts align with indexes/query plans (volume 04), and add request timeouts or maximum page scans.

**Testing and monitoring.** Add contract tests per version, tests for missing/unsupported versions, deprecation headers, cursor boundaries (first/last page, deleted anchor), filter/sort allowlists, and invalid pagination parameters. Monitor version usage, 4xx version errors, query latency, and rows-scanned/page metrics.

## 3. Modern usage (Java 27 / Spring Boot 4.2.1 / Spring Framework 7.1.1)

Configure one version resolver and deprecation hints:

```java
@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Override
    public void configureApiVersioning(ApiVersionConfigurer configurer) {
        configurer.useRequestHeader("X-API-Version");
        StandardApiVersionDeprecationHandler deprecation = new StandardApiVersionDeprecationHandler();
        deprecation.configureVersion("1.0")
                .setDeprecationDate(ZonedDateTime.parse("2026-12-01T00:00:00Z"))
                .setDeprecationLink(URI.create("https://example.com/api/deprecation"))
                .setSunsetDate(ZonedDateTime.parse("2027-06-01T00:00:00Z"))
                .setSunsetLink(URI.create("https://example.com/api/sunset"));
        configurer.setDeprecationHandler(deprecation);
    }
}
```

Versioned mappings and a capped page size:

```java
@GetMapping(value = "/{id}", version = "1.0", produces = MediaType.APPLICATION_JSON_VALUE)
BookV1 getV1(@PathVariable String id) { ... }

@GetMapping(value = "/{id}", version = "1.1", produces = MediaType.APPLICATION_JSON_VALUE)
ResponseEntity<BookResponse> get(@PathVariable String id,
        @RequestHeader(value = HttpHeaders.IF_NONE_MATCH, required = false) String ifNoneMatch) { ... }

@GetMapping(version = "1.1")
BookPageResponse list(
        @RequestParam(defaultValue = "20") @Min(1) @Max(50) int limit,
        @RequestParam(required = false) String cursor,
        @RequestParam(required = false) String genre,
        @RequestParam(required = false) String sort) {
    BookCatalog.PageSlice slice = catalog.page(limit, cursor, genre, sort);
    return new BookPageResponse(slice.items().stream().map(BookResponse::from).toList(), slice.nextCursor());
}
```

The lab's `BookCatalog.page` allowlists `title`, `year`, and `author`, appends `Book::id` as tiebreaker, filters by exact genre, rejects other sort fields and invalid/unknown cursors with `InvalidQueryException`, and encodes the cursor as URL-safe Base64 of `sort|value|id`. Production implementations encode a versioned cursor payload and must handle deleted anchors.

`application.properties` can set explicit defaults instead of Java config when sufficient:

```properties
spring.mvc.apiversion.use.header=X-API-Version
```

With global required versioning, non-REST MVC endpoints such as `/graphql` must also send the header if they go through the same MVC handler mapping; in the lab GraphQL test requests include `X-API-Version: 1.1`. Keep versioning rules explicit for every exposed endpoint.

## 4. Latest capabilities in the pinned version (current APIs only)

- Spring Framework 7.1.1 API versioning: `@RequestMapping(version=...)`, fixed/baseline/no-value matching, `ApiVersionConfigurer`, semantic parsing, supported-version validation, and 400 exceptions [Spring Framework API Versioning](https://docs.spring.io/spring-framework/reference/7.1/web/webmvc-versioning.html).
- `StandardApiVersionDeprecationHandler` with `Deprecation`, `Sunset`, and `Link` headers per RFC 9745/8594 [Javadoc](https://docs.spring.io/spring-framework/docs/7.1.1/javadoc-api/org/springframework/web/accept/StandardApiVersionDeprecationHandler.html).
- Boot 4.2.1 `spring.mvc.apiversion.*` properties and auto-injection of `ApiVersionDeprecationHandler` beans [Boot Properties](https://docs.spring.io/spring-boot/4.2/appendix/application-properties/index.html), [Boot Servlet](https://docs.spring.io/spring-boot/4.2/reference/web/servlet.html).
- Framework 7.1.1 `HandlerMethodValidationException` mapping for parameter constraints such as `@Min`/`@Max` on `limit` (chapter 03).

## 5. Alternatives and trade-offs

- **URI path vs header vs query vs media type:** path is visible and simple for gateways/caches; header keeps URLs clean and is easy for SDKs; query params are easy to debug but cache-key noise; media type is HTTP-idiomatic but less obvious. Consistency matters more than the exact choice.
- **Offset vs cursor:** offset supports numbered pages/small data; cursor stays fast and stable on large/live datasets but cannot jump to arbitrary page numbers and needs a stable sort/tiebreaker.
- **Total count vs next cursor:** total count helps UIs but adds an expensive COUNT query; next cursor/cheap approximate totals scale better.
- **Baseline vs fixed mappings:** baseline (`"1.1+"`) propagates the latest implementation to newer versions; fixed versions isolate behavior per release. Use baseline only when behavior is intentionally shared.
- **Version only on breaks vs version every change:** versioning every additive change creates maintenance explosion; version only unavoidable breaks and deprecate deliberately.
- **Rich filter DSL vs fixed query parameters:** a DSL is flexible but needs a parser/allowlist/index mapping; fixed params are simpler and safer.

## 6. Decision guide

| Situation | Prefer | Avoid / note |
|---|---|---|
| New public API versioning | One documented resolver strategy | Mixing header/path/query randomly |
| Request lacks/uses unsupported version | 400 ProblemDetail from versioning strategy | Silent fallback to latest without documentation |
| Deprecated version still served | `Deprecation`/`Sunset`/`Link` headers + docs | Silent removal |
| Large/live list | Cursor + unique tiebreaker + capped limit | Deep `OFFSET` or unbounded `limit` |
| Filter/sort from client | Allowlisted fields -> safe query paths | Client column names or SQL fragments |
| Expensive total count | Omit or cache approximate totals; return `nextCursor` | COUNT query dominating every page |

## 7. Production checklist

- [ ] Breaking-change, versioning, deprecation, and retirement policy is documented.
- [ ] Version resolver, supported versions, missing/unsupported behavior, and deprecation headers are tested.
- [ ] Every list endpoint caps `limit`, has a deterministic sort with unique tiebreaker, and validates cursors.
- [ ] Filter/sort fields are allowlisted and aligned with database indexes/query plans.
- [ ] Version usage and 4xx/version errors are monitored; sunset dates are communicated.
- [ ] OpenAPI specs are versioned alongside deployed API versions.

## 8. Pitfalls

1. **Unbounded page size:** memory and database overload; enforce server-side max and test boundary values.
2. **Unstable offset pagination on live data:** duplicates/skips while rows change; use keyset/cursor with tiebreaker.
3. **Cursor without tiebreaker:** equal sort values make page boundaries ambiguous; append a unique key.
4. **Arbitrary sort/filter input:** injection or data leaks and slow scans; map allowlisted names only.
5. **Mixing 400 and 406 expectations for version errors:** unsupported/unacceptable API version exceptions produce 400 in Spring MVC versioning; align clients and tests with documented behavior.
6. **Serving deprecated versions without headers or sunset plan:** clients miss migration deadlines; configure deprecation handler and docs.
7. **Requiring versions globally without considering non-REST endpoints:** GraphQL or docs endpoints through MVC may need the header or explicit exclusion; test each path.

## 9. Verified example

`code/java-api-design/` uses Spring Framework 7.1.1 / Spring Boot 4.2.1 with header versioning.

- `VersioningPaginationTest` (5 tests):
  - `version10RetainsOldShapeAndSendsDeprecationHeaders`: v1.0 response returns `BookV1` without `isbn` and includes `Deprecation`, `Sunset`, and `Link` headers; v1.0 list returns old shape.
  - `version11ReturnsFullRepresentationAndEtag`: v1.1 returns full fields and ETag `"book-1-v1"`.
  - `missingAndUnsupportedVersionsReturn400ProblemDetail`: no header and `9.9` both return 400 `application/problem+json`.
  - `cursorPaginationWalksStableOrdering`: `genre=craft&sort=title&limit=1` returns `Clean Code` with `nextCursor`; the next request returns `Software Engineering at Google` and no next cursor.
  - `sortAndGenreFiltersAreAllowlisted`: `genre=architecture&sort=year` returns book-4; `sort=isbn` returns 400 `invalid-query`.
- `ValidationBoundaryTest` verifies `limit=999` produces a validation ProblemDetail and invalid cursor produces `invalid-query`.

Run:

```bash
cd code/java-api-design
./gradlew --no-daemon test build
```

The module passes 28 tests.

## 10. Self-check

1. Which changes require a new API version, and which are additive?
2. How do fixed, baseline, and unversioned `@RequestMapping(version=...)` mappings behave?
3. What do `InvalidApiVersionException` and `MissingApiVersionException` map to?
4. Why does cursor pagination need a unique tiebreaker?
5. How do you prevent filter/sort parameters from causing injection or slow queries?

## 11. Sources

| # | Source | Type | Used for | Verified |
|---|---|---|---|---|
| 1 | [Spring Framework 7.1 API Versioning](https://docs.spring.io/spring-framework/reference/7.1/web/webmvc-versioning.html) | official | Resolvers, parser, validation, deprecation handler | 2026-12-23 |
| 2 | [API Version MVC Config](https://docs.spring.io/spring-framework/reference/7.1/web/webmvc/mvc-config/api-version.html) | official | `configureApiVersioning`, header resolver, 400 behavior | 2026-12-23 |
| 3 | [Mapping Requests](https://docs.spring.io/spring-framework/reference/7.1/web/webmvc/mvc-controller/ann-requestmapping.html) | official | Fixed/baseline/no-value version mapping, `NotAcceptableApiVersionException` | 2026-12-23 |
| 4 | [StandardApiVersionDeprecationHandler Javadoc](https://docs.spring.io/spring-framework/docs/7.1.1/javadoc-api/org/springframework/web/accept/StandardApiVersionDeprecationHandler.html) and [ApiVersionConfigurer Javadoc](https://docs.spring.io/spring-framework/docs/7.1.1/javadoc-api/org/springframework/web/servlet/config/annotation/ApiVersionConfigurer.html) | official | VersionSpec configuration and configurer methods | 2026-12-23 |
| 5 | [Boot 4.2 Application Properties](https://docs.spring.io/spring-boot/4.2/appendix/application-properties/index.html) and [Servlet](https://docs.spring.io/spring-boot/4.2/reference/web/servlet.html) | official | `spring.mvc.apiversion.*`, deprecation handler injection | 2026-12-23 |
| 6 | [RFC 9745](https://www.rfc-editor.org/rfc/rfc9745.html) and [RFC 8594](https://www.rfc-editor.org/rfc/rfc8594.html) | official | `Deprecation` and `Sunset` headers | 2026-12-23 |
| 7 | `sources/excerpts/06-versioning-pagination-filtering.md` | internal | Packet excerpts and lab evidence | 2026-12-23 |

## 12. Changelog

- 2026-12-17: created (outline).
- 2026-12-22: detailed outline added.
- 2026-12-23: migrated outline to Java 27 / Boot 4.2.1; authored and verified with packet, lab, and verification record.
