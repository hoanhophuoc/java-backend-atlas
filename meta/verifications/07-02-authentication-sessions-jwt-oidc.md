---
chapter: 07.02-authentication-sessions-jwt-oidc
verifier: independent researcher-web source check (fresh context)
date: 2026-12-23
result: pass
---

# Verification: Authentication: Sessions, JWT, OAuth2, and OIDC

## Claims checked

| # | Claim | Source | Match? |
|---|---|---|---|
| 1 | Resource server validates signature, exp/nbf, iss; Boot audiences property validates aud; scopes map to SCOPE_ authorities. | Spring Security 7.2 JWT Resource Server; Boot OAuth2 docs | yes |
| 2 | NimbusJwtDecoder with JwtValidators.createDefaultWithIssuer and JwtClaimValidator<List<String>>(AUD, ...) is the documented audience-validation pattern; NimbusJwtDecoder trusts RS256 by default unless configured; default clock skew is 60 seconds. | Spring Security 7.2 JWT Resource Server | yes (added default RS256/60s detail) |
| 3 | RF 8725 requires explicit algorithm allowlists, signature/key checks, issuer/audience/expiry validation, and not trusting token headers for algorithm choice. | RFC 8725 | yes |
| 4 | Authorization Code + PKCE is recommended for public clients; RFC 9700 covers exact redirect URI matching, CSRF/mix-up protection, short-lived/sender-constrained tokens; OIDC Core defines ID token and discovery. | RFC 7636; RFC 9700; OpenID Connect Core 1.0 | yes |
| 5 | Session auth uses SecurityContextRepository; CSRF protection is default for unsafe methods; csrf.spa() configures SPA tokens. | Spring Security 7.2 Session Management, CSRF | yes |
| 6 | Boot 4.2.1 manages Spring Security 7.2.1; OAuth2 login uses client registration properties and /oauth2/authorization/<id>. | Spring Boot 4.2.1 release notes/BOM; Spring Security 7.2 OAuth2 Login Core | yes |
| 7 | Lab AuthenticationTest verifies valid JWT claims/authorities, expired/wrong issuer/wrong audience/tampered/wrong-signature 401, form login/session/logout, stateless API, 401 vs 403. | Local code/java-security/ test run | yes |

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
