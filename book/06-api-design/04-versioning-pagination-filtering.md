---
id: 06.versioning-pagination-filtering
title: Versioning, Pagination, and Filtering
part: 06-api-design
chapter: 4
level: senior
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
---

# Versioning, Pagination, and Filtering

> **Status:** outline — structure only, no verified claims yet.
> Author this chapter via `meta/authoring-protocol.md` (research packet → draft → independent verification).

## 1. Why it matters / mental model

- **Why it matters:** APIs evolve; without versioning, bounded pagination, and safe filtering, changes break clients and queries overload the database.
- **Mental model:** compatibility policy + version negotiation + query contract; every list request must be bounded, indexed, stable-ordered, and documented.
- **Learning outcomes:** choose versioning strategy; use Framework 7 API versioning; design cursor/offset pagination and filter/sort grammar; bound queries/indexes; retire safely.
- **Prerequisites / artifact:** REST principles, MVC, SQL/index basics; lab with versioned endpoints, cursor pagination, and filter validation.

## 2. How it works (deep dive)

- Compatibility/breaking change taxonomy: additive vs semantic breaks, retirement policy, client transition, documentation/changelog.
- Versioning strategies: URI path, header, query parameter, media-type parameter; pros/cons/cache/proxy/tooling behavior.
- Framework 7 MVC API versioning: `@RequestMapping(version=...)`, fixed/baseline/no-value priority, `ApiVersionStrategy`/resolver/parser, supported/required/default validation, 400 exceptions (`InvalidApiVersionException`, `MissingApiVersionException`, `NotAcceptableApiVersionException`).
- Boot `spring.mvc.apiversion.*` properties and sunset headers (`Sunset`, `Sunset`, `Link` per RFC 9745/8594); version-retirement tests.
- Pagination: offset/limit, `Page` metadata vs cursor/keyset pagination, stable sort with unique tiebreaker, total counts cost, page size caps, invalid cursor handling.
- Filtering/sorting grammar: allowlisted fields/operators, range/date parsing, injection/DoS risks, index alignment, sort whitelist, combining filters with pagination.
- Large result/query design: projections/DTOs, count query optimization, streaming/export vs API page, links/next cursor.
- Testing/monitoring: contract tests per version, pagination boundary tests, query plan/count checks.

## 3. Modern usage (java 27 / spring-boot 4.2.1 / spring-framework 7.1.1)

- **Version-pinned setup:** Boot 4.2.1/Spring Framework 7.1.1, Java 27; `@RequestMapping(version=...)` + one resolver; cursor/offset endpoints; MockMvc tests.
- **Guided labs:** version v1/v2 with header or path resolver; unsupported/missing version 400 test; cursor pagination with stable sort; allowlisted filter mapping to indexed query; retirement headers.
- **Best practices:** pick one version strategy; treat pagination/filter grammar as contract; cap page size; never expose arbitrary column sort; emit sunset headers; test versions in CI.
- **Code module (planned):** `code/java-api-versioning-pagination/` — not written.

## 4. Latest capabilities in the pinned version (current APIs only)

- Spring Framework 7.1.1 API versioning, pagination, and filtering support.
- `RestClient` and MVC contracts under Spring Boot 4.2.1.

## 5. Alternatives and trade-offs

- **URI versioning vs header/media-type:** URI is visible/simple for clients/proxies; headers keep URLs clean but complicate caching/discovery; media type is RESTful but harder for tools.
- **Offset pagination vs cursor:** offset fits admin/jump-to-page and small data; cursor fits live/large lists and stable performance.
- **Total count vs next-page only:** total helps UI but expensive on large filters; `Slice`/cursor avoids costly count.
- **Rich filter DSL vs fixed query params:** DSL is flexible but needs parser/allowlist/index mapping; fixed params are safer/simpler.
- **When to break vs layer:** prefer additive evolution; version only for unavoidable breaking changes to reduce maintenance matrix.

## 6. Decision guide

| Situation | Prefer | Avoid / note |
|---|---|---|
| New public API versioning | One documented strategy (URI or header) | Mixing several strategies randomly |
| Large/live list | Cursor + unique sort tiebreaker | Huge OFFSET + unbounded limit |
| Filter/sort from client | Allowlisted fields/operators | Raw SQL/column names from request |
| Retiring an API version | `Deprecation`/`Sunset`/`Link` headers + docs | Silent breaking change |
| Expensive total count | Omit/cache total or provide approximate/next cursor | Count query dominating every page |

## 7. Production checklist

- [ ] Breaking-change, version, and retirement policy documented.
- [ ] Version resolver and unsupported/missing tests cover 400 behavior.
- [ ] Page size caps, cursor validation, stable sort, and timeout/bounds set.
- [ ] Filter/sort fields allowlisted and backed by indexes/plans.
- [ ] Sunset headers and upgrade notes emitted for retired versions.

## 8. Pitfalls

1. **Unbounded page size** — memory/DB overload; cap and validate.
2. **Offset pagination on live/changing data** — duplicates/skips; use stable cursor/tiebreaker.
3. **Arbitrary sort/column injection** — data leaks/DoS; map allowlisted fields to query paths.
4. **Confusing 400 vs 406 for version errors** — mapping mismatch vs media negotiation; follow documented exceptions/statuses.
5. **Versioning every additive change** — maintenance explosion; evolve compatibly and retire deliberately.

## 9. Verified example

Path: `code/` — not written yet.

- **Planned lab:** versioned controller with resolver + 400 tests; cursor pagination with stable sort; allowlisted filter/sort with query-count/index evidence; sunset header test.
- **Evidence required at verification:** Gradle test output, MockMvc tests, query plan/limit evidence, and official versioning citations.

## 10. Self-check

1. Which API changes require a new version versus a compatible addition?
2. How do URI, header, query, and media-type versioning compare?
3. Why does cursor pagination need a stable unique sort?
4. How do you prevent filter/sort parameters from causing injection or slow queries?

## 11. Sources

- **Target official sources:** Spring Framework 7.1.1 API Versioning/Request Mapping reference, Framework 7.1.1 release notes, Boot 4.2.1 servlet/application properties, RFC 9745/RFC 8594, OpenAPI 3.1 pagination patterns.
- **Volume books:** API Design Patterns; Designing Web APIs; SQL Performance Explained.
- **Packet plan:** create `sources/excerpts/06-versioning-pagination-filtering.md` with excerpts and book locators.

## 12. Changelog

- 2026-12-17: created (outline).
- 2026-12-22: detailed chapter-specific outline added (plan only, no verified claims).
- 2026-12-23: migrated outline to Java 27 / Spring Boot 4.2.1 latest-only coverage.
