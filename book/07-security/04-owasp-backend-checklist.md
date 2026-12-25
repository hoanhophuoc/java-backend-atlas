---
id: 07.owasp-backend-checklist
title: OWASP Backend Security Checklist
part: 07-security
chapter: 4
level: middle
status: verified
verified_at: "2026-12-23"
versions:
  java: "27"
  spring-framework: "7.1.1"
  spring-boot: "4.2.1"
  spring-security: "7.2.1"
  owasp-top10: "2025"
  owasp-asvs: "5.0.0"
sources:
  - id: owasp-top10-2025
    type: official
    locator: "OWASP Top 10:2025"
    url: "https://owasp.org/Top10/2025/"
  - id: owasp-top10-portal
    type: official
    locator: "OWASP Top 10 Portal"
    url: "https://top10.owasp.org/"
  - id: owasp-asvs
    type: official
    locator: "OWASP Application Security Verification Standard 5.0.0"
    url: "https://asvs.owasp.org/"
  - id: owasp-input-validation
    type: official
    locator: "OWASP Input Validation Cheat Sheet"
    url: "https://cheatsheetseries.owasp.org/cheatsheets/Input_Validation_Cheat_Sheet.html"
  - id: owasp-ssrf
    type: official
    locator: "OWASP Server Side Request Forgery Prevention Cheat Sheet"
    url: "https://cheatsheetseries.owasp.org/cheatsheets/Server_Side_Request_Forgery_Prevention_Cheat_Sheet.html"
  - id: owasp-authorization
    type: official
    locator: "OWASP Authorization Cheat Sheet"
    url: "https://cheatsheetseries.owasp.org/cheatsheets/Authorization_Cheat_Sheet.html"
  - id: owasp-logging
    type: official
    locator: "OWASP Logging Cheat Sheet"
    url: "https://cheatsheetseries.owasp.org/cheatsheets/Logging_Cheat_Sheet.html"
  - id: spring-security-headers
    type: official
    locator: "Spring Security 7.2: Security HTTP Response Headers"
    url: "https://docs.spring.io/spring-security/reference/servlet/exploits/headers.html"
  - id: spring-security-cors
    type: official
    locator: "Spring Security 7.2: CORS"
    url: "https://docs.spring.io/spring-security/reference/servlet/integrations/cors.html"
  - id: spring-mvc-rest-exceptions
    type: official
    locator: "Spring Framework 7.1: Exceptions in REST APIs"
    url: "https://docs.spring.io/spring-framework/reference/7.1/web/webmvc/mvc-ann-rest-exceptions.html"
  - id: spring-jdbc-client
    type: official
    locator: "Spring Framework 7.1: JDBC Core"
    url: "https://docs.spring.io/spring-framework/reference/7.1/data-access/jdbc/core.html"
  - id: boot-42-actuator-endpoints
    type: official
    locator: "Spring Boot 4.2 Reference: Actuator Endpoints"
    url: "https://docs.spring.io/spring-boot/4.2/reference/actuator/endpoints.html"
  - id: packet-07-owasp-backend-checklist
    type: internal
    locator: "sources/excerpts/07-owasp-backend-checklist.md"
prerequisites:
  - 02.web-mvc-and-rest
  - 03.jpa-hibernate-7-basics
related:
  - 07.cryptography-and-secrets
  - 07.threat-modeling
tags:
  - security
  - owasp
---

# OWASP Backend Security Checklist

> **TL;DR.** Use OWASP Top 10:2025 and ASVS 5.0.0 as current checklists: deny by default and enforce object authorization (A01), configure headers/CORS/actuator safely (A02), track dependencies and artifacts (A03), encrypt and hash correctly (A04), validate and parameterize (A05), threat-model before building (A06), authenticate with current protocols (A07), verify integrity (A08), log and alert without secrets (A09), and fail safely without leaking internals or crashing (A10). Exercise each control with a test.

## 1. Why it matters / mental model

A checklist turns general security principles into repeatable checks that work for a backend API. OWASP Top 10:2025 is the current awareness list; OWASP ASVS 5.0.0 is the stable verification standard with numbered requirements [Top 10:2025](https://owasp.org/Top10/2025/), [ASVS](https://asvs.owasp.org/). Use the Top 10 to prioritize and ASVS to verify depth. A control that is not tested regresses silently: headers disappear after a config change, CORS widens to `*`, actuator exposes `env`, or an error handler returns stack traces.

Mental model per request:

```text
request -> firewall/CORS -> authentication -> authorization -> input validation & canonicalization
        -> parameterized data access / safe outbound call -> business rule -> safe response/error
        -> security event log (no secrets) + metrics/alerts
```

## 2. How it works (deep dive)

**A01 Broken Access Control.** Server-side authorization must enforce least privilege and deny by default for every resource; SSRF is included in A01 in the 2025 edition [Top 10:2025](https://owasp.org/Top10/2025/). Apply request, method, and object/tenant checks (chapter 03). SSRF prevention uses allowlists of trusted hosts, normalized exact matching, validated inputs, disabled redirects, and limited schemes; block loopback, private RFC1918, link-local, metadata (`169.254.169.254`, `fd00:ec2::254`), IPv6 ULA/link-local, and multicast [SSRF Prevention](https://cheatsheetseries.owasp.org/cheatsheets/Server_Side_Request_Forgery_Prevention_Cheat_Sheet.html). Resolve DNS and check all resolved addresses before connecting; avoid deny-lists as the primary control.

**A02 Security Misconfiguration.** Keep debug features off, disable unwanted HTTP methods, expose only needed actuator endpoints, configure TLS/HSTS, set secure headers, and restrict CORS. Spring Security defaults cover cache, content type, frame options, and XSS headers; configure CSP and `Referrer-Policy` explicitly [Headers](https://docs.spring.io/spring-security/reference/servlet/exploits/headers.html). Enable CORS only for known origins/methods/headers via `CorsConfigurationSource` [CORS](https://docs.spring.io/spring-security/reference/servlet/integrations/cors.html). Boot exposes endpoints selectively with `management.endpoints.web.exposure.include`; avoid exposing `env`, `configprops`, `heapdump`, `beans`, or `mappings` publicly [Actuator Endpoints](https://docs.spring.io/spring-boot/4.2/reference/actuator/endpoints.html).

**A03 Software Supply Chain Failures.** Build from locked, reviewed dependencies; pin or manage versions in the BOM, generate an SBOM, scan for known vulnerabilities, verify checksums/signatures of downloaded artifacts and container images, and protect CI credentials. Keep Spring Boot 4.2.1's managed Spring Security 7.2.1 (and update the BOM deliberately) instead of declaring mismatched versions. Review transitive dependency changes and build plugins.

**A04 Cryptographic Failures.** Use TLS for transport, secure password hashing, authenticated encryption with unique nonces, and a KMS/secret manager for keys (chapter 05). Never store plaintext secrets in the repository or configuration; access secrets at runtime with least privilege and rotate them [Secrets Management](https://cheatsheetseries.owasp.org/cheatsheets/Secrets_Management_Cheat_Sheet.html).

**A05 Injection.** Use parameterized SQL via `JdbcClient` or a repository/mapper; never concatenate untrusted values into SQL [JDBC Core](https://docs.spring.io/spring-framework/reference/7.1/data-access/jdbc/core.html). Validate input with allowlists, type/length/range checks, canonicalize/decode before validation, and use context-specific output encoding [Input Validation](https://cheatsheetseries.owasp.org/cheatsheets/Input_Validation_Cheat_Sheet.html). Validate headers used in redirects, logs, and external calls too.

**A06 Insecure Design.** Perform threat modeling (chapter 06), define business rules (limits, rate limits, approval steps, transaction boundaries), and add abuse-case tests; secure design patterns and reference architectures belong in the design phase [Top 10:2025](https://owasp.org/Top10/2025/).

**A07 Authentication Failures.** Use current protocols: OIDC Authorization Code + PKCE for users, short-lived tokens/secure sessions, strong password hashing, MFA where required, rate limiting/lockout on login, session rotation, and secure cookie attributes (chapter 02). Avoid user enumeration and keep error responses generic.

**A08 Software or Data Integrity Failures.** Verify integrity of artifacts, deserialization payloads, and external data; do not deserialize untrusted native Java serialization, keep JSON binding restricted, validate signed webhooks, and use JWS/JWE where integrity or confidentiality is needed. Verify dependency signatures/checksums in CI.

**A09 Security Logging & Alerting Failures.** Log authentication failures, authorization denials, admin changes, validation failures, and server errors with consistent structure, request correlation, and protection against log injection; never log passwords, tokens, keys, or sensitive personal data [Logging](https://cheatsheetseries.owasp.org/cheatsheets/Logging_Cheat_Sheet.html). Alert on patterns (repeated 401/403, spikes in 5xx) and monitor log pipeline health. A log without alerting is incomplete.

**A10 Mishandling of Exceptional Conditions.** Fail closed, handle nulls/bounds/timeouts, close resources, avoid leaking exception internals, and return safe `ProblemDetail` responses. Spring Framework 7.1 supports `ProblemDetailsConfigurer.renderUnhandledExceptions(true)` and Boot `spring.mvc.problemdetails.enabled`; safe handlers must not hide security exceptions [REST Exceptions](https://docs.spring.io/spring-framework/reference/7.1/web/webmvc/mvc-ann-rest-exceptions.html). Ensure 401/403 stay 401/403 and unexpected exceptions become a generic 500 with a correlation ID.

**ASVS 5.0.0.** ASVS 5.0.0 was published 30 May 2025 and uses `<chapter>.<section>.<requirement>` identifiers; chapters cover areas such as authentication, session management, access control, input/output validation, cryptography, configuration, data protection, and logging [ASVS](https://asvs.owasp.org/). Select an assurance level appropriate to the system, record applicable requirements, and link each to a test or review artifact.

**What to test.** For each endpoint: unauthenticated, wrong role/scope, cross-tenant, invalid/oversized input, SQL/HTML payload storage and rendering, forbidden methods, CORS preflight from allowed/blocked origins, headers on success/error, actuator exposure, and exception paths. Keep secrets out of test reports.

## 3. Modern usage (Java 27 / Spring Boot 4.2.1 / Spring Security 7.2.1)

Security headers, CORS, and actuator exposure:

```java
http.headers(headers -> headers
        .contentSecurityPolicy(csp -> csp.policyDirectives("default-src 'self'"))
        .referrerPolicy(referrer -> referrer.policy(SAME_ORIGIN))
        .frameOptions(frame -> frame.deny()));

@Bean
CorsConfigurationSource corsConfigurationSource() {
    CorsConfiguration config = new CorsConfiguration();
    config.setAllowedOrigins(List.of("https://app.example.test"));
    config.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE"));
    config.setAllowedHeaders(List.of("Authorization", "Content-Type"));
    UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
    source.registerCorsConfiguration("/api/**", config);
    return source;
}
```

```properties
management.endpoints.web.exposure.include=health,info
```

SSRF allowlist validation:

```java
public URI validate(String raw) {
    URI uri = URI.create(raw);
    if (!"https".equalsIgnoreCase(uri.getScheme()) || uri.getHost() == null
            || uri.getRawUserInfo() != null
            || uri.getHost().endsWith(".internal.example.test") == false) {
        throw new IllegalArgumentException("Host is not allowed");
    }
    // Resolve DNS and reject loopback/private/link-local/metadata addresses before connecting.
    return uri;
}
```

In production, resolve the host and check every returned IP against blocked ranges, disable redirects in the HTTP client, and connect to the validated resolved address (or use an egress proxy) to close DNS-rebinding gaps.

Parameterized JDBC:

```java
jdbcClient.sql("SELECT id, title, owner, tenant FROM security_books WHERE tenant = :tenant AND title = :title")
        .param("tenant", tenant)
        .param("title", title)
        .query(Book.class)
        .list();
```

Safe ProblemDetail handler:

```java
@ExceptionHandler(RuntimeException.class)
ProblemDetail handleUnexpected(RuntimeException ex) {
    if (ex instanceof org.springframework.security.access.AccessDeniedException denied) {
        throw denied; // let Spring Security return 403
    }
    log.error("Unexpected failure", ex); // server logs; response hides details
    return ProblemDetail.forStatusAndDetail(HttpStatus.INTERNAL_SERVER_ERROR, "Unexpected error");
}
```

Add `@ExceptionHandler` methods for validation (`MethodArgumentNotValidException`, `HandlerMethodValidationException`) returning 400 with field-level safe details, and for missing resources (`NoResourceFoundException`, domain not-found) returning 404.

## 4. Latest capabilities in the pinned version (current APIs only)

- OWASP Top 10:2025 categories with SSRF under A01, A03 Software Supply Chain Failures, and A10 Mishandling of Exceptional Conditions [Top 10:2025](https://owasp.org/Top10/2025/).
- ASVS 5.0.0 stable with chapter/requirement identifiers [ASVS](https://asvs.owasp.org/).
- Spring Framework 7.1 `ProblemDetailsConfigurer` and Boot problem details support for safe default errors [REST Exceptions](https://docs.spring.io/spring-framework/reference/7.1/web/webmvc/mvc-ann-rest-exceptions.html).
- Spring Security 7.2 explicit CSP/referrer configuration and CORS integration [Headers](https://docs.spring.io/spring-security/reference/servlet/exploits/headers.html), [CORS](https://docs.spring.io/spring-security/reference/servlet/integrations/cors.html).
- Spring Framework 7.1 `JdbcClient` named parameters for parameterized SQL [JDBC Core](https://docs.spring.io/spring-framework/reference/7.1/data-access/jdbc/core.html).

## 5. Alternatives and trade-offs

- **Top 10 vs ASVS:** Top 10 is a prioritized awareness list; ASVS is a verification catalog. Use Top 10 for planning and ASVS for evidence.
- **Deny-list vs allowlist for SSRF/input:** allowlists are verifiable and safer; deny-lists reduce friction but are bypass-prone. Use allowlists for outbound hosts and input formats.
- **Global catch-all advice vs typed handlers:** typed handlers give correct 4xx responses; catch-all protects against leaks but must rethrow security exceptions and hide internals.
- **Exposing actuator over the app port vs management port:** separate management port/network reduces exposure but adds operations; exposure inclusion should still be minimal.
- **Manual dependency updates vs automated scanning:** scanning catches known CVEs, but verify/upgrade deliberately with tests; BOM alignment prevents version drift.
- **Central gateway security vs app security:** gateways help with edge controls, but apps must still enforce authorization and input validation (defense in depth).

## 6. Decision guide

| Risk | Primary control | Verify with |
|---|---|---|
| A01 Access control / SSRF | Deny-by-default rules, object/tenant checks, host allowlist + IP blocks | 401/403/404 tests, SSRF validator tests |
| A02 Misconfiguration | Headers/CSP, CORS allowlist, minimal actuator exposure | Header/CORS/actuator HTTP tests |
| A03 Supply chain | BOM-managed versions, lockfiles, SBOM, artifact verification | CI dependency/artifact checks |
| A04 Crypto | Argon2id/bcrypt/PBKDF2, AES-GCM, KMS/secrets | Crypto and rotation tests |
| A05 Injection | Parameterized SQL, allowlist validation, output encoding | SQLi payload tests, validation tests |
| A06 Insecure design | Threat model, limits, abuse cases | Threat-model review/tests |
| A07 Authentication | OIDC/PKCE, session/JWT rules, rate limits | Token/session negative tests |
| A08 Integrity | Signed/hashed artifacts, safe deserialization, JWS | Integrity/verification tests |
| A09 Logging | Structured security events, redaction, alerts | Log review/alert tests |
| A10 Exceptional conditions | Typed handlers, safe 500, fail closed | Error-path tests |

## 7. Production checklist

- [ ] Every endpoint has explicit access rules and tenant/object enforcement.
- [ ] Outbound HTTP uses allowlisted hosts, IP checks, redirects disabled, and timeouts.
- [ ] Headers include CSP/referrer policy and CORS allows only known origins.
- [ ] Actuator exposes only health/info (or none) and is access-controlled.
- [ ] SQL is parameterized; validation uses allowlists and bounded sizes.
- [ ] Errors return safe RFC 9457 ProblemDetail and security exceptions keep 401/403.
- [ ] Security events are logged without secrets and have alerts; dependencies/artifacts are scanned and verified.

## 8. Pitfalls

1. **Catch-all error handler returning 500 for access denied:** turns 403 into 500 and may leak; rethrow Spring Security exceptions.
2. **Trusting a URL hostname without checking resolved IPs:** DNS can resolve to metadata/private addresses; validate resolved addresses and disable redirects.
3. **CORS `*` with credentials:** exposes authenticated APIs; use explicit origins.
4. **Actuator `include=*`:** exposes environment/config/heap data; include only required endpoints.
5. **Logging request bodies/headers:** leaks passwords/tokens; redact or avoid logging them.
6. **Treating ASVS as a one-time checklist:** requirements drift; record evidence and re-verify on changes.

## 9. Verified example

`code/java-security/` tests OWASP controls with Spring Boot 4.2.1 / Spring Security 7.2.1.

- `OwaspChecklistTest` (7 tests):
  - `apiResponsesHaveSecurityHeaders`: `/api/public/ping` has `Cache-Control` with `no-store`, `Pragma: no-cache`, `X-Content-Type-Options: nosniff`, `X-Frame-Options: DENY`, `X-XSS-Protection: 0`.
  - `browserResponsesAddCspAndReferrerPolicy`: browser response has `Content-Security-Policy: default-src 'self'` and `Referrer-Policy: same-origin`.
  - `corsAllowsConfiguredOriginAndRejectsOthers`: preflight/response from `https://app.example.test` includes `Access-Control-Allow-Origin`; `https://evil.example.test` does not; cross-origin POST from evil origin returns 403.
  - `ssrfValidatorOnlyAllowsHttpsAllowlistedHosts`: `https://files.example.test/report` accepted; `http`, `169.254.169.254`, `localhost`, `file:`, `evil-files.example.test`, and `user@files.example.test` rejected.
  - `parameterizedQueryNeutralizesSqlInjection`: title `"x' OR '1'='1"` returns no rows and the table still has four seeded books.
  - `validationErrorUsesSafeProblemDetail`: blank title returns 400 ProblemDetail with status 400 and title `Validation failed`, no stack trace.
  - `genericErrorHidesInternalDetails`: `/api/boom` returns 500 with detail `Unexpected error`, no `secret internal detail`, while `/actuator/health` is 200 and `/actuator/env` is 404.
- `SecurityConfig` sets headers and CORS; `UrlSafetyValidator` enforces HTTPS + exact/suffix host allowlist rules; `ApiExceptionHandler` returns safe errors.

Run:

```bash
cd code/java-security
./gradlew --no-daemon test build
```

The module passes 38 tests.

## 10. Self-check

1. What are the OWASP Top 10:2025 changes compared with the previous edition?
2. How does SSRF prevention work beyond hostname allowlisting?
3. How do you keep 401/403 status codes with a global exception handler?
4. Which headers and actuator settings need explicit production review?
5. How does ASVS 5.0.0 complement the Top 10?

## 11. Sources

| # | Source | Type | Used for | Verified |
|---|---|---|---|---|
| 1 | [OWASP Top 10:2025](https://owasp.org/Top10/2025/) and [Top 10 Portal](https://top10.owasp.org/) | official | 2025 categories, SSRF in A01, A03/A10 additions | 2026-12-23 |
| 2 | [OWASP ASVS 5.0.0](https://asvs.owasp.org/) | official | Stable standard, requirement identifiers, verification | 2026-12-23 |
| 3 | [Authorization](https://cheatsheetseries.owasp.org/cheatsheets/Authorization_Cheat_Sheet.html), [Input Validation](https://cheatsheetseries.owasp.org/cheatsheets/Input_Validation_Cheat_Sheet.html), [SSRF Prevention](https://cheatsheetseries.owasp.org/cheatsheets/Server_Side_Request_Forgery_Prevention_Cheat_Sheet.html), [Logging](https://cheatsheetseries.owasp.org/cheatsheets/Logging_Cheat_Sheet.html), [Secrets Management](https://cheatsheetseries.owasp.org/cheatsheets/Secrets_Management_Cheat_Sheet.html) | official | Control specifics | 2026-12-23 |
| 4 | [Spring Security 7.2 Headers](https://docs.spring.io/spring-security/reference/servlet/exploits/headers.html) and [CORS](https://docs.spring.io/spring-security/reference/servlet/integrations/cors.html) | official | Default headers, CSP/referrer, CORS source | 2026-12-23 |
| 5 | [Spring Framework 7.1 REST Exceptions](https://docs.spring.io/spring-framework/reference/7.1/web/webmvc/mvc-ann-rest-exceptions.html) and [JDBC Core](https://docs.spring.io/spring-framework/reference/7.1/data-access/jdbc/core.html) | official | ProblemDetail, `JdbcClient` parameterization | 2026-12-23 |
| 6 | [Spring Boot 4.2 Actuator Endpoints](https://docs.spring.io/spring-boot/4.2/reference/actuator/endpoints.html) | official | Endpoint exposure | 2026-12-23 |
| 7 | `sources/excerpts/07-owasp-backend-checklist.md` | internal | Packet excerpts and lab evidence | 2026-12-23 |

## 12. Changelog

- 2026-12-17: created (outline).
- 2026-12-22: detailed outline added.
- 2026-12-23: migrated outline to Java 27 / Spring Boot 4.2.1 latest-only coverage.
- 2026-12-23: authored and verified with OWASP Top 10:2025 / ASVS 5.0.0, lab (`code/java-security/`), and verification record.
