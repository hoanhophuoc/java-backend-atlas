---
chapter: 07.03-authorization-modeling
verifier: independent researcher-web source check (fresh context)
date: 2026-12-23
result: pass
---

# Verification: Authorization: Roles, Scopes, and ABAC

## Claims checked

| # | Claim | Source | Match? |
|---|---|---|---|
| 1 | OWASP authorization guidance: least privilege, deny by default, check every request for the specific object, test authorization, and RBAC/ABAC/ReBAC models (ABAC cites NIST SP 800-162). | OWASP Authorization Cheat Sheet | yes |
| 2 | Broken Access Control is A01 in OWASP Top 10:2025 and must be enforced server-side. | OWASP Top 10:2025 A01 Broken Access Control | yes |
| 3 | authorizeHttpRequests supports requestMatchers with hasRole/hasAuthority/access(AuthorizationManager); OAuth2AuthorizationManagers.hasScope checks scopes. | Spring Security 7.2 Authorize HTTP Requests | yes |
| 4 | @EnableMethodSecurity enables pre/post annotations with SpEL and custom beans; @PostAuthorize can check returnObject ownership; @PreAuthorize bean checks protect delete/edit operations. | Spring Security 7.2 Method Security | yes |
| 5 | JWT scopes map to SCOPE_ and custom claim mapping uses JwtAuthenticationConverter. | Spring Security 7.2 JWT Resource Server | yes |
| 6 | Lab AuthorizationTest verifies tenant-scoped lists, cross-tenant 404, same-tenant read/non-owner edit 403, owner/admin edit, and ADMIN method security delete plus scope-gated export. | Local code/java-security/ test run | yes |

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
