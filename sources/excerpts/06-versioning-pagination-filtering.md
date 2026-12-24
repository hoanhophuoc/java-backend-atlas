---
id: packet.06.versioning-pagination-filtering
chapter: 06.versioning-pagination-filtering
created: 2026-12-23
updated: 2026-12-23
versions: { java: "27", spring_framework: "7.1.1", spring_boot: "4.2.1" }
status: complete
---

# Research Packet: Versioning, Pagination, and Filtering

## Official excerpts (accessed 2026-12-23)

- Spring Framework 7.1 API Versioning — https://docs.spring.io/spring-framework/reference/7.1/web/webmvc-versioning.html
  - Spring MVC supports API versioning through an `ApiVersionStrategy` that resolves versions via `ApiVersionResolver`, parses raw values into `Comparable<?>` with `ApiVersionParser`, validates request versions, and sends deprecation hints.
  - Built-in resolvers support a request header, query parameter, media type parameter, or URL path segment; custom `ApiVersionResolver` is supported.
  - `SemanticApiVersionParser` parses major/minor/patch integers; missing minor/patch default to 0.
  - Unsupported versions raise `InvalidApiVersionException` -> 400. By default a version is required when API versioning is enabled, and missing versions raise `MissingApiVersionException` -> 400; version can be optional or given a default.
  - `StandardApiVersionDeprecationHandler` sends `Deprecation`, `Sunset`, and `Link` headers based on RFC 9745 and RFC 8594.
- Spring Framework 7.1 API Version MVC Config — https://docs.spring.io/spring-framework/reference/7.1/web/webmvc/mvc-config/api-version.html
  - `WebMvcConfigurer.configureApiVersioning(ApiVersionConfigurer configurer)`; example `configurer.useRequestHeader("API-Version")`. Supported versions are detected from controller mappings by default; unsupported request version -> `InvalidApiVersionException` (400). `configureVersion(String)` on `StandardApiVersionDeprecationHandler` configures deprecated versions.
- Spring Framework 7.1 Request Mapping — https://docs.spring.io/spring-framework/reference/7.1/web/webmvc/mvc-controller/ann-requestmapping.html
  - `@RequestMapping` `version` attribute supports fixed version (`"1.2"`), baseline version (`"1.2+"`), and no value (matches any version but has lowest priority). `NotAcceptableApiVersionException` results in a 400 response. Unversioned methods support clients created before a versioned alternative and are superseded by versioned mappings.
- Spring Framework 7.1.1 Javadoc — StandardApiVersionDeprecationHandler / ApiVersionConfigurer / VersionSpec
  - `configureVersion(String)` returns `VersionSpec` with `setDeprecationDate(ZonedDateTime)`, `setDeprecationLink(URI)`, `setSunsetDate(ZonedDateTime)`, `setSunsetLink(URI)`, `setRequestPredicate(...)`.
  - `ApiVersionConfigurer` methods include `useRequestHeader`, `useQueryParam`, `usePathSegment`, `useMediaTypeParameter`, `useVersionResolver`, `addSupportedVersions`, `detectSupportedVersions`, `setVersionRequired`, `setDefaultVersion`, `setVersionParser`, `setDeprecationHandler`, `setSupportedVersionPredicate`.
- Spring Boot 4.2 Application Properties — https://docs.spring.io/spring-boot/4.2/appendix/application-properties/index.html
  - `spring.mvc.apiversion.default`, `.detect-supported`, `.required`, `.supported`, `.use.header`, `.use.media-type-parameter.*`, `.use.path-segment`.
- Spring Boot 4.2 Servlet Web Applications — https://docs.spring.io/spring-boot/4.2/reference/web/servlet.html
  - Boot injects `ApiVersionDeprecationHandler` beans into the auto-configured Spring MVC configuration.
- RFC 9745 — https://www.rfc-editor.org/rfc/rfc9745.html and RFC 8594 — https://www.rfc-editor.org/rfc/rfc8594.html
  - RFC 9745 defines the `Deprecation` response header; RFC 8594 defines the `Sunset` response header.

## Lab evidence (`code/java-api-design/`, 2026-12-23)

- `WebConfig` configures `useRequestHeader("X-API-Version")` and a `StandardApiVersionDeprecationHandler` with deprecated version `1.0` (deprecation and sunset dates plus links).
- `BookApiController` maps `version = "1.0"` and `version = "1.1"` for `GET /api/books` and `GET /api/books/{id}`; v1.0 returns `BookV1` and v1.1 returns the full `BookResponse`/page.
- `VersioningPaginationTest` (5 tests):
  - v1.0 response excludes `isbn` and includes `Deprecation`, `Sunset`, and `Link` headers;
  - v1.1 returns full fields and ETag `"book-1-v1"`;
  - missing and unsupported versions return 400 `application/problem+json`;
  - cursor pagination over `genre=craft&sort=title&limit=1` returns `Clean Code` then `Software Engineering at Google` via `nextCursor`, then no next cursor;
  - allowlisted `sort=year` and `genre=architecture` return book-4, and `sort=isbn` returns `invalid-query` 400.
- `BookCatalog.page` rejects unsupported sort fields and unknown/invalid cursors with `InvalidQueryException`; sort comparator always includes `Book::id` tiebreaker.

## Open questions

- None blocking. Query-plan/index evidence for relational filters is covered in volume 04; the lab uses an in-memory catalogue to focus on contract behavior.
