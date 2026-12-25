# Session 2026-12-25 — Security batch (Volume 07)

## Objective

Convert all 6 Volume 07 Security chapters to latest-only `verified` with
official-source packets, a Java 27 / Spring Boot 4.2.1 lab, independent verifier,
verification records, bookkeeping, and a local commit.

## Completed

- Lab `code/java-security/` (Java 27, Spring Boot 4.2.1, Spring Framework 7.1.1,
  Spring Security 7.2.1, H2):
  - 38 tests across `SecurityArchitectureTest` (6), `AuthenticationTest` (8),
    `AuthorizationTest` (7), `OwaspChecklistTest` (7), `CryptographyTest` (7),
    `ThreatModelTest` (3).
  - Artifact `threat-model/book-api-threat-model.md` with DFD/TRUST BOUNDARY,
    STRIDE analysis, and risk register R-01–R-07 tied to verification tests.
  - `./gradlew --no-daemon test build` passed.
- Packets: `sources/excerpts/07-spring-security-7-architecture.md`,
  `07-authentication-sessions-jwt-oidc.md`, `07-authorization-modeling.md`,
  `07-owasp-backend-checklist.md`, `07-cryptography-and-secrets.md`,
  `07-threat-modeling.md`.
- Chapters verified (2026-12-25): `book/07-security/01`–`06`.
- Verification records: `meta/verifications/07-*.md`.
- Versions registry extended to 39 rows: added `owasp-top10` 2025 and
  `owasp-asvs` 5.0.0; refreshed `spring-security` 7.2.1 (managed by Boot 4.2.1).
  Official sources catalog extended with 43 entries (236 rows).
- Independent fresh-context `researcher-web` verification passed; findings applied:
  - `AuthorizationManager` supersedes the decision-manager/voter model (voters
    remain in an optional module).
  - Default headers include `Expires: 0`; HSTS only on HTTPS; CSP and
    Referrer-Policy are explicit.
  - `NimbusJwtDecoder` trusts RS256 by default unless configured; default
    timestamp skew is 60 seconds.
  - Spring's default delegating encoder is bcrypt and built-in Argon2 presets are
    below the OWASP 19 MiB minimum; chapter 05 now tells readers to configure
    Argon2id explicitly (e.g. m=19456, t=2, p=1) and prefers library-managed
    nonce generation.
  - JEP 527 hybrid TLS default is also backported to JDK 25; attribution to
    Java 27 JEP 527 is correct.
- Bookkeeping: `book/index.md` (45 verified / 40 outline),
  `book/07-security/README.md`, `book/07-security/index.md`,
  `meta/coverage-matrix.md`, `meta/STATE.md`, `meta/sessions/NEXT-SESSION.md`.

## Gates observed

- `python3 scripts/verify_kb.py`: 85 chapters, 45 verified / 40 outline, 0 errors.
- `python3 scripts/verify_sources.py`: 39 version rows, 236 official sources valid.
- `python3 -m unittest discover -s tests -v`: 70 tests OK.
- `.venv/bin/zensical build`: OK.
- `cd code/java-security && ./gradlew --no-daemon test build`: 38 tests, 0 failures.
- `git diff --check`: OK.

## Notes

- OWASP Top 10 current edition is 2025 (SSRF under A01; A03 Software Supply Chain
  Failures; A10 Mishandling of Exceptional Conditions). ASVS stable is 5.0.0.
- Lab JWT HMAC secret is lab-only; production resource servers should use an OIDC
  issuer/JWKS and a secret manager.
- Next batch: remaining 40 outlines, likely Volume 08 Testing.
