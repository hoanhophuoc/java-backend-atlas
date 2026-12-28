# Java Backend Atlas

A living, version-aware, source-cited English knowledge base for backend development
with **Java 27** and **Spring Boot 4.2.1**.

> **Status:** Phase 1 in progress — Phase 0 foundation, sources registry, and audits are
> in place; 85 chapters are `verified` and 0 remain `outline`. Chapters ship through the
> research-packet → draft → independent verification pipeline
> (`meta/authoring-protocol.md`).

## Full curriculum

See **[Full Curriculum (Approved, Revision 4)](curriculum.md)** for the complete
24-volume, 213-chapter zero-to-master outline (all volumes, all chapters, and
learning tracks). The volume table below lists the current book files, which still
use the old 16-volume layout until the structural renumber commit.

## How to read the Atlas

1. Start with [00 Orientation](00-orientation/index.md) for learning paths and mental models.
2. Follow a volume in order, or jump to a chapter using search.
3. Every chapter states pinned versions and links its sources; `verified` means an
   independent verifier checked the claims against a research packet.

## Volumes (current files)

| # | Volume | What it covers |
|---|---|---|
| 00 | [Orientation](00-orientation/index.md) | How to use the Atlas, learning paths, mental models |
| 01 | [Java 27](01-java-27/index.md) | Language, concurrency, JVM, memory, performance |
| 02 | [Spring Boot 4.2.1](02-spring-boot-4-2/index.md) | Spring Framework 7.1.1, IoC, autoconfig, web, testing |
| 03 | [Persistence](03-persistence/index.md) | JPA, Hibernate 7, Spring Data, transactions |
| 04 | [Data Stores](04-data-stores/index.md) | PostgreSQL 19, Redis 8.12, MongoDB 9, SQL modeling |
| 05 | [Messaging & EDA](05-messaging-eda/index.md) | Kafka 4, Spring Kafka, streams, event-driven patterns |
| 06 | [API Design](06-api-design/index.md) | REST, ProblemDetail, validation, OpenAPI |
| 07 | [Security](07-security/index.md) | Spring Security 7, authn/authz, OWASP, crypto |
| 08 | [Testing](08-testing/index.md) | JUnit 6, AssertJ, Testcontainers, Boot test slices |
| 09 | [Architecture](09-architecture/index.md) | Modular monolith, DDD, hexagonal, trade-offs |
| 10 | [Distributed Systems](10-distributed-systems/index.md) | Failure modes, consistency, resilience, idempotency |
| 11 | [Observability & JVM](11-observability-jvm/index.md) | Micrometer, OpenTelemetry, GC tuning, profiling |
| 12 | [Build & Delivery](12-build-delivery/index.md) | Gradle, Docker, Kubernetes, CI/CD, AWS, GraalVM native images |
| 13 | [Spring AI](13-spring-ai/index.md) | Spring AI 2.1, RAG, tools, MCP, evaluation |
| 14 | [Engineering Craft](14-engineering-craft/index.md) | Code quality, reviews, docs, refactoring |
| 15 | [Career](15-career/index.md) | Levels, system design interviews, communication |

## Searching

- Site search: built into the generated site (`zensical build`).
- Agent/human hybrid search over book + sources: `scripts/kb_search.sh query "..."` (qmd:
  BM25 + embeddings + reranker; MCP server available via `npx qmd mcp`).

## Source policy

Official documentation and API references first, curated books second, bookmarks/blogs/
videos third. Versions come from `sources/registry/versions.yaml` (verified with dates).
