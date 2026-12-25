---
id: packet.07.authentication-sessions-jwt-oidc
chapter: 07.authentication-sessions-jwt-oidc
created: 2026-12-23
updated: 2026-12-23
versions: { java: "27", spring_framework: "7.1.1", spring_boot: "4.2.1", spring_security: "7.2.1" }
status: complete
---

# Research Packet: Authentication: Sessions, JWT, OAuth2, and OIDC

## Official excerpts (accessed 2026-12-23)

- Spring Security 7.2 OAuth 2.0 Resource Server JWT — https://docs.spring.io/spring-security/reference/servlet/oauth2/resource-server/jwt.html
  - Resource Server support is in `spring-security-oauth2-resource-server`; JWT decoding/verification is in `spring-security-oauth2-jose`.
  - `spring.security.oauth2.resourceserver.jwt.issuer-uri` configures discovery of authorization server metadata and JWKS, and validates the `iss` claim; `audiences` validates the `aud` claim. Runtime validation verifies signature, `exp`/`nbf`, and `iss`; each scope maps to an authority with prefix `SCOPE_`.
  - `JwtAuthenticationProvider` uses a `JwtDecoder` and `JwtAuthenticationConverter`. Custom decoders use `NimbusJwtDecoder` with `JwtValidators.createDefaultWithIssuer(...)`; audience validation can use `JwtClaimValidator<List<String>>(AUD, ...)` composed with `DelegatingOAuth2TokenValidator`. Trusted algorithms are selected with builder methods such as `jwsAlgorithm(RS512)`.
  - `JwtGrantedAuthoritiesConverter` extracts scopes/authorities from `scope` or `scp` (default prefix `SCOPE_`); custom claim names and prefixes are configurable, and `JwtAuthenticationConverter` can be customized for principal/authority mapping.
- Spring Security 7.2 OAuth 2.0 Login — https://docs.spring.io/spring-security/reference/servlet/oauth2/login/index.html and https://docs.spring.io/spring-security/reference/servlet/oauth2/login/core.html
  - OAuth 2.0 Login uses the Authorization Code Grant from OAuth 2.0 and OpenID Connect Core 1.0. Spring Boot properties map `spring.security.oauth2.client.registration.<id>` and `spring.security.oauth2.client.provider.<id>` to `ClientRegistration`.
  - `oauth2Login()` enables login endpoints `/oauth2/authorization/<registrationId>` and redirect `/login/oauth2/code/<registrationId>`.
- Spring Security 7.2 Session Management — https://docs.spring.io/spring-security/reference/servlet/authentication/session-management.html
  - `SecurityContextRepository` persists/restores the `SecurityContext` across requests; `SessionManagementFilter` checks repository state against `SecurityContextHolder`. Session creation policy can be `STATELESS` for bearer-token APIs.
- Spring Security 7.2 CSRF — https://docs.spring.io/spring-security/reference/servlet/exploits/csrf.html
  - CSRF protection is enabled by default for unsafe HTTP methods; `CsrfFilter` validates a token via `CsrfTokenRepository` and `CsrfTokenRequestHandler`. `XorCsrfTokenRequestAttributeHandler` provides BREACH protection by default; `csrf(csrf -> csrf.spa())` configures SPA support; CSRF can be disabled or scoped with `ignoringRequestMatchers` for stateless bearer APIs.
- Spring Security 7.2 Testing — https://docs.spring.io/spring-security/reference/servlet/test/mockmvc/request-post-processors.html
  - `SecurityMockMvcRequestPostProcessors` provides `user()`, `csrf()`, `jwt()`, `formLogin()`, `httpBasic()`, `oauth2Login()`, and `logout()` for MockMvc tests.
- OAuth 2.0 Security Best Current Practice RFC 9700 — https://www.rfc-editor.org/rfc/rfc9700.html
  - Current OAuth 2.0 security guidance: use Authorization Code with PKCE for public clients, exact redirect URI matching, sender-constrained or short-lived tokens where appropriate, and protection against mix-up/CSRF attacks.
- JSON Web Token Best Current Practices RFC 8725 — https://www.rfc-editor.org/rfc/rfc8725.html
  - Validate tokens with explicit algorithm allowlists, check issuer/audience/expiry, use sufficiently strong keys, avoid trusting token headers for algorithm selection, and keep token contents minimal.
- PKCE RFC 7636 — https://www.rfc-editor.org/rfc/rfc7636.html and OpenID Connect Core 1.0 — https://openid.net/specs/openid-connect-core-1_0.html
  - PKCE uses a code verifier/challenge to bind the authorization code to the client; OIDC Core defines ID Token, UserInfo, discovery, and authentication flows.

## Lab evidence (`code/java-security/`, 2026-12-23)

- `AuthenticationTest` (8 tests): valid JWT maps roles `ROLE_USER` and scope `SCOPE_books.read`; expired, wrong issuer, wrong audience, wrong signature, and tampered tokens return 401; failed form login redirects `/login?error`; successful form login creates a session, `/app/admin` works, logout redirects `/public/info`; stateless API creates no HTTP session; missing token is 401 and insufficient role is 403.
- `JwtConfig` validates HS256 signature with `NimbusJwtDecoder.withSecretKey`, issuer/timestamps with `JwtValidators.createDefaultWithIssuer`, audience with `JwtClaimValidator`, and maps `scope`/`roles` claims to authorities. Lab JWT HMAC secret is lab-only; production uses an OIDC issuer and secret manager.
