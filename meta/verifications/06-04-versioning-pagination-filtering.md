---
chapter: 06.04-versioning-pagination-filtering
verifier: independent researcher-web source check (fresh context)
date: 2026-12-23
result: pass
---

# Verification: Versioning, Pagination, and Filtering

## Claims checked

| # | Claim | Source | Match? |
|---|---|---|---|
| 1 | Spring MVC 7.1 supports header/query/path-segment/media-type and custom version resolvers via ApiVersionConfigurer. | Spring Framework 7.1 API Versioning; API Version MVC Config | yes |
| 2 | @RequestMapping(version=...) fixed version, "1.2+" baseline, and no version lowest priority; highest version <= request version wins. | Spring Framework 7.1 Mapping Requests | yes |
| 3 | InvalidApiVersionException and MissingApiVersionException map to 400; NotAcceptableApiVersionException inherits from InvalidApiVersionException and also maps to 400. | Spring Framework 7.1 API Version MVC Config; NotAcceptableApiVersionException Javadoc | yes |
| 4 | StandardApiVersionDeprecationHandler.configureVersion("1.0") returns VersionSpec with setDeprecationDate/Link and setSunsetDate/Link; headers follow RFC 9745/8594. | Spring Framework 7.1 API Version MVC Config; handler Javadoc; RFC 9745; RFC 8594 | yes |
| 5 | Boot 4.2 binds spring.mvc.apiversion.* and injects ApiVersionDeprecationHandler beans. | Boot 4.2 Application Properties; Boot 4.2 Servlet | yes |
| 6 | Cursor pagination with allowlisted sort and unique tiebreaker prevents duplicates/skips; capped limit; GraphQL MVC test needs X-API-Version. | Lab VersioningPaginationTest; ValidationBoundaryTest; GraphQlApiTest | yes |

## Code and gates

- [x] Lab tests for this chapter pass on Java 27 / Spring Boot 4.2.1 (`code/java-api-design/`).
- [x] `./gradlew --no-daemon test build` in `code/java-api-design` — 28 tests, 0 failures.
- [x] Repository gates run after bookkeeping update.

## Findings

No blocking findings. Added explicit inheritance note for NotAcceptableApiVersionException; kept deprecation header dates as lab configuration examples. The independent verifier could not read local workspace files; claim lists and official URLs were supplied and checked against public official sources, and lab behavior was checked by the local test run.

## Verdict

pass — chapter is authored from current-only evidence and marked `verified` with `verified_at: 2026-12-23`.
