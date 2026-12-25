---
chapter: 07.04-owasp-backend-checklist
verifier: independent researcher-web source check (fresh context)
date: 2026-12-23
result: pass
---

# Verification: OWASP Backend Security Checklist

## Claims checked

| # | Claim | Source | Match? |
|---|---|---|---|
| 1 | OWASP Top 10:2025 categories are A01 Broken Access Control, A02 Security Misconfiguration, A03 Software Supply Chain Failures, A04 Cryptographic Failures, A05 Injection, A06 Insecure Design, A07 Authentication Failures, A08 Software or Data Integrity Failures, A09 Security Logging & Alerting Failures, A10 Mishandling of Exceptional Conditions; SSRF is under A01. | OWASP Top 10:2025 introduction/list | yes |
| 2 | OWASP ASVS 5.0.0 stable was published 2025-05-30 and uses numbered requirements by chapter. | OWASP ASVS v5.0.0 release; asvs.owasp.org | yes |
| 3 | SSRF prevention prefers allowlists of trusted hosts, normalized exact matching, resolved-IP checks, disabled redirects, and limited schemes; blocks loopback/RFC1918/link-local/metadata/IPv6 ULA/multicast. | OWASP SSRF Prevention Cheat Sheet | yes |
| 4 | Input validation uses allowlists, canonicalization/decoding, type/length/range checks; parameterized SQL via JdbcClient named parameters. | OWASP Input Validation Cheat Sheet; Spring Framework 7.1 JDBC Core | yes |
| 5 | Spring Boot actuator endpoints are exposed selectively with management.endpoints.web.exposure.include; env/configprops/heapdump/beans/mappings increase disclosure. | Spring Boot 4.2 Actuator Endpoints | yes |
| 6 | Spring Framework 7.1 supports ProblemDetail and ProblemDetailsConfigurer.renderUnhandledExceptions(true); Boot problem details can be enabled by property. | Spring Framework 7.1 REST Exceptions | yes |
| 7 | Logging guidance: log security-relevant events, prevent log injection, avoid secrets/sensitive data; alerting is part of A09. | OWASP Logging Cheat Sheet; OWASP Top 10:2025 | yes |
| 8 | Lab OwaspChecklistTest verifies default/browser headers, CORS allow/deny, SSRF validator rejection cases, SQL injection parameterization, safe 400/500 ProblemDetail, health 200/env 404. | Local code/java-security/ test run | yes |

## Code and gates

- [x] Lab tests for this chapter pass on Java 27 / Spring Boot 4.2.1 (`code/java-security/`).
- [x] `./gradlew --no-daemon test build` in `code/java-security` — 38 tests, 0 failures.
- [x] All cited URLs returned HTTP 200 on 2026-12-23.
- [x] Repository gates run after bookkeeping update.

## Findings

Independent fresh-context verifier checked the claim list against public official sources and found no blocking errors. Corrections/caveats applied:
- `AuthorizationManager` "supersedes" the decision-manager/voter model (voters remain in an optional module); chapter wording uses "supersedes".
- Default headers include `Expires: 0`; chapter/packet include it.
- `NimbusJwtDecoder` trusts RS256 by default unless configured and default timestamp skew is 60 seconds; chapter 02 now states both.
- Spring's default delegating encoder is bcrypt and built-in Argon2 presets are below the OWASP 19 MiB minimum; chapter 05 now tells readers to configure Argon2id parameters explicitly (example constructor m=19456, t=2, p=1).
- OWASP recommends library-managed IV/nonce generation; chapter 05 says prefer it and generate a fresh 96-bit nonce when using JCA directly.
- JEP 527 hybrid TLS default is also backported to JDK 25; attributing the feature to Java 27 JEP 527 remains correct.

## Verdict

pass — chapter is authored from current-only evidence and marked `verified` with `verified_at: 2026-12-23`.
