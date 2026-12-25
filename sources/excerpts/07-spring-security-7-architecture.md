---
id: packet.07.spring-security-7-architecture
chapter: 07.spring-security-7-architecture
created: 2026-12-23
updated: 2026-12-23
versions: { java: "27", spring_framework: "7.1.1", spring_boot: "4.2.1", spring_security: "7.2.1" }
status: complete
---

# Research Packet: Spring Security 7 Architecture

## Official excerpts (accessed 2026-12-23)

- Spring Security 7.2 Architecture — https://docs.spring.io/spring-security/reference/servlet/architecture.html
  - `DelegatingFilterProxy` bridges the Servlet container lifecycle and Spring beans; Spring Security's Servlet support is contained in `FilterChainProxy`, a `Filter` that delegates to many filters through `SecurityFilterChain`.
  - `FilterChainProxy` selects the first matching `SecurityFilterChain` by `RequestMatcher`; only the first matching chain runs. It clears the `SecurityContext` after a request and applies `HttpFirewall`.
  - `ExceptionTranslationFilter` converts `AuthenticationException` and `AccessDeniedException` from `FilterChainProxy` or method security into HTTP responses; unauthenticated users start authentication, authenticated users receive access denied.
- Spring Security 7.2 Authentication Architecture — https://docs.spring.io/spring-security/reference/servlet/authentication/architecture.html
  - `SecurityContextHolder` stores the `SecurityContext` containing the current `Authentication` (principal, credentials, authorities). Spring Security's `FilterChainProxy` clears the context; `SecurityContextHolder.createEmptyContext()` avoids thread races.
  - `AuthenticationManager` is the API filters use to authenticate; `ProviderManager` is the common implementation delegating to `AuthenticationProvider` instances (for example `DaoAuthenticationProvider` for username/password and `JwtAuthenticationProvider` for JWT).
  - `ProviderManager` clears credentials after successful authentication by default; `AuthenticationEntryPoint` requests credentials from a client.
- Spring Security 7.2 Authorization Architecture — https://docs.spring.io/spring-security/reference/servlet/authorization/architecture.html
  - `AuthorizationManager` supersedes `AccessDecisionManager` and `AccessDecisionVoter` for request, method, and message authorization. `authorize` receives a `Supplier<Authentication>` and secure object, returns `AuthorizationResult`/`AuthorizationDecision`; `verify` throws `AccessDeniedException` for a negative decision.
  - `AuthorizationManagerFactory` was introduced in Spring Security 7.0 and creates generic managers such as `hasRole`, `hasAuthority`, `authenticated`, and `denyAll`. `RoleHierarchy` is supported for request and method authorization.
- Spring Security 7.2 Method Security — https://docs.spring.io/spring-security/reference/servlet/authorization/method-security.html
  - `@EnableMethodSecurity` enables `@PreAuthorize`, `@PostAuthorize`, `@PreFilter`, and `@PostFilter` by default; it uses `AuthorizationManager` and Spring AOP. `@PreAuthorize("@authz.check(authentication, #root)")` calls a custom bean from SpEL.
  - `@PostAuthorize` helps defend against insecure direct object reference by checking returned objects; meta-annotations can package rules such as `@PostAuthorize("returnObject.owner == authentication.name")`.
- Spring Boot 4.2 Security Reference — https://docs.spring.io/spring-boot/4.2/reference/web/spring-security.html
  - If Spring Security is on the classpath, web applications are secured by default, including `/error`. Boot auto-configures a `UserDetailsService` with user `user` and a generated password for development, and `formLogin`/`httpBasic` depending on content negotiation.
  - Adding a `SecurityFilterChain` bean switches off Boot's default web security configuration; method security is enabled explicitly with `@EnableMethodSecurity`.
- Spring Security 7.2 Security HTTP Response Headers — https://docs.spring.io/spring-security/reference/servlet/exploits/headers.html
  - Defaults include `Cache-Control: no-cache, no-store, max-age=0, must-revalidate`, `Pragma: no-cache`, `Expires: 0`, `X-Content-Type-Options: nosniff`, `X-Frame-Options: DENY`, `X-XSS-Protection: 0`; HSTS is added only on HTTPS requests. CSP and Referrer-Policy are not enabled by default and must be configured.

## Lab evidence (`code/java-security/`, 2026-12-23)

- `SecurityArchitectureTest` (6 tests): `/api/public/ping` is open while `/api/books` requires JWT; USER cannot call `/api/admin/reports` and ADMIN can; browser chain redirects `/app/home` to `/login`, form login creates a session, CSRF rejects POST without token (403) and accepts with token; unmapped browser path is denied for an authenticated user; `@EnableMethodSecurity` protects `/app/admin`.
- `SecurityApplication` enables `@EnableMethodSecurity`; `SecurityConfig` defines ordered filter chains: API chain (stateless JWT, CSRF disabled, CORS enabled, matcher `/api/**`, `/actuator/**`) and web chain (form login, CSRF `spa()`, security headers, deny-by-default `anyRequest().denyAll()`).
