---
chapter: 07.01-spring-security-7-architecture
verifier: independent researcher-web source check (fresh context)
date: 2026-12-23
result: pass
---

# Verification: Spring Security 7 Architecture

## Claims checked

| # | Claim | Source | Match? |
|---|---|---|---|
| 1 | FilterChainProxy chooses the first matching SecurityFilterChain; DelegatingFilterProxy bridges Servlet container and Spring beans. | Spring Security 7.2 Servlet Architecture | yes |
| 2 | ExceptionTranslationFilter handles AuthenticationException and AccessDeniedException, producing authentication challenge or access denied. | Spring Security 7.2 Servlet Architecture; ExceptionTranslationFilter API | yes |
| 3 | SecurityContextHolder holds Authentication (principal, credentials, authorities); ProviderManager delegates to AuthenticationProvider and erases credentials on success. | Spring Security 7.2 Authentication Architecture | yes |
| 4 | AuthorizationManager supersedes the decision-manager/voter model; AuthorizationManagerFactory was introduced in Spring Security 7.0 and creates hasRole/hasAuthority/authenticated/denyAll. | Spring Security 7.2 Authorization Architecture; AuthorizationManagerFactory API | yes (wording: supersedes; voters remain only in optional module, not covered by book text) |
| 5 | @EnableMethodSecurity enables @PreAuthorize/@PostAuthorize/@PreFilter/@PostFilter; Boot does not enable method security by default. | Spring Security 7.2 Method Security; Boot 4.2 Security | yes |
| 6 | Default headers include Cache-Control no-cache/no-store, Pragma no-cache, Expires 0, nosniff, DENY, X-XSS-Protection 0; HSTS HTTPS only; CSP and Referrer-Policy are configured explicitly. | Spring Security 7.2 Headers; HeadersConfigurer API | yes (Expires: 0 confirmed; added to chapter) |
| 7 | CSRF is enabled by default for unsafe methods and csrf(csrf -> csrf.spa()) configures SPA support; CORS uses CorsConfigurationSource and cors(withDefaults()). | Spring Security 7.2 CSRF, CORS, CsrfConfigurer 7.2 API | yes |
| 8 | Boot 4.2.1 manages Spring Security 7.2.1; current starters include spring-boot-starter-security and spring-boot-starter-security-oauth2-resource-server. | Spring Boot 4.2.1 release notes/issue #53089; Boot 4.2 Build Systems | yes (managed version confirmed also by Boot BOM POM in local check) |
| 9 | Lab SecurityArchitectureTest verifies public/protected routes, roles, form login/session/CSRF, unmapped deny, and method security. | Local code/java-security/ test run | yes |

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
