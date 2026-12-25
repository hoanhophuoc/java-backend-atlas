---
id: 07.authorization-modeling
title: "Authorization: Roles, Scopes, and ABAC"
part: 07-security
chapter: 3
level: senior
status: verified
verified_at: "2026-12-23"
versions:
  java: "27"
  spring-framework: "7.1.1"
  spring-boot: "4.2.1"
  spring-security: "7.2.1"
sources:
  - id: owasp-authorization-cheat-sheet
    type: official
    locator: "OWASP Authorization Cheat Sheet"
    url: "https://cheatsheetseries.owasp.org/cheatsheets/Authorization_Cheat_Sheet.html"
  - id: owasp-top10-2025-a01
    type: official
    locator: "OWASP Top 10:2025 A01 Broken Access Control"
    url: "https://owasp.org/Top10/2025/A01_2025-Broken_Access_Control/"
  - id: spring-security-authorize-http-requests
    type: official
    locator: "Spring Security 7.2: Authorize HTTP Requests"
    url: "https://docs.spring.io/spring-security/reference/servlet/authorization/authorize-http-requests.html"
  - id: spring-security-method-security
    type: official
    locator: "Spring Security 7.2: Method Security"
    url: "https://docs.spring.io/spring-security/reference/servlet/authorization/method-security.html"
  - id: spring-security-jwt
    type: official
    locator: "Spring Security 7.2: OAuth 2.0 Resource Server JWT"
    url: "https://docs.spring.io/spring-security/reference/servlet/oauth2/resource-server/jwt.html"
  - id: spring-security-testing
    type: official
    locator: "Spring Security 7.2: Testing"
    url: "https://docs.spring.io/spring-security/reference/servlet/test/mockmvc/request-post-processors.html"
  - id: packet-07-authorization-modeling
    type: internal
    locator: "sources/excerpts/07-authorization-modeling.md"
prerequisites:
  - 07.spring-security-7-architecture
  - 07.authentication-sessions-jwt-oidc
related:
  - 07.owasp-backend-checklist
tags:
  - security
  - authorization
---

# Authorization: Roles, Scopes, and ABAC

> **TL;DR.** Enforce authorization on every request for the specific object, not only the endpoint. Use request rules for coarse gates, method security for business operations, and query/tenant scoping for ownership and isolation. Map validated JWT scopes/claims deliberately; do not trust client headers for tenant or role. Return 404 for resources outside the caller's tenant to avoid leaking existence, and 403 for known resources the caller may not modify. Test positive and negative paths per role, owner, tenant, and scope.

## 1. Why it matters / mental model

Broken Access Control is the first risk in OWASP Top 10:2025 [A01](https://owasp.org/Top10/2025/A01_2025-Broken_Access_Control/). A user who can read one book by ID can often read another tenant's book if the query trusts the path parameter. Role checks on controllers fail when another service method or endpoint reaches the same operation.

Mental model:

```text
validated JWT -> principal, authorities (roles, scopes), attributes (tenant)
request rules -> coarse gate (public, authenticated, admin, scope)
method rules  -> operation gate (role/bean check)
domain/query  -> object gate (tenant + owner + state) + data filter
decision      -> 200 / 403 known-but-forbidden / 404 out-of-scope
```

Authorization is a policy decision: subject attributes (user, roles, tenant, scope), object attributes (owner, tenant, status), and environment context (time, device) combine into allow/deny. OWASP describes RBAC, ABAC, and ReBAC and recommends attribute/relationship models when roles cannot express object or context rules [OWASP Authorization](https://cheatsheetseries.owasp.org/cheatsheets/Authorization_Cheat_Sheet.html).

## 2. How it works (deep dive)

**Models.** RBAC grants permissions through roles; ABAC evaluates attributes of subject, object, and environment against policies (OWASP cites NIST SP 800-162); ReBAC evaluates relationships between users and objects. Start with roles/scopes for coarse gates; add ownership, tenant, and state attributes for object-level rules. Avoid encoding every object permission as a static role or authority because authorities are application-wide and do not scale to per-object grants [Authentication Architecture](https://docs.spring.io/spring-security/reference/servlet/authentication/architecture.html).

**Deny by default and check every request.** OWASP recommends denying by default, justifying each granted permission, validating permissions on every request, and checking the specific object or function [OWASP Authorization](https://cheatsheetseries.owasp.org/cheatsheets/Authorization_Cheat_Sheet.html). In Spring Security, `authorizeHttpRequests` rules are evaluated in order; end with `denyAll()` or an explicit authenticated default. Public endpoints must be explicit.

**Request-level gates.** Use `requestMatchers` with `permitAll`, `authenticated`, `hasRole`, `hasAuthority`, or `.access(...)` with an `AuthorizationManager` [Authorize HTTP Requests](https://docs.spring.io/spring-security/reference/servlet/authorization/authorize-http-requests.html). `OAuth2AuthorizationManagers.hasScope("books:export")` checks a scope; `hasRole("ADMIN")` expects `ROLE_ADMIN`. Request rules are coarse: they see the path and principal, not the loaded object.

**Method-level gates.** `@EnableMethodSecurity` enables `@PreAuthorize`, `@PostAuthorize`, `@PreFilter`, and `@PostFilter` using `AuthorizationManager` [Method Security](https://docs.spring.io/spring-security/reference/servlet/authorization/method-security.html). Use `@PreAuthorize("hasRole('ADMIN')")` for role-only operations; use a bean call such as `@PreAuthorize("@bookPermission.canEdit(#id, #tenant, authentication)")` when the rule needs repository data or multiple attributes. `@PostAuthorize("returnObject.owner == authentication.name")` can check returned ownership; meta-annotations package reusable rules. Complex rules belong in tested Java beans rather than long SpEL strings.

**Object ownership and tenant isolation.** Do not fetch by ID and then check ownership only in the UI or controller. Scope queries by tenant (and owner where required) at the repository/domain boundary so a missed check returns no row. The lab's `BookStore.findForTenant(id, tenant)` filters by tenant; `BookController` loads tenant-scoped first, returning 404 for another tenant's book. A same-tenant non-owner gets 403 from method security when editing. This combination prevents IDOR and existence leaks. Production repositories should include tenant predicates in every query, including counts, exports, and batch operations.

**403 vs 404 policy.** Returning 403 for a resource outside the caller's tenant confirms that the ID exists; returning 404 hides existence and is common for cross-tenant access. Returning 404 can still be distinguished by timing in some systems; keep responses uniform and avoid revealing titles/details. Choose one documented policy: 404 for out-of-scope lookup, 403 for visible resources the caller cannot modify.

**Scopes, roles, and claims.** OAuth2 scopes express delegated client permissions; application roles express user roles; both become authorities on the `Authentication`. Map scopes with a controlled prefix and map roles only from validated claims [JWT](https://docs.spring.io/spring-security/reference/servlet/oauth2/resource-server/jwt.html). Do not accept a client-supplied `X-Tenant-Id` or role header as authoritative; derive tenant from a verified token/session attribute or a trusted gateway contract.

**Multi-tenancy.** Tenant context can come from a validated claim, subdomain resolved by trusted routing, or server-side session. Isolation can be row-level (`tenant_id` predicate), schema-per-tenant, or database-per-tenant; row-level requires every query path (including admin/export/search) to carry the predicate. Test cross-tenant reads, writes, deletes, lists, and exports. Admin impersonation needs explicit scope, audit logging, and expiry.

**Policy design and performance.** Central policy engines help large organizations but add a service dependency; annotations/beans are local, testable, and fast. Cache only stable decisions, never tenant/ownership decisions that can change quickly. Load object attributes once per request and reuse them; avoid repeated database calls inside SpEL.

**Auditing and tests.** Log authorization denials and admin actions with subject, tenant, action, resource ID, and outcome; do not log tokens or sensitive payloads [OWASP Authorization](https://cheatsheetseries.owasp.org/cheatsheets/Authorization_Cheat_Sheet.html). Test each rule with allowed and denied cases across roles, owners, tenants, scopes, and anonymous callers; include `@WithMockUser`, `.with(user(...))`, and real signed JWT tests.

## 3. Modern usage (Java 27 / Spring Boot 4.2.1 / Spring Security 7.2.1)

Request gates and method security:

```java
http.authorizeHttpRequests(authorize -> authorize
        .requestMatchers("/api/public/**").permitAll()
        .requestMatchers("/api/admin/**").hasRole("ADMIN")
        .requestMatchers("/api/export/**").access(hasScope("books:export"))
        .anyRequest().authenticated());

@PreAuthorize("hasRole('ADMIN')")
public void delete(String id, String tenant) { ... }

@PreAuthorize("@bookPermission.canEdit(#id, #tenant, authentication)")
public Book rename(String id, String title, String tenant) { ... }
```

Permission bean for ownership/role ABAC-style checks:

```java
@Component("bookPermission")
public class BookPermission {
    private final BookStore store;

    public boolean canEdit(String id, String tenant, Authentication authentication) {
        return store.findForTenant(id, tenant)
                .map(book -> book.owner().equals(authentication.getName())
                        || authentication.getAuthorities().stream()
                                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN")))
                .orElse(false);
    }
}
```

Tenant-scoped controller read/write:

```java
@GetMapping("/books/{id}")
Book get(@PathVariable String id, Authentication authentication) {
    return books.find(id, tenant(authentication)); // throws 404 when out of tenant
}

@PutMapping("/books/{id}")
Book rename(@PathVariable String id, @Valid @RequestBody UpdateBookRequest request,
        Authentication authentication) {
    String tenant = tenant(authentication);
    books.find(id, tenant); // 404 before method security
    return books.rename(id, request.title().trim(), tenant);
}
```

`tenant(authentication)` extracts the tenant from the validated `JwtAuthenticationToken`; it throws `AccessDeniedException` if the claim is absent. In production, reject tokens without the required tenant claim at the decoder/converter or return 403 consistently.

## 4. Latest capabilities in the pinned version (current APIs only)

- Spring Security 7.2 `authorizeHttpRequests` with `AuthorizationManager`-backed `hasRole`, `hasAuthority`, and `OAuth2AuthorizationManagers.hasScope` [Authorize HTTP Requests](https://docs.spring.io/spring-security/reference/servlet/authorization/authorize-http-requests.html).
- `@EnableMethodSecurity` with pre/post annotations, bean calls in SpEL, and `@PostAuthorize` ownership checks [Method Security](https://docs.spring.io/spring-security/reference/servlet/authorization/method-security.html).
- `JwtAuthenticationConverter` claim mapping and `SCOPE_` authorities [JWT](https://docs.spring.io/spring-security/reference/servlet/oauth2/resource-server/jwt.html).
- Spring Security test support (`@WithMockUser`, `.with(user(...))`, `.with(jwt())`, `.with(csrf())`) [Testing](https://docs.spring.io/spring-security/reference/servlet/test/mockmvc/request-post-processors.html).

## 5. Alternatives and trade-offs

- **RBAC vs ABAC/ReBAC:** RBAC is simple and fast for static job roles; ABAC/ReBAC handle tenant/ownership/context at higher policy and query cost.
- **Request rules vs method/domain rules:** request rules are central but object-blind; domain/query rules protect alternate callers and ownership. Use both.
- **403 vs 404 for unauthorized resources:** 403 is explicit and easier to debug; 404 hides existence across tenants. Pick and document a consistent policy.
- **Annotations/beans vs central policy engine:** local beans are testable and low-latency; a central engine centralizes policy across services but adds network dependency and failure modes.
- **Row-level vs schema/database per tenant:** row-level is cheaper to operate and needs rigorous query predicates; database/schema isolation gives stronger separation at higher cost.
- **Scope-only vs roles+scopes:** scopes model delegated client access; roles model user duties; map both but do not overload one for the other.

## 6. Decision guide

| Situation | Prefer | Avoid / note |
|---|---|---|
| Coarse endpoint gate | Request matcher `hasRole`/`hasScope` | Only method annotations with public URL |
| Business operation permission | `@PreAuthorize` bean check | Large untested SpEL strings |
| Ownership rule | Tenant-scoped fetch + owner/method check | Checking owner only after returning data |
| Multi-tenant query | Tenant predicate in query/service | Client-supplied tenant header |
| Resource outside caller's tenant | 404 uniform response | Detailed error revealing existence |
| Known resource, caller cannot modify | 403 | Silent success or 200 with fake body |

## 7. Production checklist

- [ ] Every endpoint has an explicit allow/deny rule; unmatched paths are denied.
- [ ] Ownership/tenant predicates are enforced in query/service layers, including exports and batches.
- [ ] JWT claim-to-authority mapping is minimal and tested; client headers are not trusted for tenant/role.
- [ ] Negative tests cover anonymous, wrong role, wrong scope, cross-tenant read/write/delete/list, and non-owner edit.
- [ ] 403/404 policy is documented; errors do not leak sensitive attributes.
- [ ] Admin actions and denials are audited without tokens or personal data.

## 8. Pitfalls

1. **IDOR:** fetching by ID without tenant/ownership scope; always query scoped or check ownership in the domain.
2. **Confusing scopes with roles:** a scope for one client does not grant every user role; map both deliberately.
3. **Method security disabled:** `@PreAuthorize` is ignored without `@EnableMethodSecurity`; add a denied-path test.
4. **Trusting client-supplied tenant/role headers:** spoofable; derive from validated credentials or trusted gateway context.
5. **Swallowing `AccessDeniedException`:** turns 403 into 500; rethrow or remove catch-all advice.
6. **Object checks only in controllers:** alternate service entry points bypass them; enforce at service/query layers too.

## 9. Verified example

`code/java-security/` uses Spring Security 7.2.1 with JWT roles/scopes, method security, and tenant/owner rules.

- `AuthorizationTest` (7 tests):
  - `listIsScopedToOneTenant`: `acme` list contains `Effective Java` and `Clean Code` but not the `globex` book.
  - `crossTenantLookupReturns404InsteadOfLeakingExistence`: `acme` user requesting `b3` gets 404 ProblemDetail `book-not-found`.
  - `sameTenantOtherUserCanReadButCannotEdit`: `bob` reads `b1` (200) but PUT returns 403.
  - `ownerAndAdminCanEditOwnedBook`: `alice` (owner) and `root` (ADMIN) update `b1` (200), with the title restored for later tests.
  - `methodSecurityRequiresAdminRoleForDelete`: USER delete returns 403; ADMIN delete returns 204 and a later GET returns 404.
  - `exportEndpointRequiresScope`: token without `books:export` gets 403; token with it gets 200.
  - `adminWebEndpointRequiresAdminRole`: USER `/app/admin` 403; ADMIN 200.
- `SecurityArchitectureTest` verifies request-level role gates and browser rules; `OwaspChecklistTest` verifies safe 400/500 ProblemDetail behavior.

Run:

```bash
cd code/java-security
./gradlew --no-daemon test build
```

The module passes 38 tests.

## 10. Self-check

1. How do RBAC, ABAC, and ReBAC differ, and when is each appropriate?
2. Why must ownership/tenant checks live in the query/service layer?
3. How do you map JWT scopes/roles to authorities without granting excessive access?
4. When should an API return 403 versus 404 for an unauthorized resource?
5. Why should a controller advice rethrow `AccessDeniedException`?

## 11. Sources

| # | Source | Type | Used for | Verified |
|---|---|---|---|---|
| 1 | [OWASP Authorization Cheat Sheet](https://cheatsheetseries.owasp.org/cheatsheets/Authorization_Cheat_Sheet.html) | official | Least privilege, deny by default, RBAC/ABAC/ReBAC, IDOR, tests, logging | 2026-12-23 |
| 2 | [OWASP Top 10:2025 A01 Broken Access Control](https://owasp.org/Top10/2025/A01_2025-Broken_Access_Control/) | official | Access-control risk and server-side enforcement | 2026-12-23 |
| 3 | [Spring Security 7.2 Authorize HTTP Requests](https://docs.spring.io/spring-security/reference/servlet/authorization/authorize-http-requests.html) | official | Request matchers, `hasRole`, `hasScope`, `access` | 2026-12-23 |
| 4 | [Spring Security 7.2 Method Security](https://docs.spring.io/spring-security/reference/servlet/authorization/method-security.html) | official | `@EnableMethodSecurity`, pre/post annotations, bean calls, `@PostAuthorize` ownership | 2026-12-23 |
| 5 | [Spring Security 7.2 OAuth 2.0 Resource Server JWT](https://docs.spring.io/spring-security/reference/servlet/oauth2/resource-server/jwt.html) | official | scope/claim authority mapping | 2026-12-23 |
| 6 | [Spring Security 7.2 Testing](https://docs.spring.io/spring-security/reference/servlet/test/mockmvc/request-post-processors.html) | official | Security MockMvc test helpers | 2026-12-23 |
| 7 | `sources/excerpts/07-authorization-modeling.md` | internal | Packet excerpts and lab evidence | 2026-12-23 |

## 12. Changelog

- 2026-12-17: created (outline).
- 2026-12-22: detailed outline added.
- 2026-12-23: migrated outline to Java 27 / Spring Boot 4.2.1 latest-only coverage.
- 2026-12-23: authored and verified with packet, lab (`code/java-security/`), and verification record.
