---
id: packet.07.threat-modeling
chapter: 07.threat-modeling
created: 2026-12-23
updated: 2026-12-23
versions: { java: "27", spring_framework: "7.1.1", spring_boot: "4.2.1", spring_security: "7.2.1" }
status: complete
---

# Research Packet: Threat Modeling for Backend Services

## Official excerpts (accessed 2026-12-23)

- OWASP Threat Modeling Cheat Sheet — https://cheatsheetseries.owasp.org/cheatsheets/Threat_Modeling_Cheat_Sheet.html
  - Threat modeling is a structured, repeatable process to model a system from a security perspective, identify applicable threats, and determine responses. The four questions (Threat Modeling Manifesto) are: What are we working on? What can go wrong? What are we going to do about it? Did we do a good enough job?
  - The cheat sheet's four steps are application decomposition, threat identification and ranking, mitigations, and review/validation. Data-flow diagrams (DFDs) are common for system modeling and should show trust boundaries, data flows, data stores, processes, and external entities.
  - STRIDE prompts: Spoofing (authentication), Tampering (integrity), Repudiation (accounting), Information Disclosure (confidentiality), Denial of Service (availability), Elevation of Privileges (authorization). Other techniques include attack trees, misuse/abuse cases, LINDDUN (privacy), PASTA, OCTAVE, and VAST; choose based on scope.
  - Every threat needs a response: mitigate, eliminate, transfer (document residual risk/owner), or accept. Review asks whether the DFD is accurate, threats are identified, responses are agreed, mitigations reduce risk acceptably, the model is documented/accessible, and mitigations can be tested/measured.
- OWASP Threat Modeling Process — https://owasp.org/www-community/Threat_Modeling_Process
  - OWASP's process covers identifying security objectives, application overview, decomposing the application, identifying threats, and identifying mitigations.
- OWASP Top 10:2025 A06 Insecure Design — https://top10.owasp.org/2025/A06_2025-Insecure_Design/
  - Secure design uses threat modeling, secure design patterns, reference architectures, and secure development lifecycle practices as part of design activities.
- OWASP Top 10:2025 A01 Broken Access Control — https://owasp.org/Top10/2025/A01_2025-Broken_Access_Control/
  - Access control must be enforced server-side; threat models should map trust boundaries around authentication, authorization, tenant data, and admin paths.
- Spring Security 7.2 Architecture — https://docs.spring.io/spring-security/reference/servlet/architecture.html
  - `FilterChainProxy` selects the first matching `SecurityFilterChain`; `ExceptionTranslationFilter` handles authentication/access-denied exceptions; filter chains and method security enforce controls that threat models can map to components.
- OWASP ASVS 5.0.0 — https://asvs.owasp.org/
  - ASVS provides verification requirements organized by chapter; use its chapters to link threat mitigations to testable controls.

## Lab evidence (`code/java-security/`, 2026-12-23)

- `threat-model/book-api-threat-model.md` contains scope/assets/actors/assumptions, a data-flow diagram with an explicit `TRUST BOUNDARY`, a STRIDE table, and a risk register `R-01`–`R-07`; each row includes likelihood, impact, response, mitigation, owner, and verification test.
- `ThreatModelTest` (3 tests): model contains scope, trust boundary, and all six STRIDE categories; every risk row has at least 9 columns and non-blank fields through verification; every backticked verification test class exists in the lab (`SecurityArchitectureTest`, `AuthenticationTest`, `AuthorizationTest`, `OwaspChecklistTest`, `CryptographyTest`, `ThreatModelTest`).
