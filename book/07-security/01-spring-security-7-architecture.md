---
id: 07.spring-security-7-architecture
title: Spring Security 7 Architecture
part: 07-security
chapter: 1
level: middle
status: verified
verified_at: "2026-12-23"
versions:
  java: "27"
  spring-framework: "7.1.1"
  spring-boot: "4.2.1"
  spring-security: "7.2.1"
sources:
  - id: spring-security-architecture
    type: official
    locator: "Spring Security 7.2: Servlet Architecture"
    url: "https://docs.spring.io/spring-security/reference/servlet/architecture.html"
  - id: spring-security-authentication-architecture
    type: official
    locator: "Spring Security 7.2: Servlet Authentication Architecture"
    url: "https://docs.spring.io/spring-security/reference/servlet/authentication/architecture.html"
  - id: spring-security-authorization-architecture
    type: official
    locator: "Spring Security 7.2: Authorization Architecture"
    url: "https://docs.spring.io/spring-security/reference/servlet/authorization/architecture.html"
  - id: spring-security-method-security
    type: official
    locator: "Spring Security 7.2: Method Security"
    url: "https://docs.spring.io/spring-security/reference/servlet/authorization/method-security.html"
  - id: spring-security-csrf
    type: official
    locator: "Spring Security 7.2: CSRF"
    url: "https://docs.spring.io/spring-security/reference/servlet/exploits/csrf.html"
  - id: spring-security-cors
    type: official
    locator: "Spring Security 7.2: CORS"
    url: "https://docs.spring.io/spring-security/reference/servlet/integrations/cors.html"
  - id: spring-security-headers
    type: official
    locator: "Spring Security 7.2: Security HTTP Response Headers"
    url: "https://docs.spring.io/spring-security/reference/servlet/exploits/headers.html"
  - id: spring-security-testing
    type: official
    locator: "Spring Security 7.2: Testing"
    url: "https://docs.spring.io/spring-security/reference/servlet/test/mockmvc/request-post-processors.html"
  - id: boot-42-security
    type: official
    locator: "Spring Boot 4.2 Reference: Spring Security"
    url: "https://docs.spring.io/spring-boot/4.2/reference/web/spring-security.html"
  - id: boot-42-build-systems
    type: official
    locator: "Spring Boot 4.2 Reference: Build Systems"
    url: "https://docs.spring.io/spring-boot/4.2/reference/using/build-systems.html"
  - id: boot-421-bom
    type: official
    locator: "Spring Boot 4.2.1 BOM"
    url: "https://repo1.maven.org/maven2/org/springframework/boot/spring-boot-dependencies/4.2.1/spring-boot-dependencies-4.2.1.pom"
  - id: packet-07-spring-security-7-architecture
    type: internal
    locator: "sources/excerpts/07-spring-security-7-architecture.md"
prerequisites:
  - 02.web-mvc-and-rest
related:
  - 07.authentication-sessions-jwt-oidc
  - 07.authorization-modeling
tags:
  - security
  - spring-security
---

# Spring Security 7 Architecture

> **TL;DR.** Spring Security is a set of Servlet filters behind `FilterChainProxy`, split into ordered `SecurityFilterChain` beans. Authentication fills `SecurityContextHolder` through an `AuthenticationManager`/`ProviderManager` and `AuthenticationProvider`; authorization uses `AuthorizationManager` at the request and method layers. Keep stateless bearer APIs and browser session apps in separate chains, keep CSRF for browser writes, add explicit CSP/referrer headers, deny unmatched paths by default, and test 401/403/public routes.

## 1. Why it matters / mental model

Security rules span every entry point. A single overlooked matcher, an unintended chain order, or a missing method check opens data even when login works. Understanding the filter pipeline explains why a rule applies, which status code a client receives, and where a new endpoint inherits defaults.

Mental model:

```text
Servlet container
  └─ DelegatingFilterProxy
       └─ FilterChainProxy ── selects first matching SecurityFilterChain
            └─ filters (SecurityContext, headers, CSRF, login, JWT, exception translation, authorization)
                 └─ DispatcherServlet -> controller -> service (method security)
```

`DelegatingFilterProxy` bridges the Servlet container to a Spring bean; `FilterChainProxy` is the Spring Security filter that delegates to the filters in the selected `SecurityFilterChain` [Spring Security Architecture](https://docs.spring.io/spring-security/reference/servlet/architecture.html). A request reaches exactly the first chain whose `RequestMatcher` matches.

## 2. How it works (deep dive)

**Filter chains and request matching.** `FilterChainProxy` chooses one `SecurityFilterChain` using `RequestMatcher`; only the first match runs [Spring Security Architecture](https://docs.spring.io/spring-security/reference/servlet/architecture.html). Order chains with `@Order` and narrow them with `securityMatcher` so an API chain with JWT does not collide with a browser chain with form login. Within a chain, `authorizeHttpRequests` rules are evaluated in order; put specific public matchers first and end with an explicit default. For a web application, end with `denyAll()` or `authenticated()` instead of relying on an implicit rule.

**Authentication objects.** `SecurityContextHolder` stores a `SecurityContext` containing the current `Authentication`: `principal`, `credentials`, and `GrantedAuthority` instances such as roles and scopes [Authentication Architecture](https://docs.spring.io/spring-security/reference/servlet/authentication/architecture.html). Create a fresh context with `SecurityContextHolder.createEmptyContext()` and avoid mutating a shared context across threads. `FilterChainProxy` clears the context after each request so it does not leak between pooled threads or memory.

**Authentication managers and providers.** `AuthenticationManager` is the authentication API filters call; `ProviderManager` is the common implementation that delegates to `AuthenticationProvider` beans, such as `DaoAuthenticationProvider` for username/password and `JwtAuthenticationProvider` for JWT [Authentication Architecture](https://docs.spring.io/spring-security/reference/servlet/authentication/architecture.html). Credentials are erased after successful authentication by default. On failure, an `AuthenticationEntryPoint` asks the client for credentials (redirect to a login page or a `WWW-Authenticate` response).

**Authorization managers.** `AuthorizationManager` makes request, method, and message authorization decisions in Spring Security 7.2; it supersedes the decision-manager/voter model and has `authorize` (returns an `AuthorizationResult`) and `verify` (throws `AccessDeniedException` on denial) [Authorization Architecture](https://docs.spring.io/spring-security/reference/servlet/authorization/architecture.html). `AuthorizationManagerFactory` creates common managers such as `hasRole`, `hasAuthority`, `authenticated`, and `denyAll`; role hierarchies apply to request and method rules.

**Exception translation.** `ExceptionTranslationFilter` turns `AuthenticationException` into an authentication challenge and `AccessDeniedException` into an access-denied response [Spring Security Architecture](https://docs.spring.io/spring-security/reference/servlet/architecture.html). Do not swallow `AccessDeniedException` in a generic controller advice: let it propagate so the filter translates a denied method check into 403. For bearer APIs, unauthenticated requests get 401 and authenticated-but-forbidden requests get 403.

**Sessions, CSRF, and CORS.** Session-backed browser apps use form login and CSRF protection. Spring Security enables CSRF protection for unsafe methods by default; `CsrfFilter` validates a token, and `XorCsrfTokenRequestAttributeHandler` adds BREACH protection by default [Spring Security CSRF](https://docs.spring.io/spring-security/reference/servlet/exploits/csrf.html). For single-page apps, `csrf(csrf -> csrf.spa())` configures the cookie/header flow; for stateless bearer APIs that do not use ambient cookies, disable CSRF for that chain. Enable CORS for API chains by providing a `CorsConfigurationSource` bean and calling `cors(withDefaults())`; Spring Security integrates CORS first and processes preflight requests [Spring Security CORS](https://docs.spring.io/spring-security/reference/servlet/integrations/cors.html).

**Security headers.** Defaults include `Cache-Control: no-cache, no-store, max-age=0, must-revalidate`, `Pragma: no-cache`, `Expires: 0`, `X-Content-Type-Options: nosniff`, `X-Frame-Options: DENY`, and `X-XSS-Protection: 0`; HSTS is added only on HTTPS responses. CSP and `Referrer-Policy` are not defaults and must be configured explicitly [Spring Security Headers](https://docs.spring.io/spring-security/reference/servlet/exploits/headers.html).

**Boot auto-configuration.** When Spring Security is on the classpath, Boot secures web requests by default, including `/error`, and creates a development `UserDetailsService` with `user` and a generated password [Boot Security](https://docs.spring.io/spring-boot/4.2/reference/web/spring-security.html). Define a `SecurityFilterChain` bean to replace Boot's default web chain, and define a `UserDetailsService` and `PasswordEncoder` for application users. Boot does not enable method security; annotate configuration with `@EnableMethodSecurity` [Boot Security](https://docs.spring.io/spring-boot/4.2/reference/web/spring-security.html). Current Boot 4.2 starter names include `spring-boot-starter-security` and `spring-boot-starter-security-oauth2-resource-server` [Boot Build Systems](https://docs.spring.io/spring-boot/4.2/reference/using/build-systems.html); Boot 4.2.1 manages Spring Security 7.2.1 [Boot BOM](https://repo1.maven.org/maven2/org/springframework/boot/spring-boot-dependencies/4.2.1/spring-boot-dependencies-4.2.1.pom).

**Testing.** With MockMvc, `SecurityMockMvcRequestPostProcessors` provides `user()`, `csrf()`, `jwt()`, `formLogin()`, `httpBasic()`, `oauth2Login()`, and `logout()` [Testing](https://docs.spring.io/spring-security/reference/servlet/test/mockmvc/request-post-processors.html). Test both allow and deny paths per chain: anonymous, authenticated wrong role, owner, admin, missing CSRF token, invalid token, and unmapped path.

## 3. Modern usage (Java 27 / Spring Boot 4.2.1 / Spring Security 7.2.1)

Two ordered chains in `SecurityConfig`:

```java
@Bean
@Order(1)
SecurityFilterChain apiSecurity(HttpSecurity http, JwtAuthenticationConverter converter) throws Exception {
    http.securityMatcher("/api/**", "/actuator/**")
            .cors(withDefaults())
            .csrf(csrf -> csrf.disable())
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(authorize -> authorize
                    .requestMatchers("/api/public/**", "/actuator/health", "/actuator/info").permitAll()
                    .requestMatchers("/api/admin/**").hasRole("ADMIN")
                    .requestMatchers("/api/export/**").access(hasScope("books:export"))
                    .anyRequest().authenticated())
            .oauth2ResourceServer(oauth2 -> oauth2
                    .jwt(jwt -> jwt.jwtAuthenticationConverter(converter)));
    return http.build();
}

@Bean
@Order(2)
SecurityFilterChain webSecurity(HttpSecurity http) throws Exception {
    http.cors(withDefaults())
            .csrf(csrf -> csrf.spa())
            .headers(headers -> headers
                    .contentSecurityPolicy(csp -> csp.policyDirectives("default-src 'self'"))
                    .referrerPolicy(referrer -> referrer.policy(ReferrerPolicyHeaderWriter.ReferrerPolicy.SAME_ORIGIN))
                    .frameOptions(frame -> frame.deny()))
            .authorizeHttpRequests(authorize -> authorize
                    .requestMatchers("/public/**", "/login").permitAll()
                    .requestMatchers(HttpMethod.POST, "/logout").authenticated()
                    .requestMatchers("/app/admin").hasRole("ADMIN")
                    .requestMatchers("/app/**").authenticated()
                    .anyRequest().denyAll())
            .formLogin(withDefaults())
            .logout(logout -> logout.logoutSuccessUrl("/public/info"));
    return http.build();
}
```

Method security is separate from request matching. A service method protected by `@PreAuthorize` is still enforced when called from another controller or service:

```java
@Service
public class BookAdminService {
    @PreAuthorize("hasRole('ADMIN')")
    public void delete(String id, String tenant) { ... }
}
```

Enable it on the application or a configuration class with `@EnableMethodSecurity`. Do not catch `AccessDeniedException` in a catch-all `@RestControllerAdvice`; let it reach `ExceptionTranslationFilter` so the client receives 403.

## 4. Latest capabilities in the pinned version (current APIs only)

- Spring Security 7.2.1 request, method, and message authorization through `AuthorizationManager` and `AuthorizationManagerFactory` [Authorization Architecture](https://docs.spring.io/spring-security/reference/servlet/authorization/architecture.html).
- `HttpSecurity` lambda DSL with `csrf(csrf -> csrf.spa())`, `headers(...)` CSP/referrer policy, `cors(withDefaults())`, and `oauth2ResourceServer(...)` [CSRF](https://docs.spring.io/spring-security/reference/servlet/exploits/csrf.html), [Headers](https://docs.spring.io/spring-security/reference/servlet/exploits/headers.html).
- Boot 4.2 `spring-boot-starter-security` and `spring-boot-starter-security-oauth2-resource-server` with Boot auto-configuration and back-off when a `SecurityFilterChain` bean exists [Boot Security](https://docs.spring.io/spring-boot/4.2/reference/web/spring-security.html).
- Current `SecurityMockMvcRequestPostProcessors` test support includes `user()`, `csrf()`, and `jwt()` [Testing](https://docs.spring.io/spring-security/reference/servlet/test/mockmvc/request-post-processors.html).

## 5. Alternatives and trade-offs

- **Multiple chains vs one chain with if/else rules:** multiple chains isolate stateless API and browser session concerns, but `@Order` and matchers must be tested; one chain is simpler until response behavior diverges.
- **Request rules vs method rules:** request rules are central and early; method rules protect business operations from alternate callers. Use both for defense in depth.
- **Deny-by-default vs explicit permit list:** deny-by-default fails closed when new endpoints appear; an explicit public allowlist is easy to review but can drift. Keep both: explicit allowlist plus a final deny.
- **Built-in security filters vs custom filters:** built-in filters handle ordering, CSRF, headers, and exception translation; add custom filters only for a specific protocol requirement and test their position.
- **`@EnableMethodSecurity` vs URL-only security:** method annotations travel with the service and cover internal calls; URL rules alone leave service methods unprotected.
- **Separate browser session app vs API:** if both profiles share one deployable, separate chains; if not, use separate deployments so CSRF/session policy stays simple.

## 6. Decision guide

| Situation | Prefer | Avoid / note |
|---|---|---|
| Stateless REST API | API chain with `SessionCreationPolicy.STATELESS`, JWT resource server, CSRF disabled | Session cookies/csrf on token endpoints |
| Browser forms | Web chain with form login, CSRF enabled, logout, session fixation default | Disabling CSRF globally |
| Admin vs member endpoint | Request matcher `hasRole` plus method security | Relying on UI visibility |
| New unknown route | Explicit `denyAll()` default | `anyRequest().permitAll()` |
| Secure headers | Defaults plus explicit CSP/referrer policy | Assuming CSP exists by default |
| Testing rules | MockMvc with `user()`, `csrf()`, `jwt()` and anonymous requests | Happy-path-only tests |

## 7. Production checklist

- [ ] Ordered filter chains have explicit `securityMatcher` and tested precedence.
- [ ] Public allowlist is minimal; unmatched paths are denied.
- [ ] A real `UserDetailsService` and `PasswordEncoder` replace Boot's development user.
- [ ] CSRF is enabled for session writes and scoped off only for stateless token chains.
- [ ] CORS allows only known origins/methods/headers.
- [ ] CSP, referrer policy, and other headers are set and tested.
- [ ] `AccessDeniedException` is not swallowed by controller advice; tests assert 401 and 403.

## 8. Pitfalls

1. **`anyRequest().permitAll()`:** every new endpoint becomes public; use explicit allowlists and a final deny rule.
2. **Wrong filter-chain order:** a broad chain before the API chain captures API requests; test each path with its expected mechanism.
3. **Swallowing `AccessDeniedException` in `@RestControllerAdvice`:** method security failures become 500; rethrow or let them propagate.
4. **Disabling CSRF for a browser session chain:** unsafe requests lose protection; disable only for stateless bearer chains.
5. **Assuming method security is on:** `@PreAuthorize` does nothing until `@EnableMethodSecurity` is present; add a deny test.
6. **Trusting Boot's development user in production:** define explicit users and encoder; monitor startup for generated-password warnings.

## 9. Verified example

`code/java-security/` runs Java 27, Spring Boot 4.2.1, Spring Framework 7.1.1, and Spring Security 7.2.1.

- `SecurityArchitectureTest` (6 tests):
  - `publicEndpointIsOpenAndProtectedEndpointRequiresJwt`: `/api/public/ping` returns 200; `/api/books` without a token returns 401.
  - `validJwtCanReadBooksButUserCannotCallAdminEndpoint`: USER token reads books (200) but `/api/admin/reports` returns 403; ADMIN token gets 200.
  - `browserChainUsesFormLoginSessionAndCsrf`: `/app/home` redirects to `/login`; form login with CSRF creates a session; `/app/home` shows the user.
  - `csrfRejectsUnsafeBrowserRequestWithoutTokenAndAcceptsWithToken`: POST `/app/notes` without CSRF returns 403; with `.with(csrf())` returns 200.
  - `unmappedPathIsDeniedForAuthenticatedBrowserUser`: `/internal/unmapped` returns 403 for an authenticated user.
  - `methodSecurityProtectsAdminWebEndpoint`: `@WithMockUser(roles = "ADMIN")` accesses `/app/admin`.
- `AuthenticationTest`, `AuthorizationTest`, and `OwaspChecklistTest` verify JWT validation, object/tenant authorization, headers, CSRF, and safe errors.

Run:

```bash
cd code/java-security
./gradlew --no-daemon test build
```

The module passes 38 tests.

## 10. Self-check

1. How do `DelegatingFilterProxy`, `FilterChainProxy`, and `SecurityFilterChain` relate?
2. What do `SecurityContextHolder`, `AuthenticationManager`, `ProviderManager`, and `AuthenticationProvider` do?
3. Why should API and browser chains be separate?
4. What happens to `AccessDeniedException` from `@PreAuthorize`, and why should advice rethrow it?
5. Which security headers are defaults, and which must be configured explicitly?

## 11. Sources

| # | Source | Type | Used for | Verified |
|---|---|---|---|---|
| 1 | [Spring Security 7.2 Servlet Architecture](https://docs.spring.io/spring-security/reference/servlet/architecture.html) | official | FilterChainProxy, SecurityFilterChain selection, exception translation | 2026-12-23 |
| 2 | [Spring Security 7.2 Authentication Architecture](https://docs.spring.io/spring-security/reference/servlet/authentication/architecture.html) | official | SecurityContextHolder, Authentication, ProviderManager, providers | 2026-12-23 |
| 3 | [Spring Security 7.2 Authorization Architecture](https://docs.spring.io/spring-security/reference/servlet/authorization/architecture.html) | official | AuthorizationManager, AuthorizationManagerFactory, role hierarchy | 2026-12-23 |
| 4 | [Spring Security 7.2 Method Security](https://docs.spring.io/spring-security/reference/servlet/authorization/method-security.html) | official | `@EnableMethodSecurity`, pre/post annotations, custom beans | 2026-12-23 |
| 5 | [Spring Security 7.2 CSRF](https://docs.spring.io/spring-security/reference/servlet/exploits/csrf.html), [CORS](https://docs.spring.io/spring-security/reference/servlet/integrations/cors.html), [Headers](https://docs.spring.io/spring-security/reference/servlet/exploits/headers.html) | official | CSRF defaults/spa, CORS source, header defaults and CSP | 2026-12-23 |
| 6 | [Spring Boot 4.2 Security](https://docs.spring.io/spring-boot/4.2/reference/web/spring-security.html) and [Build Systems](https://docs.spring.io/spring-boot/4.2/reference/using/build-systems.html) | official | Boot security defaults, method security, starter names | 2026-12-23 |
| 7 | [Spring Security 7.2 Testing](https://docs.spring.io/spring-security/reference/servlet/test/mockmvc/request-post-processors.html) and [Boot 4.2.1 BOM](https://repo1.maven.org/maven2/org/springframework/boot/spring-boot-dependencies/4.2.1/spring-boot-dependencies-4.2.1.pom) | official | MockMvc security post-processors, Spring Security 7.2.1 | 2026-12-23 |
| 8 | `sources/excerpts/07-spring-security-7-architecture.md` | internal | Packet excerpts and lab evidence | 2026-12-23 |

## 12. Changelog

- 2026-12-17: created (outline).
- 2026-12-22: detailed outline added.
- 2026-12-23: migrated outline to Java 27 / Spring Boot 4.2.1 latest-only coverage.
- 2026-12-23: authored and verified with packet, lab (`code/java-security/`), and verification record.
