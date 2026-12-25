---
id: 07.authentication-sessions-jwt-oidc
title: "Authentication: Sessions, JWT, OAuth2, and OIDC"
part: 07-security
chapter: 2
level: middle
status: verified
verified_at: "2026-12-23"
versions:
  java: "27"
  spring-framework: "7.1.1"
  spring-boot: "4.2.1"
  spring-security: "7.2.1"
sources:
  - id: spring-security-jwt
    type: official
    locator: "Spring Security 7.2: OAuth 2.0 Resource Server JWT"
    url: "https://docs.spring.io/spring-security/reference/servlet/oauth2/resource-server/jwt.html"
  - id: spring-security-oauth2-login
    type: official
    locator: "Spring Security 7.2: OAuth 2.0 Login"
    url: "https://docs.spring.io/spring-security/reference/servlet/oauth2/login/index.html"
  - id: spring-security-oauth2-login-core
    type: official
    locator: "Spring Security 7.2: OAuth 2.0 Login Core Configuration"
    url: "https://docs.spring.io/spring-security/reference/servlet/oauth2/login/core.html"
  - id: spring-security-session-management
    type: official
    locator: "Spring Security 7.2: Authentication Persistence and Session Management"
    url: "https://docs.spring.io/spring-security/reference/servlet/authentication/session-management.html"
  - id: spring-security-csrf
    type: official
    locator: "Spring Security 7.2: CSRF"
    url: "https://docs.spring.io/spring-security/reference/servlet/exploits/csrf.html"
  - id: spring-security-testing
    type: official
    locator: "Spring Security 7.2: Testing"
    url: "https://docs.spring.io/spring-security/reference/servlet/test/mockmvc/request-post-processors.html"
  - id: rfc9700
    type: official
    locator: "RFC 9700: Best Current Practice for OAuth 2.0 Security"
    url: "https://www.rfc-editor.org/rfc/rfc9700.html"
  - id: rfc8725
    type: official
    locator: "RFC 8725: JSON Web Token Best Current Practices"
    url: "https://www.rfc-editor.org/rfc/rfc8725.html"
  - id: rfc7636
    type: official
    locator: "RFC 7636: Proof Key for Code Exchange"
    url: "https://www.rfc-editor.org/rfc/rfc7636.html"
  - id: oidc-core
    type: official
    locator: "OpenID Connect Core 1.0"
    url: "https://openid.net/specs/openid-connect-core-1_0.html"
  - id: boot-421-bom
    type: official
    locator: "Spring Boot 4.2.1 BOM"
    url: "https://repo1.maven.org/maven2/org/springframework/boot/spring-boot-dependencies/4.2.1/spring-boot-dependencies-4.2.1.pom"
  - id: packet-07-authentication-sessions-jwt-oidc
    type: internal
    locator: "sources/excerpts/07-authentication-sessions-jwt-oidc.md"
prerequisites:
  - 07.spring-security-7-architecture
related:
  - 07.authorization-modeling
tags:
  - security
  - authentication
---

# Authentication: Sessions, JWT, OAuth2, and OIDC

> **TL;DR.** Sessions keep authentication state on the server and pair with CSRF protection for browser apps. JWTs carry signed claims for stateless APIs; validate signature, allowed algorithm, issuer, audience, expiry, and clock skew with a trusted decoder, then map only validated claims to authorities. Use OIDC Authorization Code + PKCE for user login and client credentials for machine clients. Send access tokens, not ID tokens, to APIs. Keep tokens short-lived, rotate keys, and return 401 for missing/invalid credentials and 403 for insufficient permission.

## 1. Why it matters / mental model

Authentication answers "who is calling?" and produces a principal with authorities; authorization decides what that principal may do. A mistake here compromises every endpoint: accepting a token from another issuer, trusting an unsigned token, storing a token where script can steal it, or forgetting CSRF on cookie sessions.

Mental model:

```text
login (password/session or OIDC code+PKCE)
   -> principal + authorities in SecurityContext
API request: Authorization: Bearer <JWT>
   -> JwtDecoder verifies signature + exp/nbf + iss (+ aud)
   -> JwtAuthenticationConverter maps scope/roles -> authorities
   -> AuthorizationManager decides 401 (not authenticated) / 403 (forbidden)
```

## 2. How it works (deep dive)

**Sessions and cookies.** A session login stores the authenticated `SecurityContext` in an `HttpSession` through a `SecurityContextRepository`; later requests restore it [Session Management](https://docs.spring.io/spring-security/reference/servlet/authentication/session-management.html). Spring Security rotates the session on authentication and can enforce session fixation/concurrency policies. Cookie attributes should include `Secure`, `HttpOnly`, and `SameSite`; session-backed unsafe requests need CSRF protection because browsers attach cookies automatically [CSRF](https://docs.spring.io/spring-security/reference/servlet/exploits/csrf.html). Session state is simple to revoke on logout and fits server-rendered or same-origin browser apps.

**JWT structure and claims.** A JWT is a signed JSON object with a header (algorithm, optional `kid`), payload claims, and signature. Standard claims include `iss` (issuer), `sub` (subject), `aud` (audience), `exp` (expiry), `nbf` (not-before), and `iat` (issued-at). OAuth2 access tokens often carry `scope` or `scp`; application claims such as tenant or roles are valid only after the token signature and registered claims pass validation. Keep tokens small and free of secrets or sensitive personal data.

**What a resource server must validate.** Spring Security resource server verifies the signature against trusted keys, validates `exp`/`nbf`, and validates `iss`; configure audience validation for the API [JWT](https://docs.spring.io/spring-security/reference/servlet/oauth2/resource-server/jwt.html). RFC 8725 advises an explicit allowlist of algorithms, keys strong enough for the algorithm, checking issuer/audience/expiry, and not letting the token header choose an untrusted algorithm [RFC 8725](https://www.rfc-editor.org/rfc/rfc8725.html). Reject unsigned or unexpected-algorithm tokens. Clock skew should be explicit: `JwtTimestampValidator` defaults to 60 seconds and accepts a custom duration. `NimbusJwtDecoder` trusts RS256 by default unless you select another `JwsAlgorithm`, such as `macAlgorithm(MacAlgorithm.HS256)` for the lab's local HMAC key or `jwsAlgorithm(RS512)` for a production issuer.

**Scopes, roles, and authority mapping.** By default, resource server maps each scope to `SCOPE_<scope>` [JWT](https://docs.spring.io/spring-security/reference/servlet/oauth2/resource-server/jwt.html). `JwtGrantedAuthoritiesConverter` extracts `scope`/`scp`, while `JwtAuthenticationConverter` can add roles from a validated claim (for example `roles` -> `ROLE_*`) and customize the principal. Map claims deliberately; do not let arbitrary claims turn into admin authorities. See chapter 03 for RBAC/ABAC and tenant/ownership checks.

**OAuth2/OIDC flows.** OAuth 2.0 delegates authorization to an authorization server; OIDC adds an identity layer with an ID token and discovery. For user login in browser/SPA/mobile apps, use Authorization Code with PKCE: the client creates a code verifier/challenge, the authorization server binds the code to the challenge, and the token request presents the verifier [PKCE RFC 7636](https://www.rfc-editor.org/rfc/rfc7636.html). RFC 9700 recommends PKCE for public clients, exact redirect URI matching, protection against CSRF/mix-up, and short-lived tokens or sender-constrained tokens where suitable [RFC 9700](https://www.rfc-editor.org/rfc/rfc9700.html). Use client credentials for machine-to-machine calls without a user.

**ID token vs access token.** An OIDC ID token tells the client who the user is and is intended for the client; an access token authorizes calls to an API. Do not send an ID token as an API bearer token. APIs validate access tokens for their issuer/audience and scopes.

**OIDC discovery and key rotation.** Configure the resource server with an issuer URI; Spring Security discovers the provider metadata and `jwks_uri`, fetches keys, validates signatures, and checks `iss` [JWT](https://docs.spring.io/spring-security/reference/servlet/oauth2/resource-server/jwt.html). `kid` selects the key. During rotation, publish the new key in JWKS before signing with it, keep the old public key available while old tokens live, and remove it after token lifetime. Cache JWKS with refresh/backoff; do not bypass signature verification when a key is unknown.

**Revocation and lifetimes.** Self-contained JWTs cannot be revoked instantly; keep access tokens short-lived (minutes), rotate refresh tokens, and use server-side sessions or token introspection where immediate revocation is required. Logout clears the session and, for OIDC clients, can use provider end-session endpoints; document what logout does for stateless APIs.

**Spring Security configuration.** For resource servers, add `spring-boot-starter-security-oauth2-resource-server` (which brings the resource server and JOSE support); Boot 4.2.1 manages Spring Security 7.2.1 [Boot BOM](https://repo1.maven.org/maven2/org/springframework/boot/spring-boot-dependencies/4.2.1/spring-boot-dependencies-4.2.1.pom). Set `spring.security.oauth2.resourceserver.jwt.issuer-uri` and `audiences` when using Boot auto-configuration, or publish a custom `JwtDecoder` built with `NimbusJwtDecoder` and validators [JWT](https://docs.spring.io/spring-security/reference/servlet/oauth2/resource-server/jwt.html). For browser login, add `oauth2Login()` with client registration properties (`spring.security.oauth2.client.registration.<id>.*`, `provider.<id>.*`); Spring Security exposes `/oauth2/authorization/<id>` and `/login/oauth2/code/<id>` [OAuth2 Login Core](https://docs.spring.io/spring-security/reference/servlet/oauth2/login/core.html).

**Testing.** `SecurityMockMvcRequestPostProcessors` supports `jwt()` for mock tokens, `csrf()` for unsafe session requests, and `formLogin()` helpers [Testing](https://docs.spring.io/spring-security/reference/servlet/test/mockmvc/request-post-processors.html). Prefer at least one end-to-end test with a real signed token to verify decoder validation, not only `jwt()` mocks.

## 3. Modern usage (Java 27 / Spring Boot 4.2.1 / Spring Security 7.2.1)

Resource server decoder with issuer, audience, expiry, and explicit algorithm:

```java
@Bean
JwtDecoder jwtDecoder(JwtProperties properties) {
    SecretKey key = new SecretKeySpec(
            properties.hmacSecret().getBytes(StandardCharsets.UTF_8), "HmacSHA256");
    NimbusJwtDecoder decoder = NimbusJwtDecoder.withSecretKey(key)
            .macAlgorithm(MacAlgorithm.HS256)
            .build();
    OAuth2TokenValidator<Jwt> issuerValidator =
            JwtValidators.createDefaultWithIssuer(properties.issuer());
    OAuth2TokenValidator<Jwt> audienceValidator = new JwtClaimValidator<List<String>>(
            JwtClaimNames.AUD,
            audience -> audience != null && audience.contains(properties.audience()));
    decoder.setJwtValidator(new DelegatingOAuth2TokenValidator<>(issuerValidator, audienceValidator));
    return decoder;
}
```

The lab uses an HMAC secret from local properties so tests can sign real tokens. In production, prefer an asymmetric OIDC issuer/JWKS configuration (`issuer-uri` or `jwk-set-uri`), so the resource server holds only public keys and can rotate keys without redeploying.

Map scopes and roles into authorities:

```java
@Bean
JwtAuthenticationConverter jwtAuthenticationConverter() {
    JwtGrantedAuthoritiesConverter scopes = new JwtGrantedAuthoritiesConverter();
    Converter<Jwt, Collection<GrantedAuthority>> authorities = jwt -> {
        Collection<GrantedAuthority> granted = new LinkedHashSet<>(scopes.convert(jwt));
        List<String> roles = jwt.getClaimAsStringList("roles");
        if (roles != null) {
            for (String role : roles) {
                granted.add(new SimpleGrantedAuthority("ROLE_" + role));
            }
        }
        return new ArrayList<>(granted);
    };
    JwtAuthenticationConverter converter = new JwtAuthenticationConverter();
    converter.setJwtGrantedAuthoritiesConverter(authorities);
    return converter;
}
```

Stateless API chain and session chain:

```java
http.securityMatcher("/api/**")
        .csrf(csrf -> csrf.disable())
        .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
        .authorizeHttpRequests(authorize -> authorize
                .requestMatchers("/api/public/**").permitAll()
                .requestMatchers("/api/admin/**").hasRole("ADMIN")
                .anyRequest().authenticated())
        .oauth2ResourceServer(oauth2 -> oauth2.jwt(jwt -> jwt.jwtAuthenticationConverter(converter)));
```

Form login/session chain uses `formLogin(withDefaults())`, `csrf(csrf -> csrf.spa())`, and `logout(...)`; MockMvc tests exercise `POST /login` with `.with(csrf())`, then reuse the session for `/app/home`, then `POST /logout`.

## 4. Latest capabilities in the pinned version (current APIs only)

- Spring Security 7.2.1 `NimbusJwtDecoder`, `JwtValidators`, `JwtClaimValidator`, `DelegatingOAuth2TokenValidator`, and `JwtAuthenticationConverter` [JWT](https://docs.spring.io/spring-security/reference/servlet/oauth2/resource-server/jwt.html).
- Boot 4.2.1 `spring-boot-starter-security-oauth2-resource-server` with `issuer-uri`/`audiences` auto-configuration and Boot-managed Spring Security 7.2.1 [Boot BOM](https://repo1.maven.org/maven2/org/springframework/boot/spring-boot-dependencies/4.2.1/spring-boot-dependencies-4.2.1.pom).
- `oauth2Login()` Authorization Code flow and Boot client registration properties [OAuth2 Login Core](https://docs.spring.io/spring-security/reference/servlet/oauth2/login/core.html).
- `csrf(csrf -> csrf.spa())` and BREACH-protected default CSRF handling [CSRF](https://docs.spring.io/spring-security/reference/servlet/exploits/csrf.html).
- Current security testing post-processors (`jwt()`, `csrf()`, `formLogin()`, `user()`) [Testing](https://docs.spring.io/spring-security/reference/servlet/test/mockmvc/request-post-processors.html).

## 5. Alternatives and trade-offs

- **Session cookie vs JWT bearer:** session state is easy to revoke and browser-friendly but needs shared session storage/CSRF; JWT is stateless across services but revocation lags and key management is required.
- **JWT vs opaque token introspection:** JWT validates locally without a per-request auth-server call; introspection supports immediate revocation but adds latency and availability dependency.
- **Authorization Code + PKCE vs client credentials:** user login vs service-to-service; never use implicit or resource-owner-password flows for new clients.
- **ID token vs access token:** ID token authenticates the user to the client; access token authorizes API calls. Do not interchange them.
- **Local logout vs provider logout:** local logout ends the app session; OIDC provider logout ends the identity-provider session. Document both and test expectations.
- **When to use basic auth:** only simple machine/internal endpoints over TLS when a managed token mechanism is unavailable; user-facing apps use form/OIDC login.

## 6. Decision guide

| Situation | Prefer | Avoid / note |
|---|---|---|
| Browser web login | OIDC Authorization Code + PKCE, session cookie | Implicit flow or long-lived browser tokens |
| REST API for SPA/mobile | Resource server validating JWT access tokens | Accepting ID tokens as API tokens |
| Service-to-service | Client credentials or mTLS | Shared static API keys without rotation |
| Immediate revocation | Short access tokens + refresh rotation, session, or introspection | Long-lived unrevocable JWTs |
| Token validation failure | 401 with `WWW-Authenticate` | 403 or 200 with an error body |
| Missing key during rotation | Refresh JWKS/retry; reject unknown key | Skipping verification |

## 7. Production checklist

- [ ] Signature, algorithm allowlist, issuer, audience, expiry, and clock skew are validated and tested.
- [ ] Keys rotate through JWKS with overlap covering token lifetime; JWKS caching is monitored.
- [ ] Access tokens are short-lived; refresh tokens rotate; logout/revocation behavior is documented.
- [ ] Cookies use `Secure`, `HttpOnly`, and `SameSite`; CSRF is active on session writes.
- [ ] Secrets/keys come from a secret manager; tokens and passwords are never logged.
- [ ] Tests cover valid, expired, wrong issuer, wrong audience, tampered, missing, and forbidden cases.

## 8. Pitfalls

1. **Trusting token headers to choose algorithms:** accept only configured algorithms and verify signatures; reject unsigned tokens.
2. **Skipping issuer/audience checks:** tokens minted for another service are accepted; validate both and test negative cases.
3. **Mapping arbitrary claims to roles:** untrusted/custom claims become authorities; map only validated claims you control.
4. **Long-lived browser tokens in script-readable storage:** theft via XSS; prefer HttpOnly cookies/BFF or strict CSP and short lifetimes.
5. **Confusing 401 and 403:** missing/invalid authentication is 401; authenticated principal without permission is 403.
6. **Ignoring the `kid` during rotation:** old tokens fail during rollover; publish keys ahead and keep overlap.

## 9. Verified example

`code/java-security/` runs Spring Boot 4.2.1 / Spring Security 7.2.1 with real signed JWT tests and form login.

- `AuthenticationTest` (8 tests):
  - `validJwtMapsRolesAndScopes`: `/api/tenant/me` returns subject `alice`, tenant `acme`, authorities `ROLE_USER` and `SCOPE_books.read`.
  - `expiredTokenIsRejected`: expired token returns 401.
  - `wrongIssuerAndAudienceAreRejected`: wrong `iss` and wrong `aud` each return 401.
  - `tokenWithWrongSignatureIsRejected`: wrong signing key and a tampered token both return 401.
  - `formLoginFailureRedirectsToLoginError`: wrong password redirects to `/login?error`.
  - `successfulFormLoginCreatesSessionAndLogoutInvalidatesIt`: admin login creates a session, `/app/admin` is 200, logout redirects to `/public/info`, and a new session is redirected for `/app/home`.
  - `statelessApiDoesNotCreateHttpSession`: authenticated `/api/books` creates no HTTP session.
  - `missingTokenReturns401AndInsufficientRoleReturns403`: anonymous `/api/tenant/me` is 401; USER on `/api/admin/reports` is 403.
- `TestTokens` signs real HS256 JWTs with issuer/audience/claims; `JwtConfig` validates and maps them.

Run:

```bash
cd code/java-security
./gradlew --no-daemon test build
```

The module passes 38 tests.

## 10. Self-check

1. How do sessions and JWTs differ for revocation and horizontal scaling?
2. Which JWT claims must a resource server validate, and why?
3. Why is Authorization Code + PKCE recommended for public clients?
4. How do access tokens, ID tokens, and scopes differ?
5. What is the difference between a 401 and a 403 response?

## 11. Sources

| # | Source | Type | Used for | Verified |
|---|---|---|---|---|
| 1 | [Spring Security 7.2 OAuth 2.0 Resource Server JWT](https://docs.spring.io/spring-security/reference/servlet/oauth2/resource-server/jwt.html) | official | JWT decoder, issuer/audience validation, converters, discovery/JWKS, tests | 2026-12-23 |
| 2 | [Spring Security 7.2 OAuth 2.0 Login](https://docs.spring.io/spring-security/reference/servlet/oauth2/login/index.html) and [Core Configuration](https://docs.spring.io/spring-security/reference/servlet/oauth2/login/core.html) | official | Authorization Code flow, client registration properties | 2026-12-23 |
| 3 | [Session Management](https://docs.spring.io/spring-security/reference/servlet/authentication/session-management.html) and [CSRF](https://docs.spring.io/spring-security/reference/servlet/exploits/csrf.html) | official | Session repository/policy, CSRF/Spa tokens | 2026-12-23 |
| 4 | [Spring Security 7.2 Testing](https://docs.spring.io/spring-security/reference/servlet/test/mockmvc/request-post-processors.html) | official | `jwt()`, `csrf()`, `formLogin()`, `user()` | 2026-12-23 |
| 5 | [RFC 9700](https://www.rfc-editor.org/rfc/rfc9700.html), [RFC 8725](https://www.rfc-editor.org/rfc/rfc8725.html), [RFC 7636](https://www.rfc-editor.org/rfc/rfc7636.html), [OIDC Core](https://openid.net/specs/openid-connect-core-1_0.html) | official | OAuth2 security BCP, JWT BCP, PKCE, OIDC | 2026-12-23 |
| 6 | [Boot 4.2.1 BOM](https://repo1.maven.org/maven2/org/springframework/boot/spring-boot-dependencies/4.2.1/spring-boot-dependencies-4.2.1.pom) | official | Spring Security 7.2.1 managed version | 2026-12-23 |
| 7 | `sources/excerpts/07-authentication-sessions-jwt-oidc.md` | internal | Packet excerpts and lab evidence | 2026-12-23 |

## 12. Changelog

- 2026-12-17: created (outline).
- 2026-12-22: detailed outline added.
- 2026-12-23: migrated outline to Java 27 / Spring Boot 4.2.1 latest-only coverage.
- 2026-12-23: authored and verified with packet, lab (`code/java-security/`), and verification record.
