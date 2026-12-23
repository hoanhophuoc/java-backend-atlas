---
id: 07.cryptography-and-secrets
title: Cryptography and Secrets Management
part: 07-security
chapter: 5
level: senior
status: outline
verified_at: null
versions:
  java: '27'
  spring-boot: 4.2.1
sources: []
prerequisites: []
related: []
tags:
- security
- cryptography
---

# Cryptography and Secrets Management

> **Status:** outline — structure only, no verified claims yet.
> Author this chapter via `meta/authoring-protocol.md` (research packet → draft → independent verification).

## 1. Why it matters / mental model

- **Why it matters:** weak cryptography, reused keys, or leaked secrets defeat every other control; cryptography is easy to use incorrectly.
- **Mental model:** use vetted primitives/modes, manage keys and secrets separately from code, rotate them, and design for compromise (crypto agility).
- **Learning outcomes:** choose hashing/encryption/TLS correctly; hash passwords; manage keys/secrets; rotate safely; avoid common crypto flaws.
- **Prerequisites / artifact:** security basics, Java crypto APIs; lab with password hashing, AES-GCM encryption, JWT key rotation, and secret-manager integration mock.

## 2. How it works (deep dive)

- Cryptography foundations: symmetric vs asymmetric, block/stream modes, AEAD (AES-GCM/ChaCha20-Poly1305), nonces/IV reuse danger, authenticated encryption, padding/MAC.
- Hashing and passwords: SHA-256/HMAC vs password hashing (bcrypt/Argon2id/scrypt/PBKDF2), salts, work factors, upgrade rehash on login; never encrypt passwords reversibly.
- TLS/mTLS: certificates, CA validation, hostname verification, TLS termination, certificate rotation, client certs, common Java truststore mistakes.
- Keys/secrets lifecycle: generation, storage (KMS/Vault/secret manager), access control, rotation, revocation, key IDs/`kid`, envelope encryption, backup.
- Spring/Boot integration: `PasswordEncoder`, JWT signing/decoding keys, config binding/secrets externalization, actuator/env masking, avoiding secret logs.
- Application-level crypto: encrypting sensitive columns/fields, deterministic vs randomized encryption, searchable encryption caveats, key scope per tenant.
- Crypto agility/migration: algorithm/key versioning, re-encryption, dual-key windows, rollback; avoiding hard-coded algorithms/keys.
- Testing/review: test vectors, property tests, known-answer tests, checking for accidental secret commit, threat-specific review.

## 3. Modern usage (java 27 / spring-boot 4.2.1)

- **Version-pinned setup:** Java 27 JCA/JCE, Spring Security 7.2 `PasswordEncoder`, Boot 4.2.1 config/actuator; AWS KMS/Vault example as external integration placeholder.
- **Guided labs:** Argon2id/bcrypt password lifecycle; AES-GCM encrypt/decrypt + tamper test; JWT key rotation with `kid`; secret externalization and masking; negative tests for nonce reuse/weak config.
- **Best practices:** use standard libraries; never invent crypto; rotate keys; least-privilege secrets; keep secrets out of repo/logs/errors; encrypt only what needs it; plan re-encryption.
- **Code module (planned):** `code/java-crypto-secrets/` — not written.

## 4. Latest capabilities in the pinned version (current APIs only)

- Java 27 `javax.crypto.KDF`/HKDF, TLS 1.3 post-quantum hybrid key exchange, and secure random.
- Spring Boot 4.2.1 secret externalization and current vault/key-management integrations.

## 5. Alternatives and trade-offs

- **bcrypt vs Argon2id:** both strong password hashes; Argon2id is memory-hard/modern; bcrypt is widely supported; verify work factors/upgrade path.
- **Application encryption vs DB TDE/KMS:** app encryption protects from DB dumps but needs key management/query limits; TDE protects storage but not app-level access.
- **Vault vs cloud KMS vs Kubernetes secrets:** KMS manages keys; Vault adds dynamic secrets/audit; K8s secrets are base64 config and need encryption/RBAC.
- **Symmetric vs asymmetric:** symmetric is fast for bulk data; asymmetric solves key distribution/signatures but slower/complex.
- **When not to build custom crypto:** almost always; use reviewed libraries/protocols and standard token/signature formats.

## 6. Decision guide

| Situation | Prefer | Avoid / note |
|---|---|---|
| Password storage | Argon2id/bcrypt with per-user salt + upgrade path | SHA-256/MD5/plaintext |
| Encrypt data at rest in app | AES-GCM with unique nonce + managed key | ECB mode or fixed IV/nonce |
| Service credentials | Secret manager/KMS + rotation | Secrets in git/env plaintext/logs |
| JWT signing keys | Managed key + `kid` rotation | Hard-coded shared secret |
| TLS verification | Default truststore/hostname validation | Disabling verification to fix errors |

## 7. Production checklist

- [ ] Standard algorithms/modes/work factors documented and reviewed.
- [ ] Keys/secrets stored in KMS/Vault/secret manager with least privilege.
- [ ] Rotation/revocation and `kid`/re-encryption plan tested.
- [ ] Secrets masked in logs/config endpoints/errors; commit scanning enabled.
- [ ] TLS/mTLS verification and certificate expiry monitoring active.

## 8. Pitfalls

1. **Reusing nonce/IV in AEAD** — catastrophic confidentiality/integrity failure; generate random unique nonces.
2. **Fast hash for passwords** — GPU cracking; use password KDF with strong work factor.
3. **Hard-coded/shared keys** — leaks and no rotation; use key IDs/managed keys.
4. **Logging secrets or tokens** — logs become breach data; mask/sanitize.
5. **Disabling TLS verification** — opens MITM; fix truststore/hostname instead.

## 9. Verified example

Path: `code/` — not written yet.

- **Planned lab:** password encoder/upgrade test, AES-GCM tamper/nonce test, JWT key rotation + `kid` test, secret masking/config test; no real cloud secrets committed.
- **Evidence required at verification:** Gradle test output, crypto test vectors, and official JCA/Spring Security/OWASP citations.

## 10. Self-check

1. Why must password hashing use a slow KDF with salt?
2. Why is nonce reuse dangerous with AES-GCM?
3. How do you rotate signing/encryption keys without downtime?
4. Where should production secrets live, and how are they accessed?

## 11. Sources

- **Target official sources:** Java 27 security/JCA docs, Spring Security 7.2 password storage docs, OWASP Cryptographic Storage/Password Storage Cheat Sheets, KMS/Vault official docs.
- **Volume books:** Designing Secure Software; Alice and Bob; Spring Security in Action 2e.
- **Packet plan:** create `sources/excerpts/07-cryptography-and-secrets.md` with official excerpts and book locators.

## 12. Changelog

- 2026-12-17: created (outline).
- 2026-12-22: detailed chapter-specific outline added (plan only, no verified claims).
- 2026-12-23: migrated outline to Java 27 / Spring Boot 4.2.1 latest-only coverage.
