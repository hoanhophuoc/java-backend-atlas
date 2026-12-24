# Session 2026-12-23 — API Design batch (Volume 06)

## Objective

Convert all 6 Volume 06 API Design chapters to latest-only `verified` with
official-source packets, a Java 27 / Spring Boot 4.2.1 lab, independent verifier,
verification records, bookkeeping, and a local commit.

## Completed

- Lab `code/java-api-design/` (Java 27, Spring Boot 4.2.1, Spring Framework 7.1.1):
  - Spring MVC, Bean Validation (Hibernate Validator 9.1.6.Final), springdoc-openapi
    3.3.1, NetworkNT JSON Schema Validator 3.0.9, Spring GraphQL 2.1.1 / GraphQL
    Java 26.2, Spring gRPC 1.1.2 / gRPC Java 1.84.1 / Protobuf 4.36.2, protobuf
    Gradle plugin 0.10.1.
  - 28 tests across `RestApiDesignTest` (4), `ProblemDetailTest` (5),
    `ValidationBoundaryTest` (4), `VersioningPaginationTest` (5),
    `OpenApiContractTest` (5), `GraphQlApiTest` (2), `GrpcCatalogTest` (3).
  - `./gradlew --no-daemon test build` passed.
- Packets: `sources/excerpts/06-rest-api-design-principles.md`,
  `06-problem-detail-rfc9457.md`, `06-validation-at-the-boundary.md`,
  `06-versioning-pagination-filtering.md`, `06-openapi-contract-first.md`,
  `06-graphql-grpc-alternatives.md`.
- Chapters verified (2026-12-23): `book/06-api-design/01`–`06`.
- Verification records: `meta/verifications/06-*.md`.
- Versions registry extended to 37 rows: added `openapi` 3.2.1,
  `springdoc-openapi` 3.3.1, `json-schema-validator` 3.0.9,
  `hibernate-validator` 9.1.6.Final, `spring-graphql` 2.1.1, `graphql-java` 26.2,
  `graphql-spec` 2026-09 (September 2026), `spring-grpc` 1.1.2,
  `grpc-java` 1.84.1, `protobuf` 4.36.2. Official sources catalog extended with
  22 API Design source entries (193 rows).
- Independent verification findings applied:
  - `201 Created` should include `Location` and `412` applies to failed
    `If-Match` preconditions (RFC 9110 wording).
  - Boot's order-0 handler is `ProblemDetailsExceptionHandler`; detail message
    code is `problemDetail.[FQCN][suffix]`; Problem responses can use other
    configured media types (XML) besides JSON.
  - `NotAcceptableApiVersionException` inherits from `InvalidApiVersionException`
    and maps to 400.
  - Hibernate Validator 9.1 compatibility table caveat noted (lab runs on Java 27
    through Boot 4.2.1 BOM; 9.2 is vendor-listed for Java 27).
  - `@ImportGrpcClients` is not a test-only annotation; it imports generated
    client stubs (used in the gRPC test). Lab-specific protobuf plugin setup
    framed as lab verification.
  - springdoc 3.3.1 supported for Boot 4.2.x, built on Boot 4.2.0.
- Bookkeeping: `book/index.md` (39 verified / 46 outline),
  `book/06-api-design/README.md`, `book/06-api-design/index.md`,
  `meta/coverage-matrix.md`, `meta/STATE.md`, `meta/sessions/NEXT-SESSION.md`.

## Gates observed

- `python3 scripts/verify_kb.py`: 85 chapters, 39 verified / 46 outline, 0 errors.
- `python3 scripts/verify_sources.py`: 37 version rows, 193 official sources valid.
- `python3 -m unittest discover -s tests -v`: 70 tests OK.
- `.venv/bin/zensical build`: OK.
- `cd code/java-api-design && ./gradlew --no-daemon test build`: 28 tests, 0 failures.
- `git diff --check`: OK.

## Notes

- GraphQL spec latest edition is September 2026 (published 2026-11-12), not
  September 2025.
- Global Spring MVC API versioning requires `X-API-Version` on MVC requests,
  including `/graphql`; the GraphQL lab test sends `X-API-Version: 1.1`.
- Boot 4.2 native gRPC starters plus Boot Gradle plugin proto configuration
  avoid duplicate `generateProtoTasks` grpc plugin declarations.
- Next batch: remaining 46 outlines, likely Volume 07 Security.
