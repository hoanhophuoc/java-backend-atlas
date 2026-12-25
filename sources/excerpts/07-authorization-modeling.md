---
id: packet.07.authorization-modeling
chapter: 07.authorization-modeling
created: 2026-12-23
updated: 2026-12-23
versions: { java: "27", spring_framework: "7.1.1", spring_boot: "4.2.1", spring_security: "7.2.1" }
status: complete
---

# Research Packet: Authorization: Roles, Scopes, and ABAC

## Official excerpts (accessed 2026-12-23)

- OWASP Authorization Cheat Sheet — https://cheatsheetseries.owasp.org/cheatsheets/Authorization_Cheat_Sheet.html
  - Enforce least privilege horizontally and vertically; deny by default and justify every permission; validate permissions on every request; authorize the specific object/function, not only the resource type.
  - OWASP describes RBAC (roles and inherited permissions), ABAC (subject/object/environment attributes and policies; cites NIST SP 800-162), and ReBAC (relationships between users and objects); it recommends attribute/relationship models where RBAC cannot express dynamic context.
  - Implement access control checks on every request for the specific object; handle failed checks safely; log authorization events without excessive sensitive data; create unit and integration tests for authorization logic.
- OWASP Top 10:2025 A01 Broken Access Control — https://owasp.org/Top10/2025/A01_2025-Broken_Access_Control/
  - Broken Access Control is the first risk in the 2025 Top 10; server-side enforcement is required because client-side controls can be bypassed.
- Spring Security 7.2 Authorize HTTP Requests — https://docs.spring.io/spring-security/reference/servlet/authorization/authorize-http-requests.html
  - `authorizeHttpRequests` matches requests and applies authorization rules; `.requestMatchers(...).hasRole(...)`, `hasAuthority(...)`, and `.access(...)` accept `AuthorizationManager` instances. `OAuth2AuthorizationManagers.hasScope("...")` checks a scope.
- Spring Security 7.2 Method Security — https://docs.spring.io/spring-security/reference/servlet/authorization/method-security.html
  - `@EnableMethodSecurity` activates `@PreAuthorize`/`@PostAuthorize`/`@PreFilter`/`@PostFilter` using `AuthorizationManager`; SpEL can call custom beans; `@PostAuthorize` can check returned ownership (`returnObject.owner == authentication.name`). A custom `AuthorizationManager<MethodInvocation>` can be registered with method interceptors.
- Spring Security 7.2 OAuth 2.0 Resource Server JWT — https://docs.spring.io/spring-security/reference/servlet/oauth2/resource-server/jwt.html
  - Scopes map to `SCOPE_` authorities; `JwtAuthenticationConverter` and `JwtGrantedAuthoritiesConverter` map claims to authorities; authorization rules should not assume a claim is trustworthy unless the token was validated first.

## Lab evidence (`code/java-security/`, 2026-12-23)

- `AuthorizationTest` (7 tests): list is tenant-scoped (`acme` cannot see `globex` book); cross-tenant lookup returns 404 ProblemDetail; same-tenant user can read but cannot edit another owner's book (403); owner and ADMIN can edit; method security requires ADMIN for delete (USER 403, ADMIN 204 then 404); `/api/export/books` requires `books:export` scope (403 without, 200 with); `/app/admin` requires ADMIN role.
- `BookPermission` bean evaluates owner/ADMIN at method security; `SecurityConfig` maps `/api/admin/**` to `hasRole("ADMIN")` and `/api/export/**` to `hasScope("books:export")`; `BookStore` queries filter by tenant before returning data; `BookController` returns 404 when a book is not in the caller's tenant.
