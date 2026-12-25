# Architecture Review Checklist

- [ ] Each module has a clear business capability, owner, public API, and internal package.
- [ ] Module verification passes in CI; cycles and internal access are blocked.
- [ ] ADRs record context, drivers, at least two considered options, outcome, consequences, and confirmation.
- [ ] Superseded ADRs link to the replacement decision instead of being rewritten.
- [ ] Every quality-attribute scenario has an automated fitness check or a named manual review.
- [ ] Database tables have one owning module; no cross-module repository or entity access.
- [ ] Cross-module side effects use events with durable publication and a retry/resubmit path.
- [ ] Event publication completion mode and purge/cleanup are configured.
- [ ] Every planned extraction states its business driver, data boundary, API/event contract, and failure modes.
- [ ] Fitness functions include dependency rules, architecture tests, contract checks, and performance budgets where relevant.
