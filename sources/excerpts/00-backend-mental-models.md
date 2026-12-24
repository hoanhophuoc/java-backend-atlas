---
id: packet.00.backend-mental-models
chapter: 00.backend-mental-models
created: 2026-12-23
updated: 2026-12-23
versions: { java: "27", spring_boot: "4.2.1", gradle: "9.9.4" }
status: complete
---

# Research Packet: Backend Mental Models

## Official and internal excerpts (accessed 2026-12-23)

- `book/02-spring-boot-4-2/04-web-mvc-and-rest.md` (verified 2026-12-23) — Spring MVC routing, validation, Jackson 3 conversion, ProblemDetail advice, status codes; lab `code/java-web-mvc-and-rest/` has 13 tests.
- Spring Boot 4.2.1 reference (https://docs.spring.io/spring-boot/4.2/reference/index.html) and Spring Framework 7.1.1 reference (https://docs.spring.io/spring-framework/reference/7.1/index.html), accessed 2026-12-23: request handling, IoC, transactions.
- JEP 444 Virtual Threads (https://openjdk.org/jeps/444), accessed 2026-12-23: virtual threads are JDK-managed threads that run on carrier threads only while executing.
- JEP 491 Synchronizing Virtual Threads without Pinning (https://openjdk.org/jeps/491), accessed 2026-12-23: blocking inside synchronized/Object.wait unmounts virtual threads.
- `book/01-java-27/03-virtual-threads.md` and `code/java-virtual-threads/` (6 tests): semaphore backpressure instead of pooling virtual threads.
- `book/10-distributed-systems/README.md`: volume scope covers failure, consistency, resilience, and distributed patterns.


## Open questions

- None blocking. Claims about repository workflow are backed by the local files and
  gates listed above; runtime claims cite official Java/Spring documentation.
