---
id: 06.graphql-grpc-alternatives
title: GraphQL, gRPC, and Alternatives
part: 06-api-design
chapter: 6
level: senior
status: outline
verified_at: null
versions:
  java: '27'
  spring-boot: 4.2.1
sources: []
prerequisites: []
related: []
tags:
- api
- grpc
- graphql
---

# GraphQL, gRPC, and Alternatives

> **Status:** outline — structure only, no verified claims yet.
> Author this chapter via `meta/authoring-protocol.md` (research packet → draft → independent verification).

## 1. Why it matters / mental model

- **Why it matters:** REST is not always the right API style; GraphQL/gRPC/streaming solve different client, schema, performance, and streaming problems with different operational costs.
- **Mental model:** choose by interaction shape — resource CRUD/caching (REST), client-shaped graphs (GraphQL), typed high-throughput RPC/streaming (gRPC), server push (SSE/WebSocket).
- **Learning outcomes:** design GraphQL schema/resolvers; define gRPC protobuf services; explain trade-offs; choose transport and migrate safely.
- **Prerequisites / artifact:** REST principles, HTTP/2 basics; lab with a small GraphQL schema and gRPC service, plus a comparison ADR.

## 2. How it works (deep dive)

- GraphQL: schema SDL/types/queries/mutations/subscriptions, resolvers, context/auth, variables/fragments/directives, error model, introspection, schema evolution/retirement.
- GraphQL performance/ops: N+1 resolvers, DataLoader/batching, query depth/complexity limits, persisted queries, caching, persisted response strategies, subscriptions/transport.
- gRPC: Protocol Buffers messages/services, unary/server/client/bidirectional streaming, HTTP/2 framing, metadata/interceptors, status codes/error model, deadlines/cancellation, code generation.
- gRPC in Spring: starter/server, client stubs, interceptors, health/reflection, testing, TLS/mTLS, load balancing/proxies.
- GraphQL in Spring: controller/schema mapping, runtime wiring, exception handling, testing, security/query limits; verify current Spring GraphQL version.
- Realtime alternatives: SSE vs WebSocket vs gRPC streaming vs polling; backpressure/connection management.
- Decision criteria: contract/typing, browser support, caching/proxies, performance, observability, tooling, team skills, operational cost.
- Migration patterns: strangler/BFF adapter, REST + gRPC internal/external split, schema federation caveats.

## 3. Modern usage (java 27 / spring-boot 4.2.1)

- **Version-pinned setup:** Boot 4.2.1, Java 27; Spring GraphQL and Spring gRPC/protobuf modules with versions verified in research; Testcontainers/in-process tests.
- **Guided labs:** GraphQL schema/resolver + DataLoader batching test; gRPC unary + streaming service test with deadline/cancellation; compare with REST endpoint using same data.
- **Best practices:** schema-first contracts; depth/complexity limits; deadlines/retries; generated code pinned; auth per field/service; observe per-resolver/RPC latency.
- **Code module (planned):** `code/java-graphql-grpc/` — not written.

## 4. Latest capabilities in the pinned version (current APIs only)

- Spring GraphQL and gRPC Java current releases compatible with Spring Boot 4.2.1.
- Protocol trade-offs, schema design, and observability.

## 5. Alternatives and trade-offs

- **REST vs GraphQL:** REST is cache/proxy-friendly and simple per endpoint; GraphQL reduces over/under-fetching but adds query complexity/N+1/security limits.
- **REST/GraphQL vs gRPC:** gRPC is fast/typed/streaming but browser/proxy/tooling friction; keep REST/GraphQL at edge and gRPC internal if helpful.
- **SSE vs WebSocket:** SSE is simple one-way server push over HTTP; WebSocket gives bidirectional but state/connection/scaling complexity.
- **Schema-first vs code-first:** schema-first aligns clients/teams; code-first is faster for small internal services.
- **When to keep REST:** public CRUD, caching/CDN, simple clients, file upload/download, and broad compatibility.

## 6. Decision guide

| Situation | Prefer | Avoid / note |
|---|---|---|
| Public resource API with HTTP caching | REST | GraphQL/gRPC for simple CRUD |
| Client needs flexible graph/fields | GraphQL + depth/complexity limits | Unbounded queries/N+1 |
| Internal service-to-service typed RPC | gRPC + deadlines | Browser-facing direct gRPC dependency |
| One-way live updates | SSE | WebSocket when only server push needed |
| Bidirectional realtime | WebSocket/gRPC streaming with backpressure | Polling at high frequency |

## 7. Production checklist

- [ ] Query depth/complexity/timeouts and payload limits configured.
- [ ] Deadlines/cancellation propagated for RPC/streaming.
- [ ] Auth/authz enforced per resolver/service/method; introspection protected if needed.
- [ ] Schema/registry/versioning and generated-code pipeline controlled.
- [ ] Latency/error metrics per resolver/RPC and tracing propagated.

## 8. Pitfalls

1. **GraphQL N+1 resolvers** — one field per row queries DB; use DataLoader/batching and query analysis.
2. **Unbounded GraphQL queries** — expensive/introspection abuse; add depth/complexity/rate limits.
3. **gRPC without deadlines** — slow calls hang threads/connections; set and propagate deadlines.
4. **Ignoring proxies/browsers** — HTTP/2/gRPC-web requirements break deployments; plan edge support.
5. **Mixing error models** — GraphQL errors, gRPC status codes, and HTTP ProblemDetail differ; document client handling.

## 9. Verified example

Path: `code/` — not written yet.

- **Planned lab:** GraphQL schema/resolver + DataLoader batching test; gRPC unary/streaming service test with deadline; comparison ADR with REST.
- **Evidence required at verification:** Gradle test output, schema/proto artifacts, and pinned Spring/protocol docs.

## 10. Self-check

1. Which problem does GraphQL solve better than REST?
2. How does gRPC streaming differ from SSE/WebSocket?
3. How do you prevent GraphQL N+1 and abusive queries?
4. When would you keep gRPC internal behind a REST/GraphQL edge?

## 11. Sources

- **Target official sources:** GraphQL specification, Spring GraphQL reference, gRPC/Protocol Buffers docs, Spring gRPC docs, MDN SSE/WebSocket docs.
- **Volume books:** Designing Web APIs; API Design Patterns; Enterprise Integration Patterns.
- **Packet plan:** create `sources/excerpts/06-graphql-grpc-alternatives.md` with official excerpts and book locators.

## 12. Changelog

- 2026-12-17: created (outline).
- 2026-12-22: detailed chapter-specific outline added (plan only, no verified claims).
- 2026-12-23: migrated outline to Java 27 / Spring Boot 4.2.1 latest-only coverage.
