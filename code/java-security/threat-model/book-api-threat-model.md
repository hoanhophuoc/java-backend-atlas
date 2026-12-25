# Threat Model: Book API (Volume 07 Lab)

## 1. Scope, assets, actors, assumptions

- **Assets:** bearer JWTs, session cookies, tenant book data, signing keys, database credentials, audit logs.
- **Actors:** anonymous user, tenant user, tenant admin, platform admin, identity provider, operations engineer.
- **Assumptions:** TLS terminates before the service; the identity provider signs tokens; the database enforces uniqueness.
- **Out of scope:** physical access to the data center and identity-provider compromise.

## 2. Data-flow diagram

```text
[Browser / mobile client]
        |  (1) HTTPS: credentials or bearer JWT
        v
========== TRUST BOUNDARY: public network / service edge ==========
[Spring Security filter chains] --> [REST controllers]
        |                                  |
        | (2) validated principal         | (3) tenant-scoped queries
        v                                  v
[Identity provider / JWKS]        [Book service] --(4)--> [H2/SQL database]
                                           |
                                           +--(5)--> [Secrets manager / KMS]
```

## 3. STRIDE threats and risk register

| ID | STRIDE | Threat | Likelihood | Impact | Response | Mitigation | Owner | Verification |
|---|---|---|---|---|---|---|---|---|
| R-01 | Spoofing | Forged JWT or session cookie impersonates a user | Medium | High | Mitigate | Validate signature, issuer, audience, expiry; short-lived tokens; HttpOnly/Secure session cookie | Backend team | `AuthenticationTest` |
| R-02 | Tampering | User edits another tenant's book or changes a role claim | High | High | Mitigate | Tenant-scoped queries; signature validation; ownership checks with method security | Backend team | `AuthorizationTest` |
| R-03 | Repudiation | Admin deletes a book without an audit trail | Medium | Medium | Mitigate | Log security events with subject/tenant; do not log tokens or secrets | Platform team | `ThreatModelTest` |
| R-04 | Information disclosure | Error or actuator response leaks stack traces, secrets, or cross-tenant data | Medium | High | Mitigate | Generic ProblemDetail 500; restrict actuator exposure; deny cross-tenant lookups with 404 | Backend team | `OwaspChecklistTest` |
| R-05 | Denial of service | Password guessing, huge payloads, or SSRF to metadata endpoint | Medium | High | Mitigate | Rate limits at edge; validation limits; URL allowlist and no redirects | Platform team | `OwaspChecklistTest` |
| R-06 | Elevation of privilege | Member calls admin endpoint or misuses OAuth scope | Medium | High | Mitigate | Deny-by-default rules; role/scope separation; method security; least-privilege clients | Backend team | `SecurityArchitectureTest` |
| R-07 | Information disclosure | AES-GCM nonce reuse or unrotated signing keys | Low | High | Mitigate | SecureRandom 96-bit nonces; key IDs; dual-key rotation window | Crypto owner | `CryptographyTest` |

## 4. Review and validation

Reviewed 2026-12-23 by the backend and platform teams. Every threat has an owner and a verification test. Review again when authentication, tenancy, or data flows change.
