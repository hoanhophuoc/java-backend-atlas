---
id: packet.07.cryptography-and-secrets
chapter: 07.cryptography-and-secrets
created: 2026-12-23
updated: 2026-12-23
versions: { java: "27", spring_framework: "7.1.1", spring_boot: "4.2.1", spring_security: "7.2.1" }
status: complete
---

# Research Packet: Cryptography and Secrets Management

## Official excerpts (accessed 2026-12-23)

- Spring Security 7.2 Password Storage — https://docs.spring.io/spring-security/reference/features/authentication/password-storage.html
  - Adaptive one-way functions include bcrypt, PBKDF2, scrypt, and Argon2. `DelegatingPasswordEncoder` encodes with the configured current encoder and matches multiple formats; `PasswordEncoderFactories.createDelegatingPasswordEncoder()` constructs the default delegating encoder (bcrypt by default).
  - `BCryptPasswordEncoder` defaults to strength 10; tune cost for roughly one second per verification on target hardware. `Argon2PasswordEncoder.defaultsForSpringSecurity_v5_8()` requires BouncyCastle; `Pbkdf2PasswordEncoder.defaultsForSpringSecurity_v5_8()` is a FIPS-compatible option; Spring Security 7 adds Password4j-based encoders such as `Argon2Password4jPasswordEncoder`.
- OWASP Password Storage Cheat Sheet — https://cheatsheetseries.owasp.org/cheatsheets/Password_Storage_Cheat_Sheet.html
  - Use Argon2id with minimum configurations such as m=19456 KiB (19 MiB), t=2, p=1, or m=47104 (46 MiB), t=1, p=1; if unavailable use scrypt (minimum N=2^17, r=8, p=1). bcrypt work factor should be at least 10 and password input limited to 72 bytes. For FIPS-140 compliance use PBKDF2-HMAC-SHA-256 with 600,000 or more iterations. Store passwords with unique salt via the library; pepper is a separate secret kept in a vault/HSM, not the database. Re-hash on next login when raising work factors.
- OWASP Cryptographic Storage Cheat Sheet — https://cheatsheetseries.owasp.org/cheatsheets/Cryptographic_Storage_Cheat_Sheet.html
  - Prefer AES with at least 128-bit (ideally 256-bit) keys and a secure mode; use envelope encryption with the key-encryption key in a KMS/HSM when only the service decrypts. Use `SecureRandom` for keys, IVs, nonces, session IDs, and tokens (`Math.random`, `java.util.Random`, `ThreadLocalRandom` are unsuitable for security).
  - Key management processes cover generation, distribution, deployment, rotation, and decommissioning; rotate on compromise or after the cryptoperiod, and before reaching mode usage limits (AES-GCM has specific IV uniqueness/input-length limits under NIST SP 800-38D). Mark data with key IDs and keep retired keys for decryption during transition, or re-encrypt; do not hard-code or commit keys in source/config.
- Java 27 security capabilities — https://openjdk.org/jeps/527, https://openjdk.org/jeps/496, https://openjdk.org/jeps/497, https://openjdk.org/jeps/510, https://docs.oracle.com/en/java/javase/27/security/oracle-providers.html
  - JDK 27 JEP 527 adds hybrid TLS 1.3 key exchange (X25519MLKEM768, SecP256r1MLKEM768, SecP384r1MLKEM1024); X25519MLKEM768 is preferred by default with `javax.net.ssl` APIs. JDK 24 JEP 496/497 added ML-KEM and ML-DSA APIs; JEP 510 finalized the KDF API in JDK 25 (HKDF/Argon2 KDF support), available in JDK 27. The JDK providers list HKDF-SHA256/384/512 KDF and ML-KEM algorithms.
- NIST post-quantum standards — https://csrc.nist.gov/pubs/fips/203/final, https://csrc.nist.gov/pubs/fips/204/final, https://csrc.nist.gov/pubs/fips/205/final
  - FIPS 203 (ML-KEM), FIPS 204 (ML-DSA), and FIPS 205 (SLH-DSA) were published 13 August 2024.
- OWASP Secrets Management Cheat Sheet — https://cheatsheetseries.owasp.org/cheatsheets/Secrets_Management_Cheat_Sheet.html
  - Centralize and audit secret storage, enforce least privilege, automate rotation/revocation, prefer dual-credential phased rotation, use short leases, avoid environment variables where feasible, never log plaintext secrets, and provide incident-response revocation/rotation procedures.
- HashiCorp Vault documentation — https://developer.hashicorp.com/vault/docs and AWS KMS overview — https://docs.aws.amazon.com/kms/latest/developerguide/overview.html
  - Vault provides centralized secret storage, lease/rotation, and audit capabilities; AWS KMS manages keys for encryption/signing with access policies and audit integration.

## Lab evidence (`code/java-security/`, 2026-12-23)

- `CryptographyTest` (7 tests): `DelegatingPasswordEncoder` with bcrypt cost 11 matches a cost-10 stored hash, detects upgrade need, re-encodes with `{bcrypt}$2a$11$`, and rejects wrong passwords; `Pbkdf2PasswordEncoder.defaultsForSpringSecurity_v5_8()` matches and rejects wrong passwords; AES-GCM produces unique 12-byte nonces and ciphertexts, decrypts correctly, rejects ciphertext tampering and wrong key ID (AAD); AES key ring rotates to `k2` while decrypting old `k1` data; JWT key ring signs with `kid`, rotates to a new key while verifying old tokens, rejects tampered tokens; secret masker masks password/token/key/authorization fields.
- `AesGcmCipher` uses `AES/GCM/NoPadding`, 128-bit tag, `SecureRandom` 12-byte IV, and key ID as AAD; `AesKeyRing` uses 256-bit keys and key IDs; `JwtKeyRing` signs HS256 JWS with Nimbus JOSE and a `kid` header.
