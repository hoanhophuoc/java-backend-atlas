---
id: packet.07.owasp-backend-checklist
chapter: 07.owasp-backend-checklist
created: 2026-12-23
updated: 2026-12-23
versions: { java: "27", spring_framework: "7.1.1", spring_boot: "4.2.1", spring_security: "7.2.1", owasp_top10: "2025", owasp_asvs: "5.0.0" }
status: complete
---

# Research Packet: OWASP Backend Security Checklist

## Official excerpts (accessed 2026-12-23)

- OWASP Top 10:2025 — https://owasp.org/Top10/2025/ and https://top10.owasp.org/2025/0x00_2025-Introduction/
  - 2025 categories: A01 Broken Access Control, A02 Security Misconfiguration, A03 Software Supply Chain Failures, A04 Cryptographic Failures, A05 Injection, A06 Insecure Design, A07 Authentication Failures, A08 Software or Data Integrity Failures, A09 Security Logging & Alerting Failures, A10 Mishandling of Exceptional Conditions.
  - 2025 changes: SSRF is in A01 Broken Access Control; A03 Software Supply Chain Failures and A10 Mishandling of Exceptional Conditions are new categories; names reflect the current edition.
- OWASP ASVS 5.0.0 — https://asvs.owasp.org/ and https://github.com/OWASP/ASVS
  - ASVS 5.0.0 is the stable release, published 30 May 2025; requirements use `<chapter>.<section>.<requirement>` identifiers and chapters include Encoding and Sanitization; the standard is a verification resource rather than only an awareness list.
- OWASP Input Validation Cheat Sheet — https://cheatsheetseries.owasp.org/cheatsheets/Input_Validation_Cheat_Sheet.html
  - Validate input on a trusted system using allowlists, canonicalize and decode before validation, validate length/range/type/syntax, and use positive validation; output encoding is context-specific and server-side validation is mandatory.
- OWASP SSRF Prevention Cheat Sheet — https://cheatsheetseries.owasp.org/cheatsheets/Server_Side_Request_Forgery_Prevention_Cheat_Sheet.html
  - Prefer allowlists of identified and trusted applications with exact normalized host comparison; do not accept complete URLs when avoidable; build requests from validated inputs; disable redirect following; restrict protocols to needed ones (for example HTTP/HTTPS). Deny-lists are bypass-prone and a last resort; block loopback, RFC1918 private, link-local, metadata (`169.254.169.254`, `fd00:ec2::254`), IPv6 ULA/link-local, and multicast ranges.
- OWASP Authorization Cheat Sheet — https://cheatsheetseries.owasp.org/cheatsheets/Authorization_Cheat_Sheet.html
  - Deny by default; enforce least privilege; validate permission on every request for the specific object; test authorization rules.
- OWASP Logging Cheat Sheet — https://cheatsheetseries.owasp.org/cheatsheets/Logging_Cheat_Sheet.html
  - Log security-relevant events with consistent formats, protect logs from injection, and do not log secrets or unnecessary sensitive data.
- Spring Security 7.2 Security HTTP Response Headers — https://docs.spring.io/spring-security/reference/servlet/exploits/headers.html
  - Defaults: Cache-Control no-store/no-cache, Pragma no-cache, X-Content-Type-Options nosniff, X-Frame-Options DENY, X-XSS-Protection 0, HSTS on HTTPS; CSP and Referrer-Policy are configured explicitly (`contentSecurityPolicy`, `referrerPolicy`).
- Spring Security 7.2 CORS — https://docs.spring.io/spring-security/reference/servlet/integrations/cors.html
  - Provide a `CorsConfigurationSource` bean and enable `.cors(withDefaults())`; Spring Security integrates CORS first and uses MVC CORS configuration when no source is provided.
- Spring Boot 4.2 Actuator Endpoints — https://docs.spring.io/spring-boot/4.2/reference/actuator/endpoints.html
  - Endpoints are exposed selectively (`management.endpoints.web.exposure.include`); health/info are common defaults. Exposing env, configprops, heapdump, beans, or mappings increases disclosure risk.
- Spring Framework 7.1 ProblemDetail — https://docs.spring.io/spring-framework/reference/7.1/web/webmvc/mvc-ann-rest-exceptions.html
  - Problem responses should avoid internal exception messages, stack traces, SQL, and secrets; Framework 7.1 supports `ProblemDetailsConfigurer.renderUnhandledExceptions(true)` and Boot `spring.mvc.problemdetails.enabled`.
- Spring Data/JDBC parameterization — Spring Framework 7.1 JdbcClient — https://docs.spring.io/spring-framework/reference/7.1/data-access/jdbc/core.html
  - `JdbcClient` uses named parameters (`param("name", value)`) and prepared statements for query values; SQL text must not be built from untrusted input.

## Lab evidence (`code/java-security/`, 2026-12-23)

- `OwaspChecklistTest` (7 tests): API headers include nosniff, DENY frame options, no-store cache, Pragma, X-XSS-Protection 0; browser response adds CSP `default-src 'self'` and `Referrer-Policy: same-origin`; CORS allows configured origin and rejects unapproved origin; SSRF validator allows only HTTPS allowlisted hosts and rejects http/metadata/IP/suffix/userinfo/file URLs; parameterized `JdbcClient` query returns no rows for SQL injection payload and keeps table intact; blank title produces safe 400 validation ProblemDetail; generic 500 hides `secret internal detail`; `/actuator/health` is open and `/actuator/env` returns 404 (not exposed).
- `SecurityConfig` exposes only `health,info`; `ApiExceptionHandler` returns safe ProblemDetail and rethrows `AccessDeniedException` so Spring Security emits 403; `SqlBookRepository` uses `JdbcClient.sql(...).param(...)`.
