---
id: 07.threat-modeling
title: Threat Modeling for Backend Services
part: 07-security
chapter: 6
level: senior
status: verified
verified_at: "2026-12-23"
versions:
  java: "27"
  spring-framework: "7.1.1"
  spring-boot: "4.2.1"
  spring-security: "7.2.1"
sources:
  - id: owasp-threat-modeling-cheat-sheet
    type: official
    locator: "OWASP Threat Modeling Cheat Sheet"
    url: "https://cheatsheetseries.owasp.org/cheatsheets/Threat_Modeling_Cheat_Sheet.html"
  - id: owasp-threat-modeling-process
    type: official
    locator: "OWASP Threat Modeling Process"
    url: "https://owasp.org/www-community/Threat_Modeling_Process"
  - id: owasp-top10-2025-a06
    type: official
    locator: "OWASP Top 10:2025 A06 Insecure Design"
    url: "https://top10.owasp.org/2025/A06_2025-Insecure_Design/"
  - id: owasp-top10-2025-a01
    type: official
    locator: "OWASP Top 10:2025 A01 Broken Access Control"
    url: "https://owasp.org/Top10/2025/A01_2025-Broken_Access_Control/"
  - id: spring-security-architecture
    type: official
    locator: "Spring Security 7.2: Servlet Architecture"
    url: "https://docs.spring.io/spring-security/reference/servlet/architecture.html"
  - id: owasp-asvs
    type: official
    locator: "OWASP ASVS 5.0.0"
    url: "https://asvs.owasp.org/"
  - id: packet-07-threat-modeling
    type: internal
    locator: "sources/excerpts/07-threat-modeling.md"
prerequisites:
  - 07.owasp-backend-checklist
  - 07.authorization-modeling
related:
  - 07.cryptography-and-secrets
tags:
  - security
  - threat-modeling
---

# Threat Modeling for Backend Services

> **TL;DR.** Threat modeling is a repeatable design activity, not a one-time document: model the system with a data-flow diagram and trust boundaries, ask what can go wrong, choose responses (mitigate, eliminate, transfer, accept), and verify that the model and mitigations are sufficient. Use STRIDE prompts per element, prioritize with likelihood/impact, assign owners, and link every mitigation to an executable test. Revisit the model when architecture, data, actors, or dependencies change.

## 1. Why it matters / mental model

Insecure design is A06 in OWASP Top 10:2025; threat modeling is a core secure-design practice [A06 Insecure Design](https://top10.owasp.org/2025/A06_2025-Insecure_Design/). A team can pass a generic checklist and still miss an architecture-specific risk — a trust boundary where a gateway forwards unvalidated tenant headers, an internal admin endpoint exposed on the public listener, or a queue consumer that skips authorization. The model surfaces those risks before code exists and gives reviewers a shared map.

Four questions (Threat Modeling Manifesto, cited by OWASP) [Threat Modeling Cheat Sheet](https://cheatsheetseries.owasp.org/cheatsheets/Threat_Modeling_Cheat_Sheet.html):

1. What are we working on?
2. What can go wrong?
3. What are we going to do about it?
4. Did we do a good enough job?

Mental model:

```text
scope/assets/actors/assumptions
   -> DFD: external entities, processes, data stores, flows, TRUST BOUNDARIES
   -> threats per element/flow (STRIDE) + abuse cases
   -> risk register: likelihood, impact, response, mitigation, owner, verification test
   -> review/validation + re-model on change
```

## 2. How it works (deep dive)

**Step 1: Decompose and model.** OWASP's process starts with security objectives, an application overview, and decomposition [Threat Modeling Process](https://owasp.org/www-community/Threat_Modeling_Process). Describe scope, assets (books/tenant data, tokens, keys, admin functions), actors (anonymous, member, tenant admin, platform admin, operators, attackers), and assumptions (TLS terminates at a trusted proxy, JWT issuer is trusted, backups are encrypted). Draw a data-flow diagram with external entities, processes, data stores, data flows, and explicit trust boundaries [Threat Modeling Cheat Sheet](https://cheatsheetseries.owasp.org/cheatsheets/Threat_Modeling_Cheat_Sheet.html). A trust boundary is where data or control crosses between different trust levels — for example browser to API gateway, API to database, API to identity provider, or app to internal metadata service. Include admin/actuator paths, batch/export jobs, messaging, and third-party calls; these are often omitted and later become the weak path.

**Step 2: Identify threats and rank them.** Use STRIDE per element/flow [Threat Modeling Cheat Sheet](https://cheatsheetseries.owasp.org/cheatsheets/Threat_Modeling_Cheat_Sheet.html):

| STRIDE | Security property | Prompt for a backend service |
|---|---|---|
| Spoofing | Authentication | Can a caller forge a token/identity or replay a login? |
| Tampering | Integrity | Can input, stored data, or an outbound request be altered? |
| Repudiation | Accountability | Can an action happen without an attributable audit record? |
| Information Disclosure | Confidentiality | Can another tenant, a log, or an error reveal data? |
| Denial of Service | Availability | Can large inputs, expensive queries, or floods exhaust resources? |
| Elevation of Privileges | Authorization | Can a member reach admin/export or another tenant's object? |

Other techniques include attack trees, misuse/abuse cases, LINDDUN for privacy, PASTA, OCTAVE, and VAST; use what fits the scope [Threat Modeling Cheat Sheet](https://cheatsheetseries.owasp.org/cheatsheets/Threat_Modeling_Cheat_Sheet.html). Rank by likelihood and impact (for example high/medium/low), and record the rationale. Include both technical threats and business-logic abuse (quota bypass, price/quantity manipulation, approval bypass, mass export).

**Step 3: Choose responses and mitigations.** Every threat needs a response: mitigate (add a control), eliminate (remove the component/flow), transfer (insurance/contract/third party with documented residual risk), or accept (document owner and review date) [Threat Modeling Cheat Sheet](https://cheatsheetseries.owasp.org/cheatsheets/Threat_Modeling_Cheat_Sheet.html). Prefer prevention at the trust boundary: validate and authorize before crossing, use least privilege, segment networks, deny by default, and log decisions. Map mitigations to concrete components and owners. Examples for a book API: JWT validation at the API filter chain; tenant-scoped queries; method/owner checks; parameterized SQL; SSRF allowlist for outbound fetches; encryption/key management; rate limits; audit logs; safe error handling; restricted actuator exposure. Avoid "add a WAF" as the only response to broken access control; OWASP A01 requires server-side enforcement [A01](https://owasp.org/Top10/2025/A01_2025-Broken_Access_Control/).

**Step 4: Review and validate.** OWASP's review questions: is the DFD accurate, are threats identified, are responses agreed, do mitigations reduce risk acceptably, is the model documented/accessible, and can mitigations be tested/measured [Threat Modeling Cheat Sheet](https://cheatsheetseries.owasp.org/cheatsheets/Threat_Modeling_Cheat_Sheet.html). Link each mitigation to an automated test, a review checklist item, or an operational control. Use ASVS 5.0.0 requirements to deepen verification and record evidence [ASVS](https://asvs.owasp.org/). For Spring Security, map components to the filter chain and method security: `FilterChainProxy` selects the chain, `ExceptionTranslationFilter` turns denials into 401/403, and `@PreAuthorize` protects service methods [Spring Security Architecture](https://docs.spring.io/spring-security/reference/servlet/architecture.html).

**Keeping it alive.** Threat models age when new endpoints, data stores, integrations, tenants, or deployment topologies appear. Revisit on architecture changes, major feature additions, incidents, and at least once per release cycle; keep it in the repository near the service and reference it from design reviews. Time-box sessions (for example 60–90 minutes for a service) and invite engineering, operations, and product; a model that is never reviewed is shelfware.

**Common mistakes.** Starting from a feature list instead of data flows; forgetting trust boundaries; ignoring insider/admin/operator paths; treating the model as a security-team-only deliverable; recording threats without owners/tests; and claiming "we use Spring Security" as a complete mitigation.

## 3. Modern usage (Java 27 / Spring Boot 4.2.1 / Spring Security 7.2.1)

A compact threat-model artifact in the repository (`code/java-security/threat-model/book-api-threat-model.md`) contains:

```markdown
## Scope and assets
- Scope: book API, admin endpoints, export, tenant data, JWT auth...
## Data-flow diagram
```text
Browser/SPA --[HTTPS, JWT]--> (API Gateway)
                                     |
                            === TRUST BOUNDARY ===
                                     |
                               (Book API) --[HTTPS]--> (OIDC provider/JWKS)
                                 |    |
                        [SQL/TLS]    [allowlisted HTTPS]
                                 v    v
                           (Book DB) (External report service)
```
## STRIDE analysis
| Element | Threat | STRIDE | Likelihood | Impact | Response | Mitigation |
...
## Risk register
| ID | Threat | Likelihood | Impact | Response | Mitigation | Owner | Verification |
| R-01 | Token forgery/replay | ... | ... | Mitigate | JWT signature/iss/aud/exp checks | Platform | `AuthenticationTest` |
```

The lab's `book-api-threat-model.md` has DFD/TRUST BOUNDARY, STRIDE analysis, and risk register R-01–R-07 covering authentication, tenant/object authorization, admin method security, input/SQL injection, SSRF, crypto/secrets, and safe error handling. Each row names an owner and a verification test class.

## 4. Latest capabilities in the pinned version (current APIs only)

- OWASP Top 10:2025 A06 Insecure Design and A01 Broken Access Control guidance [A06](https://top10.owasp.org/2025/A06_2025-Insecure_Design/), [A01](https://owasp.org/Top10/2025/A01_2025-Broken_Access_Control/).
- OWASP Threat Modeling Cheat Sheet and Threat Modeling Process [Cheat Sheet](https://cheatsheetseries.owasp.org/cheatsheets/Threat_Modeling_Cheat_Sheet.html), [Process](https://owasp.org/www-community/Threat_Modeling_Process).
- OWASP ASVS 5.0.0 for verification requirements [ASVS](https://asvs.owasp.org/).
- Spring Security 7.2 filter chain and method security as concrete mitigation components [Architecture](https://docs.spring.io/spring-security/reference/servlet/architecture.html).
- Repository-as-code verification: tests read the threat-model artifact and assert required sections, risk fields, and that referenced test classes exist (see `ThreatModelTest`).

## 5. Alternatives and trade-offs

- **STRIDE vs LINDDUN/PASTA/OCTAVE/VAST:** STRIDE is developer-friendly for technical backend threats; LINDDUN focuses on privacy; PASTA is risk/attack-centric and heavier; OCTAVE is organizational; VAST scales threat modeling across many teams. Pick by scope and team.
- **Lightweight per-feature model vs full architecture model:** feature models are fast and actionable; architecture models catch cross-cutting flows. Start with a scope/DFD per service, use feature models for significant changes.
- **Manual artifact vs threat-modeling tools:** repository Markdown is reviewable and diffable with code; tools help diagrams/catalogs but can become stale if disconnected from code/tests.
- **Mitigate vs accept/transfer:** mitigation costs engineering; accept/transfer requires explicit owner and review date. Do not silently accept high risks.
- **Threat model before design vs security review at release:** before design prevents rework; release review catches gaps. Do both: lightweight model early, verification later.

## 6. Decision guide

| Situation | Action |
|---|---|
| New service or major feature | 60–90 min STRIDE session; DFD + trust boundaries + risk register |
| New external integration | Model outbound trust boundary: allowlist, auth, data minimization, SSRF |
| New admin/export endpoint | Revisit authorization/elevation threats and audit logging |
| Threat found | Assign response (mitigate/eliminate/transfer/accept), owner, test/review |
| Acceptance of residual risk | Record owner, rationale, review date, compensating controls |
| Incident or architectural change | Re-model affected flows and update tests |

## 7. Production checklist

- [ ] Scope, assets, actors, and assumptions are documented.
- [ ] DFD shows trust boundaries for browser, gateway, API, DB, identity provider, and outbound calls.
- [ ] STRIDE threats considered for each element/flow, including admin/actuator/tenant/export paths.
- [ ] Every risk has response, mitigation, owner, and verification (test/review/ops control).
- [ ] Residual/accepted risks have owners and review dates.
- [ ] Model is stored near code, reviewed in design changes, and referenced by tests.

## 8. Pitfalls

1. **No trust boundaries on the DFD:** threats at boundaries are missed; draw and label them explicitly.
2. **Threats without owners/tests:** the register becomes a wish list; link each to a test or operational check.
3. **Ignoring admin/actuator/tenant/export flows:** high-impact paths often omitted; include them in scope.
4. **Only technical threats:** business-logic abuse (quota, approval, pricing) matters; add misuse cases.
5. **One-time exercise:** stale models give false confidence; re-model on change and incidents.
6. **Mitigation equals framework name:** "we use Spring Security" is not a test; specify the exact control and verify it.

## 9. Verified example

`code/java-security/threat-model/book-api-threat-model.md` and `ThreatModelTest` verify the model.

- `ThreatModelTest` (3 tests):
  - `modelHasScopeTrustBoundaryAndStrideCategories`: file contains `Scope`, `TRUST BOUNDARY`, and all six STRIDE categories (`Spoofing`, `Tampering`, `Repudiation`, `Information Disclosure`, `Denial of Service`, `Elevation of Privileges`).
  - `everyRiskRowHasCompleteFields`: risk rows R-01–R-07 have at least 9 columns and non-blank ID/threat/likelihood/impact/response/mitigation/owner/verification.
  - `referencedVerificationTestsExist`: each backticked test class in the verification column exists as `src/test/java/bible/security/<Name>.java`; the model references `SecurityArchitectureTest`, `AuthenticationTest`, `AuthorizationTest`, `OwaspChecklistTest`, `CryptographyTest`, and `ThreatModelTest`.
- Risk register items:
  - R-01 token forgery/replay -> JWT validation and tests.
  - R-02 cross-tenant data access -> tenant-scoped store/controller and tests.
  - R-03 non-owner modification -> method security permission bean and tests.
  - R-04 admin/export abuse -> role/scope rules and method security tests.
  - R-05 SQL injection -> `JdbcClient` parameters and SQLi test.
  - R-06 SSRF/unsafe outbound fetch -> `UrlSafetyValidator` tests.
  - R-07 secret/data disclosure via errors/logs -> safe ProblemDetail and secret masking tests.

Run:

```bash
cd code/java-security
./gradlew --no-daemon test build
```

The module passes 38 tests.

## 10. Self-check

1. What are the four threat-modeling questions and four steps?
2. What is a trust boundary, and which boundaries does a typical Spring backend have?
3. What does each STRIDE category prompt you to check?
4. What makes a risk-register entry actionable?
5. How do you know the threat model is "good enough"?

## 11. Sources

| # | Source | Type | Used for | Verified |
|---|---|---|---|---|
| 1 | [OWASP Threat Modeling Cheat Sheet](https://cheatsheetseries.owasp.org/cheatsheets/Threat_Modeling_Cheat_Sheet.html) | official | Four questions/steps, DFD, STRIDE, responses, review criteria | 2026-12-23 |
| 2 | [OWASP Threat Modeling Process](https://owasp.org/www-community/Threat_Modeling_Process) | official | Security objectives, overview, decomposition, threats, mitigations | 2026-12-23 |
| 3 | [OWASP Top 10:2025 A06 Insecure Design](https://top10.owasp.org/2025/A06_2025-Insecure_Design/) | official | Threat modeling as secure design practice | 2026-12-23 |
| 4 | [OWASP Top 10:2025 A01 Broken Access Control](https://owasp.org/Top10/2025/A01_2025-Broken_Access_Control/) | official | Server-side access control across trust boundaries | 2026-12-23 |
| 5 | [Spring Security 7.2 Servlet Architecture](https://docs.spring.io/spring-security/reference/servlet/architecture.html) | official | Filter chain/exception translation mapping to mitigations | 2026-12-23 |
| 6 | [OWASP ASVS 5.0.0](https://asvs.owasp.org/) | official | Verification requirements for mitigations | 2026-12-23 |
| 7 | `sources/excerpts/07-threat-modeling.md` | internal | Packet excerpts and lab evidence | 2026-12-23 |

## 12. Changelog

- 2026-12-17: created (outline).
- 2026-12-22: detailed outline added.
- 2026-12-23: migrated outline to Java 27 / Spring Boot 4.2.1 latest-only coverage.
- 2026-12-23: authored and verified with packet, lab (`code/java-security/`), and verification record.
