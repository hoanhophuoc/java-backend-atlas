# Architecture Trade-off Matrix

| Decision | Option A | Option B | Option C | Quality attributes | Decision | Reversibility |
|---|---|---|---|---|---|---|
| Deployment shape | Modular monolith (Spring Modulith verification) | Microservices per bounded context | Layered monolith without fitness functions | Delivery speed, operability, independent scaling, boundary enforcement | Option A (ADR-0001) | Medium: modules can be extracted behind existing API/events |
| Cross-module events | Transactional event publication registry | Plain in-process events | Message broker plus outbox | Reliability, latency, operational cost, observability | Option A (ADR-0004 supersedes ADR-0002) | High: registry entries can later externalize to a broker |
| Data ownership | Module-owned tables in one database | Shared tables with cross-module joins | Database per module | Autonomy, transactional simplicity, reporting, migration cost | Option A (ADR-0003) | Medium: schema can move when a module is extracted |

## Quality attribute scenarios

| ID | Quality attribute | Scenario | Response | Fitness check |
|---|---|---|---|---|
| QA-01 | Maintainability | Add a new module dependency | CI rejects cycles and internal-package access | `ModularMonolithTest`, `ArchUnitFitnessTest` |
| QA-02 | Reliability | Inventory listener fails after order commit | Publication remains incomplete and can be resubmitted | `ModuleEventsRegistryTest` |
| QA-03 | Modifiability | Replace outbound notification sender | Swap adapter without changing use case or domain | `SendNotificationUseCaseTest`, `HexagonalArchitectureTest` |
| QA-04 | Data ownership | New feature needs order data from inventory | Call order public API or consume an event | `ConsumerBoundaryTest` |
