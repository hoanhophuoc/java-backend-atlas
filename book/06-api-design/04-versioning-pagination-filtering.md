---
id: 06.versioning-pagination-filtering
title: Versioning, Pagination, and Filtering
part: 06-api-design
chapter: 4
level: senior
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
---

# Versioning, Pagination, and Filtering

> **Status:** outline — structure only, no verified claims yet.
> Author this chapter via `meta/authoring-protocol.md` (research packet → draft → independent verification).

## 1. Why it matters / mental model

- **Why it matters:** APIs evolve; without versioning, bounded pagination, and safe filtering, changes break clients and queries overload the database.
- **Mental model:** compatibility policy + version negotiation + query contract; every list request must be bounded, indexed, stable-ordered, and documented.
- **Learning outcomes:** choose versioning strategy; use Framework 7 API versioning; design cursor/offset pagination and filter/sort grammar; bound queries/indexes; deprecate safely.
- **Prerequisites / artifact:** REST principles, MVC, SQL/index basics; lab with versioned endpoints, cursor pagination, and filter validation.

## 2. How it works (deep dive)

- Compatibility/breaking change taxonomy: additive vs semantic breaks, deprecation policy, client migration, documentation/changelog.
- Versioning strategies: URI path, header, query parameter, media-type parameter; pros/cons/cache/proxy/tooling behavior.
- Framework 7 MVC API versioning: `@RequestMapping(version=...)`, fixed/baseline/no-value priority, `ApiVersionStrategy`/resolver/parser, supported/required/default validation, 400 exceptions (`InvalidApiVersionException`, `MissingApiVersionException`, `NotAcceptableApiVersionException`).
- Boot `spring.mvc.apiversion.*` properties and deprecation headers (`Deprecation`, `Sunset`, `Link` per RFC 9745/8594); deprecated version tests.
- Pagination: offset/limit, `Page` metadata vs cursor/keyset pagination, stable sort with unique tiebreaker, total counts cost, page size caps, invalid cursor handling.
- Filtering/sorting grammar: allowlisted fields/operators, range/date parsing, injection/DoS risks, index alignment, sort whitelist, combining filters with pagination.
- Large result/query design: projections/DTOs, count query optimization, streaming/export vs API page, links/next cursor.
- Testing/monitoring: contract tests per version, pagination boundary tests, query plan/count checks.

## 3. Modern usage (java 25 / spring-boot 4.2.1 / spring-framework 7.1.1)

- **Version-pinned setup:** Boot 4.2.1/Spring Framework 7.1.1, Java 25; `@RequestMapping(version=...)` + one resolver; cursor/offset endpoints; MockMvc tests.
- **Guided labs:** version v1/v2 with header or path resolver; unsupported/missing version 400 test; cursor pagination with stable sort; allowlisted filter mapping to indexed query; deprecation headers.
- **Best practices:** pick one version strategy; treat pagination/filter grammar as contract; cap page size; never expose arbitrary column sort; emit deprecation headers; test versions in CI.
- **Code module (planned):** `code/java-api-versioning-pagination/` — not written.

## 4. What changed, deprecated, or removed

- Framework 7.0 introduction and 7.1 API versioning details; Boot 4.2 `spring.mvc.apiversion.*` properties and deprecation handler hooks.
- Stricter MIME parsing in 7.1 affects media-type versioning/error handling.
- Deprecated versioning libraries/patterns superseded by Framework support; verify migration notes.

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
| Deprecating old version | `Deprecation`/`Sunset` headers + docs | Silent breaking removal |
| Expensive total count | Omit/cache total or provide approximate/next cursor | Count query dominating every page |

## 7. Production checklist

- [ ] Breaking-change/version/deprecation policy documented.
- [ ] Version resolver and unsupported/missing tests cover 400 behavior.
- [ ] Page size caps, cursor validation, stable sort, and timeout/bounds set.
- [ ] Filter/sort fields allowlisted and backed by indexes/plans.
- [ ] Deprecation headers and migration guide emitted for old versions.

## 8. Pitfalls

1. **Unbounded page size** — memory/DB overload; cap and validate.
2. **Offset pagination on live/changing data** — duplicates/skips; use stable cursor/tiebreaker.
3. **Arbitrary sort/column injection** — data leaks/DoS; map allowlisted fields to query paths.
4. **Confusing 400 vs 406 for version errors** — mapping mismatch vs media negotiation; follow documented exceptions/statuses.
5. **Versioning every additive change** — maintenance explosion; evolve compatibly and deprecate deliberately.

## 9. Verified example

Path: `code/` — not written yet.

- **Planned lab:** versioned controller with resolver + 400 tests; cursor pagination with stable sort; allowlisted filter/sort with query-count/index evidence; deprecation header test.
- **Evidence required at verification:** Gradle test output, MockMvc tests, query plan/limit evidence, and official versioning citations.

## 10. Self-check

1. Which API changes require a new version versus a compatible addition?
2. How do URI, header, query, and media-type versioning compare?
3. Why does cursor pagination need a stable unique sort?
4. How do you prevent filter/sort parameters from causing injection or slow queries?

## 11. Sources

- **Target official sources:** Spring Framework 7.1 API Versioning/Request Mapping reference, Framework 7.0/7.1 release notes, Boot 4.2 servlet/application properties, RFC 9745/RFC 8594, OpenAPI 3.1 pagination patterns.
- **Volume books:** API Design Patterns; Designing Web APIs; SQL Performance Explained.
- **Packet plan:** create `sources/excerpts/06-versioning-pagination-filtering.md` with excerpts and book locators.

## 12. Changelog

- 2026-12-17: created (outline).
- 2026-12-22: detailed chapter-specific outline added (plan only, no verified claims).
