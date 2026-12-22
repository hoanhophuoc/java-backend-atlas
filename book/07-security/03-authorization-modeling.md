---
id: 07.authorization-modeling
title: 'Authorization: Roles, Scopes, and ABAC'
part: 07-security
chapter: 3
level: senior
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
- authorization
---

# Authorization: Roles, Scopes, and ABAC

> **Status:** outline — structure only, no verified claims yet.
> Author this chapter via `meta/authoring-protocol.md` (research packet → draft → independent verification).

## 1. Why it matters / mental model

- **Why it matters:** broken access control is a top API risk; coarse roles fail multi-tenant/ownership rules and cause IDOR/data leaks.
- **Mental model:** authorization = policy (who can do what to which resource under which context); roles/scopes/attributes feed request and method authorization and domain permission checks.
- **Learning outcomes:** model roles/scopes/ABAC; enforce object/tenant ownership; use Spring method security/permission evaluators; test authorization boundaries.
- **Prerequisites / artifact:** chapter 01–02 security; lab with role + ownership + tenant rules and negative security tests.

## 2. How it works (deep dive)

- Access control models: RBAC, ABAC, ReBAC/relationship basics, scopes vs roles vs permissions; least privilege and separation of duties.
- Spring request authorization: `AuthorizationManager`, `SecurityFilterChain` matchers, authorities/scopes mapping from JWT.
- Method security: `@EnableMethodSecurity`, `@PreAuthorize`, `@PostAuthorize`, `@PreFilter`, `@PostFilter`, SpEL pitfalls, `PermissionEvaluator`/custom `AuthorizationManager` beans.
- Domain object authorization: checking resource ownership/tenant before returning/mutating; avoiding IDOR; repository-level tenant filters.
- Multi-tenancy: tenant context from token/header, isolation models (schema/row/DB), cross-tenant query protection, admin impersonation/audit.
- Policy design: central policy service vs annotations, permission naming, deny precedence, data filtering vs endpoint blocking, caching decisions.
- Security testing: positive/negative cases per role/tenant/resource, MockMvc `@WithMockUser`/`jwt()` claims, property-based access tests.
- Auditing/observability: authorization denials, audit logs, avoiding sensitive data leaks in errors/ProblemDetail.

## 3. Modern usage (java 25 / spring-boot 4.2.1 / spring-security=7.2.1)

- **Version-pinned setup:** Boot 4.2.1, Spring Security 7.2.1, Java 25; JWT authorities/claims; MockMvc security tests.
- **Guided labs:** role + ownership rules on book review API; custom authorization manager/permission evaluator; tenant-scoped repository; 401/403/404 IDOR tests; method security audit.
- **Best practices:** deny by default; check ownership at query/service layer; return 404 vs 403 intentionally; map claims carefully; test cross-tenant access; audit admin actions.
- **Code module (planned):** `code/java-authorization/` — not written.

## 4. What changed, deprecated, or removed

- Spring Security 7 authorization manager/method security APIs, SpEL/annotation changes, deprecated access decision voters.
- Path matcher/dispatcher changes affecting URL authorization; verify migration notes.
- OAuth2 scopes/authorities mapping changes in Spring Security 7.

## 5. Alternatives and trade-offs

- **RBAC vs ABAC/ReBAC:** RBAC is simple/static; ABAC/ReBAC handles context/relationships at higher complexity/query cost.
- **URL-based vs method/domain checks:** URL checks are coarse; domain checks protect alternate paths and object ownership.
- **Annotations vs central policy engine:** annotations are close to code/testable; policy engine centralizes rules but adds service/latency.
- **Return 403 vs 404 for unauthorized resource:** 403 is explicit; 404 hides existence; choose and document consistent policy.
- **When not to use SpEL-heavy expressions:** complex rules in strings are hard to test/refactor; move to Java beans/services.

## 6. Decision guide

| Situation | Prefer | Avoid / note |
|---|---|---|
| Role gate on endpoint | Request/method authority check | Hiding business rules in URL only |
| User owns resource | Repository/domain ownership check | Assuming UI hides button |
| Multi-tenant data | Tenant-scoped query + context validation | Client-supplied tenant ID unchecked |
| Complex permission rule | Java `AuthorizationManager`/policy service | Huge SpEL expressions |
| Admin access | Explicit role + audit logging | Shared superuser bypass |

## 7. Production checklist

- [ ] Deny-by-default; every endpoint/resource has explicit authorization.
- [ ] Ownership/tenant filters enforced in queries/services, not only controllers.
- [ ] JWT claim-to-authority mapping validated and tested.
- [ ] Negative tests cover cross-user/cross-tenant/role/IDOR cases.
- [ ] Admin actions and denials audited without leaking sensitive data.

## 8. Pitfalls

1. **IDOR** — trusting path ID without ownership check; fetch scoped by user/tenant.
2. **Scopes/roles confusion** — treating OAuth scope as fine-grained permission; map deliberately.
3. **Method security not enabled** — annotations silently ignored; enable and test.
4. **Client-supplied tenant/role headers trusted** — spoofing; derive from verified token/context.
5. **SpEL injection/poor testability** — user input in expressions or untested rules; use beans and tests.

## 9. Verified example

Path: `code/` — not written yet.

- **Planned lab:** order/review API with role, ownership, tenant checks; custom `AuthorizationManager`; MockMvc/JWT tests for allowed/denied/cross-tenant/IDOR paths.
- **Evidence required at verification:** Gradle test output, negative security assertions, and official Spring Security citations.

## 10. Self-check

1. How do RBAC, ABAC, and relationship-based authorization differ?
2. Where should object ownership be enforced to avoid IDOR?
3. How do you map JWT claims/scopes to authorities safely?
4. When would you return 403 versus 404 for an unauthorized resource?

## 11. Sources

- **Target official sources:** Spring Security 7.2 authorization/method security reference, OAuth2 scopes docs, OWASP access-control guidance, Spring Boot 4.2 security docs.
- **Volume books:** Spring Security in Action 2e; API Security in Action; Designing Secure Software.
- **Packet plan:** create `sources/excerpts/07-authorization-modeling.md` with official excerpts and book locators.

## 12. Changelog

- 2026-12-17: created (outline).
- 2026-12-22: detailed chapter-specific outline added (plan only, no verified claims).
