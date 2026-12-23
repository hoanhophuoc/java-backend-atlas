---
id: 07.owasp-backend-checklist
title: OWASP Backend Security Checklist
part: 07-security
chapter: 4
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
- security
- owasp
---

# OWASP Backend Security Checklist

> **Status:** outline — structure only, no verified claims yet.
> Author this chapter via `meta/authoring-protocol.md` (research packet → draft → independent verification).

## 1. Why it matters / mental model

- **Why it matters:** most backend breaches exploit a small set of recurring mistakes; a concrete checklist mapped to tests and controls catches them before release.
- **Mental model:** map each OWASP risk/ASVS requirement to a control (auth, input validation, output encoding, least privilege, secrets, logging, dependency, rate limiting) and a verification test.
- **Learning outcomes:** apply OWASP backend checklist; identify injection/IDOR/SSRF/config risks in Spring; implement defenses; verify with tests and review.
- **Prerequisites / artifact:** chapters 01–03 security, API/DB basics; lab with an intentionally vulnerable controller and a hardened version + security tests.

## 2. How it works (deep dive)

- Access control: authentication coverage, IDOR/object ownership, forced browsing, tenant isolation, admin paths, HTTP method restrictions.
- Input/output: validation, parameterized SQL/JPQL, OS command/template/log injection, XSS/JSON output, file upload/path traversal, deserialization (Jackson/Java), SSRF/URL allowlists.
- Authentication/session: password storage, MFA/step-up, session fixation/expiry, cookie flags, CSRF, JWT pitfalls, brute-force/rate limiting/account lockout.
- Configuration/transport: security headers, CORS, TLS, actuator exposure, error/ProblemDetail leakage, debug endpoints, default credentials, dependency/container config.
- Secrets/keys/logging: no secrets in code/logs, masking, log injection/PII retention, key rotation, KMS/vault usage.
- Business logic/abuse: race conditions/TOCTOU, price/quantity tampering, idempotency abuse, pagination/export limits, rate/quota controls.
- Supply chain: dependency vulnerabilities/licenses, SBOM, build integrity, image scanning.
- Mapping to OWASP ASVS/Cheat Sheets and automated/manual verification tests.

## 3. Modern usage (java 27 / spring-boot 4.2.1)

- **Version-pinned setup:** Boot 4.2.1, Spring Security 7.2.1, Spring MVC validation/ProblemDetail, Spring Data JPA; OWASP ASVS/Cheat Sheets current version (verify).
- **Guided labs:** vulnerable vs hardened endpoint; add ownership check, validation, parameterized query, SSRF allowlist, safe ProblemDetail; tests for each fix; dependency scan demo.
- **Best practices:** threat-informed checklist; secure defaults; test controls not just code; review config/actuator/CORS; keep dependencies patched; log security events safely.
- **Code module (planned):** `code/java-owasp-checklist/` — not written.

## 4. Latest capabilities in the pinned version (current APIs only)

- OWASP Top 10 controls mapped to Spring Security 7.2.1 and Spring Boot 4.2.1.
- Current headers, CSRF, CORS, session, and secret-handling practices.

## 5. Alternatives and trade-offs

- **Checklist vs threat modeling:** checklist covers known classes; threat modeling finds system-specific abuse; use both.
- **Library defense vs custom code:** use framework/filter/validators instead of hand-rolled parsers/encoders.
- **WAF vs application controls:** WAF adds detection but doesn't fix logic/auth flaws; defense in depth.
- **Strict validation vs flexibility:** strict schemas/allowlists reduce attack surface but may require versioning; document exceptions.
- **When to engage security review:** auth/payment/upload/PII features and public endpoints; don't wait for release.

## 6. Decision guide

| Situation | Prefer | Avoid / note |
|---|---|---|
| User accesses resource by ID | Ownership/tenant query + authz check | Trusting ID from URL |
| SQL/JPQL query | Parameters/bind values | String concatenation |
| Server fetches external URL | Allowlist/scheme/host validation + timeouts | Unvalidated user URL (SSRF) |
| Error response | Safe ProblemDetail + correlation ID | Stack traces/SQL/secret values |
| Actuator/admin endpoints | Explicit auth + network restriction/exposure control | Public debug/heapdump/env endpoints |

## 7. Production checklist

- [ ] ASVS/OWASP checklist mapped to owners/tests/evidence.
- [ ] Authn/authz/IDOR/CSRF/CORS/headers/rate limits verified.
- [ ] Input validation, output encoding, SSRF/file/deserialization controls tested.
- [ ] Secrets/PII/logging/actuator exposure reviewed and monitored.
- [ ] Dependency/SBOM/image scans and patch process active.

## 8. Pitfalls

1. **Trusting client validation** — server must revalidate and authorize every request.
2. **Exposing actuator/env/heapdump** — leaks config/secrets; restrict/monitor.
3. **Logging secrets/tokens/PII** — log injection and compliance risk; mask/sanitize.
4. **Deserialization gadget risk** — unsafe polymorphic JSON/Java serialization; restrict types/avoid native serialization.
5. **Rate limiting absent** — brute force/credential stuffing/abuse; add quotas and backoff.

## 9. Verified example

Path: `code/` — not written yet.

- **Planned lab:** vulnerable-vs-fixed security tests for IDOR, validation, SSRF allowlist, safe errors, actuator/auth config, plus checklist artifact and dependency scan report.
- **Evidence required at verification:** Gradle test output, security test assertions, scan output, and current OWASP citations.

## 10. Self-check

1. How do you prevent IDOR in a Spring service?
2. Which inputs need server-side validation, and where does parameterization apply?
3. How do you defend against SSRF?
4. Which actuator/log/config exposures are most dangerous?

## 11. Sources

- **Target official sources:** OWASP Top 10/ASVS/Cheat Sheets, Spring Security 7.2 docs, Spring Boot 4.2.1 actuator/security docs, RFC/security references as needed.
- **Volume books:** API Security in Action; Spring Security in Action 2e; Designing Secure Software; Alice and Bob.
- **Packet plan:** create `sources/excerpts/07-owasp-backend-checklist.md` with official excerpts and book locators.

## 12. Changelog

- 2026-12-17: created (outline).
- 2026-12-22: detailed chapter-specific outline added (plan only, no verified claims).
- 2026-12-23: migrated outline to Java 27 / Spring Boot 4.2.1 latest-only coverage.
