---
id: 07.threat-modeling
title: Threat Modeling for Backend Services
part: 07-security
chapter: 6
level: senior
status: outline
verified_at: null
versions:
  java: '25'
  spring-boot: 4.2.1
sources: []
prerequisites: []
related: []
tags:
- security
- threat-modeling
---

# Threat Modeling for Backend Services

> **Status:** outline — structure only, no verified claims yet.
> Author this chapter via `meta/authoring-protocol.md` (research packet → draft → independent verification).

## 1. Why it matters / mental model

- **Why it matters:** checklists miss system-specific abuse paths; threat modeling finds design-level risks before code and prioritizes mitigations.
- **Mental model:** assets/actors/trust boundaries → data-flow diagram → threats (STRIDE/abuse cases) → risk rating → mitigations → verification/owners → review.
- **Learning outcomes:** build a DFD; enumerate threats; rate risks; choose mitigations; write a threat model and integrate it into design review.
- **Prerequisites / artifact:** security chapters 01–04; lab with a REST/auth/payment threat model template and worked example.

## 2. How it works (deep dive)

- Scoping: system context, assets (data/keys/availability), actors (users/admins/services/attackers), assumptions/out-of-scope.
- Data-flow diagrams: external entities, processes, data stores, flows, trust boundaries; notation tips; decomposition levels.
- Threat enumeration: STRIDE (spoofing, tampering, repudiation, information disclosure, DoS, elevation), LINDDUN privacy, abuse cases/misuse stories, attack trees.
- Risk rating: likelihood × impact, DREAD/FAIR-style trade-offs (avoid false precision), business impact, prioritization.
- Mitigations: preventive/detective/corrective controls, defense in depth, secure defaults, compensating controls; mapping to OWASP/ASVS.
- Security architecture review: authn/authz boundaries, secrets/keys, data flows to third parties, logging/PII, supply chain, deployment/network.
- Verification and lifecycle: security tests, pentest/red team, threat model updates on architecture change, ownership/cadence.
- Worked examples: REST API with JWT/tenant data; payment/refund flow; file upload/SSRF; admin/impersonation.

## 3. Modern usage (general engineering)

- **Version-pinned setup:** use current OWASP/ASVS and STRIDE/privacy references; Spring Security/API examples aligned with chapters 01–04; no code required except DFD/diagram artifacts.
- **Guided labs:** draw DFD for book/order API; run STRIDE session; rate top 5 risks; write mitigation tickets and verification tests; review a second model.
- **Best practices:** include engineers/product/ops; focus on boundaries and data; keep model living; tie mitigations to tests/owners; avoid boiling the ocean.
- **Artifact (planned):** threat-model template, worked DFD/case study, risk register, review checklist — not written.

## 4. What changed, deprecated, or removed

- Update references when OWASP/ASVS/STRIDE/privacy guidance or pinned Spring security architecture changes.
- Refresh worked examples when auth/API/data-flow patterns change in the pinned stack.
- Keep framework-agnostic principles stable; mark version-specific controls clearly.

## 5. Alternatives and trade-offs

- **Threat modeling vs checklist/pen test:** modeling finds design flaws; checklists cover known classes; tests/pentests verify implementation; combine.
- **STRIDE vs abuse cases:** STRIDE structures technical threats; abuse cases capture attacker goals/business abuse; both add value.
- **Formal vs lightweight modeling:** formal gives rigor for high-risk systems; lightweight whiteboard sessions fit sprint cadence.
- **Central security team vs team-owned models:** team ownership scales; central review ensures consistency/high-risk oversight.
- **When to model:** new system/public API/payment/PII/architecture change; skip only for trivial low-risk changes.

## 6. Decision guide

| Situation | Prefer | Avoid / note |
|---|---|---|
| New public API or auth flow | Threat model before implementation | Security review only at release |
| Third-party integration | Trust boundary/data-flow exercise | Assuming vendor handles all risk |
| High-impact payment/PII flow | Formal model + expert review + tests | Checklist-only sign-off |
| Architecture change | Update model + retest mitigations | Stale threat model |
| Low-risk internal tweak | Lightweight abuse-case check | Heavy ceremony that blocks delivery |

## 7. Production checklist

- [ ] Assets, actors, trust boundaries, and assumptions documented.
- [ ] Threats linked to mitigations, owners, and verification tests.
- [ ] High/medium risks tracked to closure in backlog/risk register.
- [ ] Security controls verified by tests/pentest/monitoring.
- [ ] Threat model reviewed on architecture change with date/version.

## 8. Pitfalls

1. **Boiling the ocean** — modeling every detail stalls; focus on high-value assets/boundaries.
2. **No trust boundaries** — threats stay hidden; draw explicit boundaries and data flows.
3. **Threat list without owners/tests** — reports don't reduce risk; track mitigations and verification.
4. **Stale model after architecture drift** — new queues/services/third parties untracked; review/update.
5. **Ignoring insider/abuse/availability threats** — focusing only on external attackers; include repudiation/DoS/business abuse.

## 9. Verified example

Path: `code/` — not written yet.

- **Planned artifact:** worked threat model (DFD, STRIDE table, risk ratings, mitigations/tests) for a sample tenant REST service; reusable template and review checklist.
- **Evidence required at verification:** complete artifact reviewed against official threat-modeling/OWASP references and cross-checked with implementation controls.

## 10. Self-check

1. What are the core elements of a data-flow diagram for threat modeling?
2. How does STRIDE help enumerate threats?
3. How do you prioritize threats and link mitigations to tests?
4. When should a threat model be updated?

## 11. Sources

- **Target official sources:** OWASP Threat Modeling/ASVS/Cheat Sheets, STRIDE/security architecture references, Spring Security 7.2 docs for mitigation examples.
- **Volume books:** Designing Secure Software; API Security in Action; Spring Security in Action 2e; Alice and Bob.
- **Packet plan:** create `sources/excerpts/07-threat-modeling.md` with official excerpts and book locators.

## 12. Changelog

- 2026-12-17: created (outline).
- 2026-12-22: detailed chapter-specific outline added (plan only, no verified claims).
