---
chapter: 07.05-cryptography-and-secrets
verifier: independent researcher-web source check (fresh context)
date: 2026-12-23
result: pass
---

# Verification: Cryptography and Secrets Management

## Claims checked

| # | Claim | Source | Match? |
|---|---|---|---|
| 1 | DelegatingPasswordEncoder stores {id} prefixes, matches multiple formats, and upgradeEncoding identifies hashes needing rehash; default delegating encoder uses bcrypt. | Spring Security 7.2 Password Storage; DelegatingPasswordEncoder API | yes |
| 2 | OWASP password guidance: Argon2id minimum m=19 MiB, t=2, p=1; scrypt N=2^17,r=8,p=1 alternative; bcrypt cost >=10 with 72-byte limit; PBKDF2-HMAC-SHA-256 600,000+ iterations for FIPS; rehash on login; pepper outside DB. | OWASP Password Storage Cheat Sheet | yes |
| 3 | Argon2PasswordEncoder requires BouncyCastle; Spring 7.2 Argon2 presets are below the OWASP 19 MiB minimum and default factory is bcrypt; configure parameters explicitly for Argon2id policy. | Spring Security 7.2 Password Storage; independent verifier caveat | yes (chapter updated with caveat) |
| 4 | AES should be >=128 bits (ideally 256), secure mode; SecureRandom for keys/nonces/salts; IV/nonce uniqueness is required and libraries should generate them automatically; key IDs and rotation/lifecycle are required. | OWASP Cryptographic Storage Cheat Sheet; independent verifier nuance | yes (chapter notes library-managed nonce preference) |
| 5 | Secrets management uses central storage, least privilege, revocable secrets, automated rotation, and avoids env vars where feasible; Vault/KMS support leases/rotation/audit. | OWASP Secrets Management Cheat Sheet; Vault docs; AWS KMS overview | yes |
| 6 | JDK 27 JEP 527 adds hybrid TLS 1.3 key exchange with X25519MLKEM768 preferred by default; JDK 24 JEP 496/497 add ML-KEM/ML-DSA; JDK 25 JEP 510 finalizes KDF API; NIST FIPS 203/204/205 final published 2024-08-13. | JEP 527/496/497/510; NIST FIPS 203/204/205 final; Oracle JDK 27 providers | yes (JEP 527 hybrid default also noted as backported to JDK 25; JDK 27 attribution remains correct) |
| 7 | Lab CryptographyTest verifies delegating bcrypt upgrade to cost 11, PBKDF2 match/reject, AES-GCM unique nonces/tamper/wrong-key-ID rejection, AES key-ring rotation, JWT key-ring rotation with kid, secret masking, SecureRandom distinctness. | Local code/java-security/ test run | yes |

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
