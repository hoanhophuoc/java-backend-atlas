# Book API Test Strategy

## Test levels and CI stages

| Level | Purpose | Runtime budget | CI stage |
|---|---|---|---|
| Unit | Fast domain rules and service logic with fixed clock/data | seconds | pull request |
| Slice | Controller, JSON, repository, and REST client boundaries with only the needed context | seconds | pull request |
| Integration | Real PostgreSQL behavior, constraints, and transaction boundaries with Testcontainers | a minute | pull request |
| Contract | Consumer expectation verified against provider response schema | seconds | pull request |
| E2E smoke | Critical create -> read -> list -> error journey through HTTP and the full context | a minute | pre-merge and post-deploy |
| Performance | Coarse regression smoke checks; JMH for real measurements | minutes | nightly |

## Risk matrix

| ID | Risk | Level | Owner | Verification | CI stage |
|---|---|---|---|---|---|
| R-01 | Invalid ISBN or page rules reach storage | Unit | domain-team | `JUnit6AssertJTest` | pull request |
| R-02 | Validation problem shape regresses | Slice | api-team | `BookControllerSliceTest` | pull request |
| R-03 | PostgreSQL constraint or transaction behavior differs from tests | Integration | data-team | `TestcontainersIntegrationTest` | pull request |
| R-04 | Repository methods break under JPA mapping | Slice | data-team | `BookRepositorySliceTest` | pull request |
| R-05 | Catalog response contract drifts from consumer expectation | Contract | integration-team | `ContractTest` | pull request |
| R-06 | HTTP wiring or serialization fails end to end | E2E smoke | platform-team | `E2eSmokeTest` | pre-merge |

## Flaky test runbook

1. Record the failing test class, seed, time, and CI job link.
2. Reproduce with the same command and keep logs/artifacts.
3. Fix shared state, clock, port, container wait, or timing root cause.
4. Quarantine only with an owner and expiry date; never ignore silently.
