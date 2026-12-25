# ADR-0003: Module-owned database tables

## Status

Accepted

## Context and Problem Statement

Catalog, orders, and inventory share one PostgreSQL database in this deployment. If any module reads or writes another module's tables, the schema becomes a hidden coupling point and extraction to a service is blocked. How should tables be owned inside one database?

## Decision Drivers

- Preserve module autonomy without paying for separate databases now.
- Make future extraction require moving one schema, not untangling shared writes.
- Keep transactions and foreign-key behavior explicit.

## Considered Options

- One table namespace per module; each module accesses its own tables through its internal repository and public API.
- Shared tables with cross-module SQL joins and writes.
- Separate database server per module from day one.

## Decision Outcome

Chosen option: module-owned tables in one database. `catalog` owns `catalog_books`, `order` owns `orders`, and `inventory` owns `inventory_stock`; `lending` owns `loans`. A module never imports another module's internal repository or entity. Cross-module reads use the owner's public API; cross-module side effects use events.

### Consequences

- Good, because ownership is explicit and extraction starts from a clean schema boundary.
- Good, because repositories remain module-internal and module verification catches leaks.
- Bad, because cross-module reporting needs a read model, API composition, or events instead of direct joins.
- Bad, because referential integrity across modules is enforced by the owning service, not a shared foreign key.

## Confirmation

`ModularMonolithTest` verifies that modules do not access each other's internals. `ConsumerBoundaryTest` in the test suite asserts that only public API types are visible between modules, and the service boundary canvas documents table ownership.

## Pros and Cons of the Options

### Module-owned tables in one database

- Good, because local transactions stay possible.
- Good, because extraction needs a schema move, not a rewrite.
- Bad, because cross-module joins are no longer direct.

### Shared tables

- Good, because joins are easy and no API is needed.
- Bad, because schema changes couple every module and block extraction.

### Database per module from day one

- Good, because ownership is physically enforced.
- Bad, because operations, backups, and distributed consistency costs arrive before they are needed.

## More Information

- [Service boundary canvas](../service-boundary-canvas.md)
- [ADR-0001: Modular monolith with Spring Modulith](0001-modular-monolith-with-spring-modulith.md)
