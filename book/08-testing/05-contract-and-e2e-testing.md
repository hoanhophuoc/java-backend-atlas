---
id: 08.contract-and-e2e-testing
title: Contract, E2E, and Performance Testing
part: 08-testing
chapter: 5
level: senior
status: outline
verified_at: null
versions:
  java: '27'
  spring-boot: 4.2.1
  testcontainers: 2.0.5
sources: []
prerequisites: []
related: []
tags:
- testing
- contract
---

# Contract, E2E, and Performance Testing

> **Status:** outline — structure only, no verified claims yet.
> Author this chapter via `meta/authoring-protocol.md` (research packet → draft → independent verification).

## 1. Why it matters / mental model

- **Why it matters:** unit/integration tests don't catch mismatches between services or user journeys; contract/E2E tests protect boundaries but are costlier and flakier.
- **Mental model:** consumer/provider contracts verify interface compatibility early; a small E2E suite verifies critical journeys through real-ish stack; run both at the right CI stage.
- **Learning outcomes:** write consumer/provider contract tests; verify OpenAPI/schema contracts; design E2E smoke suites; handle test data/auth; diagnose failures.
- **Prerequisites / artifact:** testing strategy, OpenAPI, Testcontainers; lab with contract tests and a small E2E smoke flow.

## 2. How it works (deep dive)

- Contract testing concepts: consumer-driven contracts (Pact-style), provider verification, broker/pact files/versioning, can-i-deploy gates; OpenAPI/schema-driven contract checks.
- Spring contract tooling: Pact/JUnit 6 Spring integration, provider states, message contracts, Pact broker/CI; REST Docs/OpenAPI schema assertions; verify current versions.
- Schema/breaking-change checks: OpenAPI diff, JSON Schema compatibility, GraphQL schema checks, protobuf compatibility.
- E2E design: critical journey selection, environments, browser/API level (`Playwright`/`RestAssured`/`TestRestTemplate`), test data/auth setup, isolation, cleanup.
- E2E reliability: wait strategies, retries policy, timeouts, idempotent setup, external dependency stubs, flake diagnosis, artifact capture (logs/screenshots/traces).
- CI placement: contract tests on PRs, provider verification on contract change, E2E smoke on deploy/staging/nightly; deployment gates/canary verification.
- Security/auth in E2E: test users/tokens, secret handling, tenant isolation, avoiding production data.
- Observability for test failures: correlation IDs/tracing, container logs, network capture.

## 3. Modern usage (java 27 / spring-boot 4.2.1 / testcontainers=2.0.5)

- **Version-pinned setup:** Boot 4.2.1, JUnit 6.1.3, Testcontainers 2.0.5, OpenAPI schema validator, Pact (version verified); Java 27.
- **Guided labs:** consumer Pact for book API + provider verification in Spring; OpenAPI contract assertion; small E2E flow against Testcontainers-backed app; CI gate/can-i-deploy exercise.
- **Best practices:** contract-test interfaces not implementations; verify provider in CI; keep E2E tiny/critical; isolate test data; fix flakes with root cause; publish test artifacts.
- **Code module (planned):** `code/java-contract-e2e/` — not written.

## 4. Latest capabilities in the pinned version (current APIs only)

- Current contract testing, end-to-end tests, and performance tests with JUnit 6.1.3 and Testcontainers 2.0.5.
- Spring Boot 4.2.1 `RestTestClient`, WireMock, and CI reliability practices.

## 5. Alternatives and trade-offs

- **Consumer-driven contracts vs OpenAPI schema validation:** Pact verifies actual interactions/pact broker gates; OpenAPI validates documented shape; combine for public APIs.
- **Contract tests vs E2E:** contracts are fast/precise for compatibility; E2E verifies real journeys/deployment; use both selectively.
- **Pact broker vs shared pact files:** broker enables versioning/can-i-deploy; files are simpler for small repos but lack lifecycle.
- **API E2E vs browser E2E:** API E2E is faster/stable; browser tests catch UI integration at higher cost.
- **When to skip E2E:** non-critical CRUD/rare paths; cover with lower-level tests plus monitoring.

## 6. Decision guide

| Situation | Prefer | Avoid / note |
|---|---|---|
| Two services share HTTP/message API | Contract tests + CI verification | Brittle E2E across full stack |
| Public OpenAPI contract | Schema/diff checks in CI | Manual doc review only |
| Checkout/login critical path | Small API/browser E2E smoke | Huge E2E suite every PR |
| Third-party API dependency | Stub/contract + timeout tests | Live calls in CI |
| Deploy verification | Smoke E2E + canary/monitoring | Unverified production deploy |

## 7. Production checklist

- [ ] Critical boundaries and journeys listed and owned.
- [ ] Consumer/provider contracts verified in CI; breaking changes block deploy.
- [ ] E2E suite small, deterministic, isolated, with artifacts on failure.
- [ ] Test data/auth/cleanup safe; no production data/secrets.
- [ ] Flaky tests tracked/quarantined; deployment smoke checks automated.

## 8. Pitfalls

1. **Provider not verified** — consumer pact passes locally but provider breaks; run provider verification in CI/gates.
2. **Huge brittle E2E suite** — slow/flaky feedback; keep critical smoke and push detail down.
3. **Shared test data/accounts** — cross-test interference; create isolated per-test data.
4. **Ignoring async/message contracts** — only HTTP contracts tested; add message contracts where relevant.
5. **No artifacts on E2E failure** — hard to diagnose; capture logs/traces/screenshots/videos.

## 9. Verified example

Path: `code/` — not written yet.

- **Planned lab:** consumer Pact + provider verification for book API; OpenAPI schema assertion test; small E2E smoke test against Testcontainers; failure artifact capture.
- **Evidence required at verification:** Gradle test output, pact verification report, E2E run logs, and pinned tool docs.

## 10. Self-check

1. How does consumer-driven contract testing prevent integration breakage?
2. How does provider verification fit into CI/deployment gates?
3. Which journeys belong in an E2E smoke suite?
4. How do you make E2E tests deterministic and diagnosable?

## 11. Sources

- **Target official sources:** Pact docs/Pact JVM, Spring Boot 4.2.1 testing docs, OpenAPI 3.1 spec/validator docs, Testcontainers docs, Playwright/RestAssured docs as used.
- **Volume books:** Testing Spring Boot Applications Demystified; Building Microservices 2e; Effective Software Testing.
- **Packet plan:** create `sources/excerpts/08-contract-and-e2e-testing.md` with official excerpts and book locators.

## 12. Changelog

- 2026-12-17: created (outline).
- 2026-12-22: detailed chapter-specific outline added (plan only, no verified claims).
- 2026-12-23: migrated outline to Java 27 / Spring Boot 4.2.1 latest-only coverage.
