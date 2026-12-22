---
id: 07.authentication-sessions-jwt-oidc
title: 'Authentication: Sessions, JWT, OAuth2, and OIDC'
part: 07-security
chapter: 2
level: middle
status: outline
verified_at: null
versions:
  java: '25'
  spring-boot: 4.2.1
  spring-security: 7.2.1
sources: []
prerequisites: []
related: []
tags:
- security
- authentication
---

# Authentication: Sessions, JWT, OAuth2, and OIDC

> **Status:** outline — structure only, no verified claims yet.
> Author this chapter via `meta/authoring-protocol.md` (research packet → draft → independent verification).

## 1. Why it matters / mental model

- **Why it matters:** authentication mistakes expose accounts and sessions; choosing sessions vs JWT vs OAuth2/OIDC changes revocation, key rotation, CSRF, and client flows.
- **Mental model:** prove identity once via credentials/flows, then carry an authenticated principal via session cookie or signed token; authorization uses claims/authorities from that principal.
- **Learning outcomes:** configure session login; validate JWTs safely; implement OAuth2/OIDC resource server; handle refresh/revocation/logout; test auth flows.
- **Prerequisites / artifact:** chapter 01 security architecture, HTTP/crypto basics; lab with form/session login, JWT resource server, and OIDC client/issuer test setup.

## 2. How it works (deep dive)

- Sessions/cookies: session creation/JSESSIONID, `SecurityContextRepository`, session fixation/concurrency, remember-me, logout/invalidation, cookie attributes/SameSite, CSRF coupling.
- JWT fundamentals: structure (header/payload/signature), claims (`sub`, `iss`, `aud`, `exp`, `nbf`, `iat`), signing algorithms (HMAC vs RSA/ECDSA), `kid`/JWKS/key rotation, validation rules, clock skew.
- JWT pitfalls: `alg=none`/algorithm confusion, weak/shared secrets, missing issuer/audience/expiry checks, token storage in browser, revocation/blacklist difficulty, token size/caching.
- OAuth2/OIDC: roles (resource owner/client/auth server/resource server), authorization code + PKCE, client credentials, refresh token rotation, scopes vs roles, OIDC ID token/userinfo/discovery/JWKS, logout/revocation.
- Spring Security support: formLogin/httpBasic, session management, `oauth2ResourceServer().jwt()`, JwtDecoder/JwtAuthenticationConverter, issuer-uri, authorities from claims/scopes, OAuth2 client login, servlet vs reactive.
- Testing auth flows: MockMvc with mock JWT/`jwt()` post-processor, Testcontainers Keycloak/mock auth server if needed, deterministic clock for expiry.
- Failure handling/observability: 401 vs 403, invalid token logging without secrets, key rotation alerts, clock skew, session store scaling.

## 3. Modern usage (java 25 / spring-boot 4.2.1 / spring-security=7.2.1)

- **Version-pinned setup:** Boot 4.2.1, Spring Security 7.2.1, Java 25; resource server starter/JWT decoder, OAuth2 client; test issuer/JWK or local mock.
- **Guided labs:** session login with CSRF/logout; JWT resource server with issuer/audience/expiry validation; claim-to-authority mapping; invalid/expired/rotated token tests; PKCE flow walkthrough.
- **Best practices:** use managed OIDC provider; validate issuer/audience/expiry/signature; short-lived access tokens + refresh rotation; store browser tokens safely; rotate keys; test 401/403 and revocation.
- **Code module (planned):** `code/java-authentication/` — not written.

## 4. What changed, deprecated, or removed

- Spring Security 7 OAuth2/JWT APIs, deprecated `NimbusJwtDecoder`/DSL patterns or property changes; Boot 4 auto-config changes.
- OAuth2/OIDC specs/security best current practice updates (PKCE, token handling); verify official docs.
- Removed/deprecated session or security context APIs.

## 5. Alternatives and trade-offs

- **Session cookie vs JWT bearer:** session is easy to revoke and browser-friendly; JWT is stateless/service-to-service friendly but hard to revoke and needs key management.
- **Opaque token introspection vs JWT:** introspection supports instant revocation but adds auth-server round trip; JWT is local-validating but revocation lag.
- **OAuth2 authorization code + PKCE vs client credentials:** user login vs machine-to-machine; never use implicit/password grants for modern apps.
- **ID token vs access token:** ID token authenticates user to client; access token authorizes resource calls; don't use ID token as API bearer.
- **When to use basic auth:** only for internal tools/simple machine calls over TLS; not for user-facing apps.

## 6. Decision guide

| Situation | Prefer | Avoid / note |
|---|---|---|
| Browser web app login | OIDC authorization code + PKCE, session cookie | Implicit flow or tokens in localStorage by default |
| REST API for SPA/mobile | Resource server validating JWT access tokens | Accepting ID tokens as API tokens |
| Service-to-service | Client credentials or mTLS | Shared static API keys without rotation |
| Need instant revocation | Short tokens + refresh rotation or introspection | Long-lived unrevocable JWTs |
| Session invalidation | Server-side session store/logout | Stateless JWT for browser sessions |

## 7. Production checklist

- [ ] Issuer/audience/expiry/signature/clock-skew validation tested.
- [ ] Key rotation/JWKS caching and alerts configured.
- [ ] Token/session lifetimes, refresh rotation, logout, revocation documented.
- [ ] Cookies use Secure/HttpOnly/SameSite; CSRF/CORS aligned.
- [ ] Secrets/keys externalized; auth failures logged without tokens/passwords.

## 8. Pitfalls

1. **Not validating issuer/audience** — tokens from another issuer/audience accepted; validate all claims.
2. **Accepting `alg=none` or wrong algorithm** — signature bypass; pin allowed algorithms and keys.
3. **Storing JWTs in localStorage without XSS defense** — theft risk; prefer HttpOnly cookies/BFF where appropriate.
4. **Long-lived tokens without revocation** — stolen token persists; short TTL + refresh rotation/revocation.
5. **Confusing 401 and 403** — authentication missing vs authenticated but forbidden; map correctly.

## 9. Verified example

Path: `code/` — not written yet.

- **Planned lab:** session login/logout/CSRF test; JWT resource server with issuer/audience/expiry/authority tests; invalid/expired token 401; OIDC discovery/JWK mock.
- **Evidence required at verification:** Gradle test output, MockMvc security tests, and official OAuth2/OIDC/Spring Security citations.

## 10. Self-check

1. How do sessions and JWTs differ in revocation and scaling?
2. Which JWT claims must be validated, and why?
3. How do OAuth2 access tokens, ID tokens, and scopes differ?
4. Why should browser apps prefer authorization code + PKCE?

## 11. Sources

- **Target official sources:** Spring Security 7.2 OAuth2/JWT/session reference, Spring Boot 4.2 security docs, OAuth 2.0/OIDC specs and security BCP, RFC 8725 JWT BCP.
- **Volume books:** Spring Security in Action 2e; OAuth 2 in Action; API Security in Action.
- **Packet plan:** create `sources/excerpts/07-authentication-sessions-jwt-oidc.md` with official excerpts and book locators.

## 12. Changelog

- 2026-12-17: created (outline).
- 2026-12-22: detailed chapter-specific outline added (plan only, no verified claims).
