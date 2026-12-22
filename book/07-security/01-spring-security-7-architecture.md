---
id: 07.spring-security-7-architecture
title: Spring Security 7 Architecture
part: 07-security
chapter: 1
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
- spring-security
---

# Spring Security 7 Architecture

> **Status:** outline — structure only, no verified claims yet.
> Author this chapter via `meta/authoring-protocol.md` (research packet → draft → independent verification).

## 1. Why it matters / mental model

- **Why it matters:** security defaults change between major versions; misunderstanding filter ordering, authentication, and authorization leads to open endpoints or broken logins.
- **Mental model:** Servlet filter chain → `SecurityFilterChain` → authentication filters/manager/provider → `SecurityContext` → authorization managers/expression handlers → method security; defense in depth around controllers/services.
- **Learning outcomes:** configure filter chains/matchers; explain authentication/authorization flow; manage context/session/CSRF/CORS; enable method security; test security rules.
- **Prerequisites / artifact:** Spring Boot/MVC, HTTP/session basics; lab with multiple filter chains, form/basic auth, roles, CSRF, and MockMvc security tests.

## 2. How it works (deep dive)

- `springSecurityFilterChain`/`DelegatingFilterProxy`, filter ordering, request matchers, multiple `SecurityFilterChain` `@Order` chains, permitAll/authenticated/denyAll.
- Authentication architecture: `Authentication`, `AuthenticationManager`/`ProviderManager`, `AuthenticationProvider`, `UserDetailsService`/`PasswordEncoder`, `SecurityContextHolder`/repository, anonymous/anonymous auth.
- Authorization: `AuthorizationManager`, request authorization, method security (`@EnableMethodSecurity`, `@PreAuthorize`/`@PostAuthorize`/`@PreFilter`/`@PostFilter`), `PermissionEvaluator`.
- Session/state: session fixation, concurrent sessions, remember-me, CSRF tokens, CORS integration, logout handlers, exception translation (401/403 entry points).
- Servlet vs reactive differences; Boot auto-configuration and property/bean overrides; custom DSL lambdas in Security 7.
- Security 7 API changes/removals; verify via migration/release notes.
- Observability/testing: security events/logging, MockMvc `@WithMockUser`/SecurityMockMvcRequestPostProcessors, request post-processors, integration tests.

## 3. Modern usage (java 25 / spring-boot 4.2.1 / spring-security=7.2.1)

- **Version-pinned setup:** Boot 4.2.1, Spring Security 7.2.1, Java 25; `spring-boot-starter-security`, MVC test security support.
- **Guided labs:** configure two ordered filter chains (API vs admin); form/basic login; role-protected endpoints; CSRF/CORS test; method security test with MockMvc.
- **Best practices:** deny by default; least privilege; explicit matcher ordering; stateless API vs session web profiles; test 401/403 paths; avoid custom filter hacks.
- **Code module (planned):** `code/java-spring-security-architecture/` — not written.

## 4. What changed, deprecated, or removed

- Spring Security 7 removed/deprecated APIs, lambda DSL changes, authorization manager defaults, path matcher changes (PathPattern/HandlerMappingIntrospector removal impact).
- Boot 4 security auto-configuration/property changes and starter/module packaging.
- Verify OAuth2/resource-server changes relevant to chapter 02.

## 5. Alternatives and trade-offs

- **Session vs stateless token auth:** sessions simplify browser apps/revocation; stateless JWT scales horizontally but needs key/revocation design.
- **Filter-chain security vs method security:** URL rules are coarse/central; method rules are domain-specific; often combine both.
- **Custom filter vs built-in filter/DSL:** built-ins handle edge cases; custom filters risk ordering/vulnerabilities.
- **Deny-by-default vs explicit permitAll list:** deny-by-default is safer; maintain explicit public allowlist.
- **When not to hand-roll security:** use Spring Security filters/managers rather than custom auth parsing unless integrating a specific protocol.

## 6. Decision guide

| Situation | Prefer | Avoid / note |
|---|---|---|
| Public REST API | Stateless filter chain + OAuth2/JWT resource server | Session defaults leaking state |
| Browser form app | Session + CSRF + login/logout configuration | Disabling CSRF globally for convenience |
| URL-level access rules | `SecurityFilterChain` + `authorizeHttpRequests` | Scattered custom filters |
| Fine-grained business permission | Method security/`AuthorizationManager` | Huge URL matcher lists |
| Admin vs public chains | Ordered multiple `SecurityFilterChain` beans | One monolithic chain with fragile order |

## 7. Production checklist

- [ ] Deny-by-default rules; explicit public endpoints; matcher order tested.
- [ ] Password encoder configured; no plaintext/default passwords.
- [ ] CSRF/CORS/session policy appropriate to API vs browser profile.
- [ ] Security headers/logging/events reviewed; failed auth monitored.
- [ ] MockMvc/integration tests cover 401/403 and public/protected routes.

## 8. Pitfalls

1. **Permit-all accidental rule** — broad matcher opens endpoints; review matcher order and wildcards.
2. **CSRF disabled for browser sessions** — state-changing requests vulnerable; disable only for stateless token APIs.
3. **Wrong filter-chain order** — more specific chain shadowed; use `@Order` and tests.
4. **Protecting controller but not service path** — alternate entry points bypass checks; use defense in depth.
5. **Assuming method security enabled by default** — enable `@EnableMethodSecurity` (or Boot configuration) and test.

## 9. Verified example

Path: `code/` — not written yet.

- **Planned lab:** two security chains, in-memory/DB users, role rules, method security, CSRF/CORS checks, MockMvc 401/403/200 tests.
- **Evidence required at verification:** Gradle test output, MockMvc security assertions, and Spring Security 7.2 citations.

## 10. Self-check

1. How does a request flow through the Spring Security filter chain?
2. What roles do authentication manager, provider, and `SecurityContext` play?
3. When do you use URL rules versus method security?
4. Why is CSRF needed for session-based apps but not stateless bearer-token APIs?

## 11. Sources

- **Target official sources:** Spring Security 7.2 reference (servlet architecture, authentication, authorization, method security, CSRF/CORS, testing), Spring Boot 4.2 security docs, Spring Security 7 migration notes.
- **Volume books:** Spring Security in Action 2e; API Security in Action.
- **Packet plan:** create `sources/excerpts/07-spring-security-7-architecture.md` with official excerpts and book locators.

## 12. Changelog

- 2026-12-17: created (outline).
- 2026-12-22: detailed chapter-specific outline added (plan only, no verified claims).
