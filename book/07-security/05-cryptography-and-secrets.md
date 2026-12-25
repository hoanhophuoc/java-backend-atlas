---
id: 07.cryptography-and-secrets
title: Cryptography and Secrets Management
part: 07-security
chapter: 5
level: senior
status: verified
verified_at: "2026-12-23"
versions:
  java: "27"
  spring-framework: "7.1.1"
  spring-boot: "4.2.1"
  spring-security: "7.2.1"
sources:
  - id: spring-security-password-storage
    type: official
    locator: "Spring Security 7.2: Password Storage"
    url: "https://docs.spring.io/spring-security/reference/features/authentication/password-storage.html"
  - id: owasp-password-storage
    type: official
    locator: "OWASP Password Storage Cheat Sheet"
    url: "https://cheatsheetseries.owasp.org/cheatsheets/Password_Storage_Cheat_Sheet.html"
  - id: owasp-cryptographic-storage
    type: official
    locator: "OWASP Cryptographic Storage Cheat Sheet"
    url: "https://cheatsheetseries.owasp.org/cheatsheets/Cryptographic_Storage_Cheat_Sheet.html"
  - id: owasp-secrets-management
    type: official
    locator: "OWASP Secrets Management Cheat Sheet"
    url: "https://cheatsheetseries.owasp.org/cheatsheets/Secrets_Management_Cheat_Sheet.html"
  - id: jep-527
    type: official
    locator: "JEP 527: TLS 1.3 Post-Quantum Hybrid Key Exchange"
    url: "https://openjdk.org/jeps/527"
  - id: jep-496
    type: official
    locator: "JEP 496: Quantum-Resistant Module-Lattice-Based Key Encapsulation Mechanism"
    url: "https://openjdk.org/jeps/496"
  - id: jep-497
    type: official
    locator: "JEP 497: Quantum-Resistant Module-Lattice-Based Digital Signature Algorithm"
    url: "https://openjdk.org/jeps/497"
  - id: jep-510
    type: official
    locator: "JEP 510: Key Derivation Function API"
    url: "https://openjdk.org/jeps/510"
  - id: oracle-providers
    type: official
    locator: "Java 27 Security Providers"
    url: "https://docs.oracle.com/en/java/javase/27/security/oracle-providers.html"
  - id: nist-fips-203
    type: official
    locator: "NIST FIPS 203: ML-KEM"
    url: "https://csrc.nist.gov/pubs/fips/203/final"
  - id: nist-fips-204
    type: official
    locator: "NIST FIPS 204: ML-DSA"
    url: "https://csrc.nist.gov/pubs/fips/204/final"
  - id: nist-fips-205
    type: official
    locator: "NIST FIPS 205: SLH-DSA"
    url: "https://csrc.nist.gov/pubs/fips/205/final"
  - id: vault-docs
    type: official
    locator: "HashiCorp Vault Documentation"
    url: "https://developer.hashicorp.com/vault/docs"
  - id: aws-kms
    type: official
    locator: "AWS Key Management Service Overview"
    url: "https://docs.aws.amazon.com/kms/latest/developerguide/overview.html"
  - id: packet-07-cryptography-and-secrets
    type: internal
    locator: "sources/excerpts/07-cryptography-and-secrets.md"
prerequisites:
  - 07.owasp-backend-checklist
related:
  - 07.authentication-sessions-jwt-oidc
tags:
  - security
  - cryptography
---

# Cryptography and Secrets Management

> **TL;DR.** Hash passwords with Argon2id (m=19 MiB, t=2, p=1 minimum) or bcrypt (cost ≥ 10) or PBKDF2-HMAC-SHA-256 (600,000+ iterations for FIPS), using a delegating encoder and rehash-on-login. Encrypt data with AES-256-GCM using `SecureRandom` 12-byte nonces and key IDs as AAD; manage keys with rotation and key IDs, not hard-coded or ad hoc environment secrets. Store secrets in a secret manager (Vault/KMS), keep tokens/JWTs short-lived, and use Java 27's post-quantum TLS defaults.

## 1. Why it matters / mental model

Cryptography protects passwords, tokens, and stored data; secret handling protects the keys that make cryptography work. Most real incidents come from weak password hashing, nonce reuse, keys in source/config/logs, and missing rotation — not from broken ciphers. In Java, use the standard JCA/JCE providers (`AES/GCM/NoPadding`, `SecureRandom`, `MessageDigest`), Spring Security's password encoders, and a managed key store.

Mental model:

```text
password -> adaptive one-way hash + salt (Argon2id/bcrypt/PBKDF2) stored with identifier
data -> AES-256-GCM(nonce, key, plaintext, AAD=keyId) -> ciphertext + nonce + keyId
secrets -> secret manager -> short-lived lease/injection at runtime -> rotation -> audit
```

## 2. How it works (deep dive)

**Password hashing.** Passwords need slow, salted, one-way functions. Spring Security's `PasswordEncoderFactories.createDelegatingPasswordEncoder()` creates a `DelegatingPasswordEncoder` that stores a `{id}` prefix and matches multiple formats; bcrypt is its default [Password Storage](https://docs.spring.io/spring-security/reference/features/authentication/password-storage.html). OWASP recommends Argon2id with at least 19 MiB memory, 2 iterations, parallelism 1 (or 46 MiB, 1 iteration, p=1); scrypt with N=2^17, r=8, p=1 as an alternative; bcrypt with cost ≥ 10 and a 72-byte password limit; and PBKDF2-HMAC-SHA-256 with 600,000+ iterations where FIPS-140 compliance is required [OWASP Password Storage](https://cheatsheetseries.owasp.org/cheatsheets/Password_Storage_Cheat_Sheet.html). Use a unique salt per password (the library does this), a separate pepper only if stored outside the database in a vault/HSM, and rehash on successful login when parameters change. Tune cost so verification takes roughly 100–500 ms on production hardware, and enforce a maximum password length to prevent CPU/memory DoS.

**Delegating encoder and upgrades.** `DelegatingPasswordEncoder` lets new hashes use the current encoder while verifying old hashes with their prefix; `upgradeEncoding` signals when a stored hash uses outdated parameters so the service can re-encode on login [Password Storage](https://docs.spring.io/spring-security/reference/features/authentication/password-storage.html). Spring Security 7.2 includes bcrypt, PBKDF2, scrypt, Argon2 (BouncyCastle-based `Argon2PasswordEncoder`), and Password4j-based encoders such as `Argon2Password4jPasswordEncoder`. The factory default remains bcrypt, and the built-in Spring Argon2 presets use parameters below the OWASP 19 MiB minimum; configure the encoder explicitly (for example `new Argon2PasswordEncoder(16, 32, 1, 19456, 2)` or a Password4j encoder with m=19456, t=2, p=1) when policy requires Argon2id, and test the upgrade path.

**Symmetric encryption.** Encrypt data with an authenticated cipher. AES-256-GCM provides confidentiality and integrity; prefer library-managed nonce generation and, when using JCA directly, use a fresh 96-bit random nonce per key; never reuse a nonce with the same key, and include associated data (AAD) that binds context such as key ID, tenant, or record ID [OWASP Cryptographic Storage](https://cheatsheetseries.owasp.org/cheatsheets/Cryptographic_Storage_Cheat_Sheet.html). Prefer AES with at least 128-bit keys (ideally 256-bit) and envelope encryption: data keys encrypt records, and a KMS/HSM key encrypts/wraps data keys. GCM has usage limits (nonce uniqueness and total data per key); rotate keys before limits and on compromise.

```java
Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
byte[] iv = new byte[12];
secureRandom.nextBytes(iv);
GCMParameterSpec spec = new GCMParameterSpec(128, iv);
cipher.init(Cipher.ENCRYPT_MODE, key, spec);
cipher.updateAAD(keyId.getBytes(StandardCharsets.UTF_8));
byte[] ciphertext = cipher.doFinal(plaintext);
```

Use `SecureRandom` for keys, IVs, nonces, salts, and session IDs; `Math.random`, `java.util.Random`, and `ThreadLocalRandom` are not secure for these purposes [OWASP Cryptographic Storage](https://cheatsheetseries.owasp.org/cheatsheets/Cryptographic_Storage_Cheat_Sheet.html). Compare secret values with constant-time comparison (`MessageDigest.isEqual`) where relevant.

**Key management and rotation.** Use key IDs (`kid`) in stored records and token headers. Keep a key ring: encrypt with the current key, decrypt with any active/retired key during the transition, and remove old keys only after re-encryption or data expiry. Rotate on schedule, on staff changes, and immediately on compromise; for symmetric keys use envelope encryption so rotation can re-wrap data keys without re-encrypting all data. Keep keys out of source code, build artifacts, logs, and Docker layers. OWASP describes generation, distribution, deployment, rotation, and decommissioning as a lifecycle, with KMS/HSM for sensitive keys [OWASP Cryptographic Storage](https://cheatsheetseries.owasp.org/cheatsheets/Cryptographic_Storage_Cheat_Sheet.html).

**Secrets management.** Use a secret manager with authentication/authorization, audit logs, leases, and versioning; inject secrets at runtime or fetch with a short-lived identity rather than baking them into config or images. OWASP recommends central storage, least privilege, automated rotation/revocation, dual-credential phased rotation where possible, avoiding environment variables when feasible (process args/environment can leak), redaction in logs, and incident-response revocation procedures [Secrets Management](https://cheatsheetseries.owasp.org/cheatsheets/Secrets_Management_Cheat_Sheet.html). HashiCorp Vault provides dynamic secrets, leases, transit encryption, and audit devices [Vault](https://developer.hashicorp.com/vault/docs); AWS KMS manages encryption/signing keys with key policies and audit integration [AWS KMS](https://docs.aws.amazon.com/kms/latest/developerguide/overview.html). Configure Spring Boot to import secrets from the manager (for example Vault/Config Server) or cloud secret stores; never commit secrets in `application.properties`.

**Secrets in logs and errors.** A `SecretMasker` or logging filter should redact authorization headers, cookies, passwords, tokens, API keys, and query parameters like `token`/`api_key`. Test that masked output never contains the raw value. Let errors return generic messages and correlation IDs; keep stack traces in protected logs.

**Java 27 post-quantum readiness.** JDK 27 adds JEP 527 hybrid TLS 1.3 key exchange (X25519MLKEM768, SecP256r1MLKEM768, SecP384r1MLKEM1024); `X25519MLKEM768` is preferred by default with `javax.net.ssl` APIs [JEP 527](https://openjdk.org/jeps/527). JDK 24 added ML-KEM (JEP 496) and ML-DSA (JEP 497) APIs [JEP 496](https://openjdk.org/jeps/496), [JEP 497](https://openjdk.org/jeps/497); NIST published FIPS 203 (ML-KEM), FIPS 204 (ML-DSA), and FIPS 205 (SLH-DSA) on 13 August 2024 [FIPS 203](https://csrc.nist.gov/pubs/fips/203/final), [FIPS 204](https://csrc.nist.gov/pubs/fips/204/final), [FIPS 205](https://csrc.nist.gov/pubs/fips/205/final). JDK 25 finalized the KDF API (JEP 510) with HKDF and Argon2 KDF support, available in Java 27 [JEP 510](https://openjdk.org/jeps/510); the JDK providers include HKDF-SHA256/384/512 and ML-KEM [Oracle Providers](https://docs.oracle.com/en/java/javase/27/security/oracle-providers.html). Use hybrid TLS for transport; inventory long-lived data and signature uses for migration planning and avoid custom post-quantum constructions.

**Password hashing vs encryption.** Passwords are hashed (one-way) and cannot be recovered; data that must be read is encrypted (reversible) with keys. Never encrypt passwords; never hash data that must be decrypted. Never roll your own cipher/mode/KDF; use vetted libraries and protocol-level constructions (JWS/JWE, TLS).

## 3. Modern usage (Java 27 / Spring Boot 4.2.1 / Spring Security 7.2.1)

Password encoder with upgrade support:

```java
public static PasswordEncoder newEncoder() {
    return PasswordEncoderFactories.createDelegatingPasswordEncoder(); // bcrypt default
}

public static String encodeLowerCost(String raw) {
    return "{bcrypt}" + new BCryptPasswordEncoder(10).encode(raw);
}

public static boolean needsUpgrade(PasswordEncoder encoder, String hash, String raw) {
    return encoder.upgradeEncoding(hash);
}
```

For Argon2id policy, configure `Argon2PasswordEncoder` (requires BouncyCastle at runtime) or `Argon2Password4jPasswordEncoder`, and register it as the encoder for new hashes while keeping delegating matching for existing prefixes [Password Storage](https://docs.spring.io/spring-security/reference/features/authentication/password-storage.html).

AES-GCM encrypt/decrypt with key ID as AAD:

```java
public record EncryptedData(String keyId, byte[] nonce, byte[] ciphertext) {}

public EncryptedData encrypt(String plaintext) {
    try {
        byte[] nonce = new byte[12];
        random.nextBytes(nonce);
        Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
        cipher.init(Cipher.ENCRYPT_MODE, keyRing.currentKey(), new GCMParameterSpec(128, nonce));
        cipher.updateAAD(keyRing.currentKeyId().getBytes(StandardCharsets.UTF_8));
        return new EncryptedData(keyRing.currentKeyId(), nonce,
                cipher.doFinal(plaintext.getBytes(StandardCharsets.UTF_8)));
    } catch (GeneralSecurityException e) {
        throw new IllegalStateException("Encryption failed", e);
    }
}

public String decrypt(EncryptedData data) {
    try {
        Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
        cipher.init(Cipher.DECRYPT_MODE, keyRing.key(data.keyId()),
                new GCMParameterSpec(128, data.nonce()));
        cipher.updateAAD(data.keyId().getBytes(StandardCharsets.UTF_8));
        return new String(cipher.doFinal(data.ciphertext()), StandardCharsets.UTF_8);
    } catch (GeneralSecurityException e) {
        throw new IllegalStateException("Decryption failed", e);
    }
}
```

Key rings (AES and JWT) hold key IDs and active keys; ciphertext records carry `keyId`, JWS headers carry `kid`. A JWT key ring signs with the current key and verifies against any key in the ring, so rotation does not invalidate unexpired tokens.

Secret redaction:

```java
private static final Pattern SENSITIVE = Pattern.compile(
        "(?i)(password|token|api[_-]?key|secret|authorization)\"\\s*:\\s*\"[^\"]+\"");
public static String maskJson(String json) {
    return SENSITIVE.matcher(json).replaceAll("$1\":\"***\"");
}
```

Extend masking to headers, cookies, and form bodies; test it with representative payloads.

## 4. Latest capabilities in the pinned version (current APIs only)

- Spring Security 7.2 delegating password encoder, `upgradeEncoding`, bcrypt/PBKDF2/scrypt/Argon2 and Password4j encoders [Password Storage](https://docs.spring.io/spring-security/reference/features/authentication/password-storage.html).
- Java 27 JEP 527 hybrid TLS 1.3 key exchange with X25519MLKEM768 preferred by default [JEP 527](https://openjdk.org/jeps/527).
- JDK 24+ ML-KEM/ML-DSA APIs (JEP 496/497) and JDK 25+ finalized KDF API with HKDF (JEP 510), usable with Java 27 [JEP 496](https://openjdk.org/jeps/496), [JEP 497](https://openjdk.org/jeps/497), [JEP 510](https://openjdk.org/jeps/510), [Oracle Providers](https://docs.oracle.com/en/java/javase/27/security/oracle-providers.html).
- NIST FIPS 203/204/205 final post-quantum standards [FIPS 203](https://csrc.nist.gov/pubs/fips/203/final), [FIPS 204](https://csrc.nist.gov/pubs/fips/204/final), [FIPS 205](https://csrc.nist.gov/pubs/fips/205/final).
- Managed secrets and keys via Vault/KMS-style services with leases/rotation/audit [Vault](https://developer.hashicorp.com/vault/docs), [AWS KMS](https://docs.aws.amazon.com/kms/latest/developerguide/overview.html).

## 5. Alternatives and trade-offs

- **Argon2id vs bcrypt vs PBKDF2:** Argon2id is the preferred current choice (memory-hard); bcrypt is widely deployed and simple but caps input at 72 bytes; PBKDF2 is FIPS-friendly but CPU-only. Choose based on threat model, platform, and compliance.
- **Bcrypt cost vs throughput:** higher cost slows attackers but increases login CPU; benchmark on production hardware and rate-limit logins.
- **AES-GCM vs AES-CBC+HMAC:** GCM is integrated AEAD and simpler to use correctly; CBC requires separate MAC/encrypt-then-MAC discipline and padding checks. Use vetted AEAD.
- **KMS envelope encryption vs app-managed keys:** KMS isolates master keys and audit, adds latency/dependency; app-managed keys require robust rotation/HSM practices. Prefer managed keys for sensitive data.
- **Vault vs cloud KMS/secret manager:** Vault is portable/multi-cloud with dynamic secrets; cloud native secret managers/KMS reduce operations in a single cloud. Either beats config/env secrets.
- **Environment variables vs file/lease injection:** env vars are simple but leak via process inspection/crash dumps; short-lived leases or mounted secret files with least privilege are safer.
- **Custom crypto vs library:** never roll your own; use JCA/JCE, Nimbus JOSE, Spring Security encoders, Tink/libsodium bindings, and TLS.

## 6. Decision guide

| Situation | Prefer | Avoid / note |
|---|---|---|
| Password storage | Argon2id (m≥19 MiB,t≥2,p=1), bcrypt≥10, or PBKDF2-SHA256≥600k | MD5/SHA-1/plain unsalted; custom schemes |
| Existing bcrypt hashes | Delegating encoder + rehash on login | Breaking logins by switching encoders without prefix matching |
| Data at rest | AES-256-GCM, random 12-byte nonce, AAD with key ID | Nonce reuse, ECB, static IV |
| Key rotation | Key ring with `kid`, encrypt new/decrypt old, `kid` in JWS | Deleting old keys while valid ciphertext/tokens exist |
| Service secrets | Secret manager with lease/rotation/audit | Secrets in `.properties`, env, logs, or images |
| Transport | TLS with Java 27 defaults (hybrid X25519MLKEM768) | Disabling certificate/hostname verification |
| High-volume encryption | Envelope encryption with KMS data keys | One long-lived key for all data without rotation |

## 7. Production checklist

- [ ] Password hashes use a current adaptive encoder with unique salts and rehash-on-login.
- [ ] Secrets/keys are not in source, config, images, CI logs, or application logs.
- [ ] Key IDs and rotation runbooks exist; old keys decrypt during rollout and are retired after.
- [ ] AES-GCM nonces are random/unique; AAD binds context; re-encryption handles retired keys.
- [ ] JWT signing keys rotate via `kid`/JWKS; algorithms are fixed and verified.
- [ ] Secret access is least-privilege and audited; revocation/rotation is automated where possible.
- [ ] Java runtime uses current TLS defaults; post-quantum migration inventory exists for long-lived data.

## 8. Pitfalls

1. **Nonce reuse in AES-GCM:** catastrophic confidentiality/integrity loss; generate fresh random 96-bit nonces and rotate before usage limits.
2. **Using `Random`/`Math.random` for secrets:** predictable; use `SecureRandom`.
3. **Storing keys/secrets in config or logs:** leaks through repo/CI/logs; use a secret manager and redaction.
4. **bcrypt > 72-byte passwords:** truncation; enforce max length or pre-hash with a safe scheme per policy.
5. **No key rotation or no `kid`:** cannot rotate without breaking data/tokens; design key rings from the start.
6. **Fake/no-op encryption tests:** test tamper rejection and key rotation, not only round-trip success.

## 9. Verified example

`code/java-security/` verifies password, AES-GCM, key rotation, JWT key rotation, and secret masking.

- `CryptographyTest` (7 tests):
  - `delegatingEncoderUsesCurrentCostAndUpgradesLowerCostHash`: a bcrypt cost-10 hash matches under the delegating encoder; `needsUpgrade` is true; re-encoding produces `{bcrypt}$2a$11$` and no longer needs upgrade; wrong password is rejected.
  - `pbkdf2EncoderMatchesAndRejectsWrongPassword`: `Pbkdf2PasswordEncoder.defaultsForSpringSecurity_v5_8()` matches the correct password, hash does not contain plaintext, and wrong password fails.
  - `aesGcmUsesUniqueNoncesAndRejectsTampering`: two encryptions of the same plaintext have different 12-byte nonces and ciphertexts; decryption returns plaintext; a tampered ciphertext fails; wrong key ID fails due to AAD.
  - `aesKeyRingRotatesWhileDecryptingOldData`: encrypt with `k1`, rotate to `k2`, decrypt `k1` record, and verify `k2` is current with a 256-bit key.
  - `jwtKeyRingRotatesAndVerifiesWithKid`: sign with old key, rotate, new tokens use the new `kid`, old tokens still verify, and tampered tokens are rejected.
  - `secretMaskerMasksSensitiveJsonFields`: password/token/apiKey/authorization values are masked while non-sensitive fields remain.
  - `secureRandomProducesDistinctBytes`: `SecureRandom` generates distinct nonces.
- `PasswordService`, `AesGcmCipher`, `AesKeyRing`, `JwtKeyRing`, and `SecretMasker` implement these controls.

Run:

```bash
cd code/java-security
./gradlew --no-daemon test build
```

The module passes 38 tests.

## 10. Self-check

1. Which password hashing parameters does OWASP recommend for Argon2id, bcrypt, and PBKDF2?
2. How does a delegating password encoder upgrade a lower-cost hash?
3. Why is nonce reuse dangerous with AES-GCM, and how do key IDs help rotation?
4. How should secrets be injected and rotated in production?
5. What did Java 27 change for TLS key exchange, and where do ML-KEM/ML-DSA APIs come from?

## 11. Sources

| # | Source | Type | Used for | Verified |
|---|---|---|---|---|
| 1 | [Spring Security 7.2 Password Storage](https://docs.spring.io/spring-security/reference/features/authentication/password-storage.html) | official | Delegating encoder, bcrypt/PBKDF2/Argon2, upgrade | 2026-12-23 |
| 2 | [OWASP Password Storage](https://cheatsheetseries.owasp.org/cheatsheets/Password_Storage_Cheat_Sheet.html) | official | Argon2id/bcrypt/PBKDF2 parameters, pepper, rehash | 2026-12-23 |
| 3 | [OWASP Cryptographic Storage](https://cheatsheetseries.owasp.org/cheatsheets/Cryptographic_Storage_Cheat_Sheet.html) | official | AES-GCM, SecureRandom, key lifecycle/rotation, KMS | 2026-12-23 |
| 4 | [OWASP Secrets Management](https://cheatsheetseries.owasp.org/cheatsheets/Secrets_Management_Cheat_Sheet.html) | official | Central storage, least privilege, rotation, redaction | 2026-12-23 |
| 5 | [JEP 527](https://openjdk.org/jeps/527), [JEP 496](https://openjdk.org/jeps/496), [JEP 497](https://openjdk.org/jeps/497), [JEP 510](https://openjdk.org/jeps/510), [Java 27 Providers](https://docs.oracle.com/en/java/javase/27/security/oracle-providers.html) | official | Hybrid TLS, ML-KEM/ML-DSA, KDF API, provider algorithms | 2026-12-23 |
| 6 | [FIPS 203](https://csrc.nist.gov/pubs/fips/203/final), [FIPS 204](https://csrc.nist.gov/pubs/fips/204/final), [FIPS 205](https://csrc.nist.gov/pubs/fips/205/final) | official | Post-quantum standards (published 2024-08-13) | 2026-12-23 |
| 7 | [Vault](https://developer.hashicorp.com/vault/docs) and [AWS KMS](https://docs.aws.amazon.com/kms/latest/developerguide/overview.html) | official | Secret/key manager capabilities | 2026-12-23 |
| 8 | `sources/excerpts/07-cryptography-and-secrets.md` | internal | Packet excerpts and lab evidence | 2026-12-23 |

## 12. Changelog

- 2026-12-17: created (outline).
- 2026-12-22: detailed outline added.
- 2026-12-23: migrated outline to Java 27 / Spring Boot 4.2.1 latest-only coverage.
- 2026-12-23: authored and verified with packet, lab (`code/java-security/`), and verification record.
