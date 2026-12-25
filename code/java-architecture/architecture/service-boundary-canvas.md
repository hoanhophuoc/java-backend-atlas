# Service Boundary Canvas

## Scope

Book Commerce modular monolith: catalog, order, and inventory modules. Each module is a candidate service boundary; extraction requires an explicit business driver, not code size alone.

## Module canvases

| Module | Business capability | Owns data | Public API | Events published | Events consumed | Sync dependencies | Failure modes |
|---|---|---|---|---|---|---|---|
| `catalog` | Maintain book metadata and ISBN records | `catalog_books` table | `CatalogService`, `CatalogBook` | none | none | none | Duplicate ISBN, invalid metadata |
| `order` | Accept customer book orders | `orders` table | `OrderService`, `OrderView`, `OrderPlaced` | `OrderPlaced` | none | none | Invalid ISBN/quantity, rejected order transaction |
| `inventory` | Track stock and reserve ordered copies | `inventory_stock` table | `InventoryService` | none | `OrderPlaced` | Order event only (no synchronous call) | Insufficient stock, failed listener publication requiring resubmit |

## Interaction design

- `order` -> `inventory`: asynchronous `OrderPlaced` event through the transactional event publication registry. No synchronous call chain; a failed reservation leaves a recoverable publication entry.
- `catalog` and `order` stay independent. If an order needs catalog validation later, call the `catalog` public API with a timeout and circuit breaker or cache catalog data locally; do not read `catalog_books` directly.
- No module reads another module's tables. Reporting uses composed APIs, events, or a read model.

## Extraction triggers

| Candidate | Driver that justifies extraction | Data to move | Contract to keep stable | Observability and failure plan |
|---|---|---|---|---|
| `inventory` | Independent scaling during order peaks or separate inventory team | `inventory_stock` table | `OrderPlaced` message schema and inventory API | Idempotent consumer, retry/DLQ, lag alerts, stock-owner SLO |
| `catalog` | Independent release cadence for catalog team or external catalog consumers | `catalog_books` table | Catalog REST/JSON contract and versioning | Timeouts/circuit breaker, catalog SLO, contract tests |
| `order` | Separate order team or compliance boundary | `orders` table | Order API and `OrderPlaced` schema | Outbox, end-to-end tracing, order SLO |

## Failure modes and operations

- Timeout and retry budgets are explicit for any synchronous cross-module/service call; use idempotency keys for retried writes.
- Async consumers must be idempotent and handle duplicate delivery.
- Each extracted service needs deployment automation, health/readiness probes, structured logs, metrics, traces, dashboards, SLOs, and an on-call owner.
- Service-to-service calls use authenticated TLS and least-privilege network policies; secrets come from a secret manager.
- Distributed transactions are avoided; use sagas/process managers or event-driven compensation.

## Decomposition plan

1. Keep module APIs and event contracts explicit and verified in the modular monolith.
2. Add contract tests for `OrderPlaced` and catalog responses before extraction.
3. Extract one module at a time behind its public API/event contract; move its tables; add broker/externalization for the event.
4. Run dual-write or strangler routing during migration; compare results; keep rollback through the old path until metrics prove the new path.
