---
id: packet.03.entity-mapping-and-performance
chapter: 03.entity-mapping-and-performance
created: 2026-12-23
updated: 2026-12-23
versions: { java: "27", spring_boot: "4.2.1", hibernate_orm: "7.4.18.Final" }
status: complete
---

# Research Packet: Entity Mapping and Performance

## Official excerpts (accessed 2026-12-23)

- Hibernate ORM 7.4 User Guide, Fetching — https://docs.jboss.org/hibernate/orm/7.4/userguide/html_single/Hibernate_User_Guide.html
  - Fetching scopes include `SELECT` (eager or lazy), `JOIN` (outer join), and `BATCH`.
  - Hibernate recommends statically lazy associations and dynamic fetch strategies for eagerness; it honors the Jakarta Persistence eager default for one-to-one and many-to-one.
  - `@BatchSize` batches proxy/collection initialization; without it, N+1 queries occur. DTO projection or `JOIN FETCH` often avoids extra round trips when one query can return the required data.
  - `hibernate.default_batch_fetch_size` sets the default batch fetch size.
- Hibernate ORM 7.4 User Guide, Batching — https://docs.jboss.org/hibernate/orm/7.4/userguide/html_single/Hibernate_User_Guide.html
  - `hibernate.jdbc.batch_size` enables JDBC batching (tune the value for the workload); `hibernate.order_inserts` and `hibernate.order_updates` improve batching at a CPU cost.
  - Identity identifiers disable JDBC insert batching transparently.
  - Large inserts without flush/clear grow the persistence context and can exhaust memory or connection pools.
- Spring Boot 4.2 reference — https://docs.spring.io/spring-boot/4.2/reference/data/sql.html
  - `spring.jpa.open-in-view=false` disables lazy loading in web views; `@EntityGraph` and JPA query methods control fetch plans.
- Spring Data JPA 4.2 reference, Query Methods — https://docs.spring.io/spring-data/jpa/reference/jpa/query-methods.html
  - `@EntityGraph(attributePaths = ...)` defines ad-hoc fetch graphs; constructor expressions return DTO projections.

## Lab evidence (2026-12-23)

- `FetchPerformanceTest` with Hibernate statistics: lazy collection access 4 prepared statements for 3 authors + 6 books; join fetch and entity graph 1 statement each; DTO projection 1 statement with 0 entity loads; entity graph on books 1 statement.
- `BatchFetchTest` with `hibernate.default_batch_fetch_size=10`: 3 authors + collections load in 2 prepared statements.
- `application.properties`: `hibernate.jdbc.batch_size=25`, `order_inserts=true`, `order_updates=true`.

## Open questions

- None blocking. The lab asserts query counts on H2; PostgreSQL plan and pagination behavior require Testcontainers integration tests.
