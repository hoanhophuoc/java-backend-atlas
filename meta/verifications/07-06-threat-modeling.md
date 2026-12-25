---
chapter: 07.06-threat-modeling
verifier: independent researcher-web source check (fresh context)
date: 2026-12-23
result: pass
---

# Verification: Threat Modeling for Backend Services

## Claims checked

| # | Claim | Source | Match? |
|---|---|---|---|
| 1 | Threat Modeling Cheat Sheet: four questions (what are we working on, what can go wrong, what will we do, did we do well enough) and four steps (application decomposition, threat identification/ranking, mitigations, review/validation). | OWASP Threat Modeling Cheat Sheet | yes |
| 2 | DFDs with trust boundaries are the common modeling approach; STRIDE covers Spoofing, Tampering, Repudiation, Information Disclosure, Denial of Service, Elevation of Privileges; threat responses are mitigate, eliminate, transfer, accept. | OWASP Threat Modeling Cheat Sheet | yes |
| 3 | OWASP process covers security objectives, application overview, decomposition, threat identification, and mitigations; A06:2025 Insecure Design includes threat modeling as secure design. | OWASP Threat Modeling Process; OWASP Top 10:2025 A06 Insecure Design | yes |
| 4 | A01:2025 Broken Access Control requires server-side enforcement; ASVS 5.0.0 provides verifiable requirements for mitigations. | OWASP Top 10:2025 A01; OWASP ASVS 5.0.0 | yes |
| 5 | Spring Security FilterChainProxy/ExceptionTranslationFilter/method security map to concrete mitigation components. | Spring Security 7.2 Servlet Architecture | yes |
| 6 | Lab artifact book-api-threat-model.md includes scope, DFD/TRUST BOUNDARY, STRIDE table, risk register R-01–R-07 with owners/mitigations/verification; ThreatModelTest verifies sections, complete rows, and referenced test classes. | Local code/java-security/ test run | yes |

## Code and gates

- [x] Lab tests for this chapter pass on Java 27 / Spring Boot 4.2.1 (`code/java-security/`).
- [x] `./gradlew --no-daemon test build` in `code/java-security` — 38 tests, 0 failures.
- [x] All cited URLs returned HTTP 200 on 2026-12-23.
- [x] Repository gates run after bookkeeping update.

## Findings

Independent fresh-context verifier checked the claim list against public official sources and found no blocking errors. Corrections/caveats applied:
- `AuthorizationManager` "supersedes" the decision-manager/voter model (voters remain in an optional module); chapter wording uses "supersedes".
- Default headers include `Expires: 0`; chapter/packet include it.
- `NimbusJwtDecoder` trusts RS256 by default unless configured and default timestamp skew is 60 seconds; chapter 02 now states both.
- Spring's default delegating encoder is bcrypt and built-in Argon2 presets are below the OWASP 19 MiB minimum; chapter 05 now tells readers to configure Argon2id parameters explicitly (example constructor m=19456, t=2, p=1).
- OWASP recommends library-managed IV/nonce generation; chapter 05 says prefer it and generate a fresh 96-bit nonce when using JCA directly.
- JEP 527 hybrid TLS default is also backported to JDK 25; attributing the feature to Java 27 JEP 527 remains correct.

## Verdict

pass — chapter is authored from current-only evidence and marked `verified` with `verified_at: 2026-12-23`.
