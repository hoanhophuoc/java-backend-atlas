---
chapter: 06.06-graphql-grpc-alternatives
verifier: independent researcher-web source check (fresh context)
date: 2026-12-23
result: pass
---

# Verification: GraphQL, gRPC, and Alternatives

## Claims checked

| # | Claim | Source | Match? |
|---|---|---|---|
| 1 | GraphQL specification latest edition is September 2026 (published 12 Nov 2026); URLs spec.graphql.org/September2026/ and graphql.org/blog/2026-11-13-september-2026-graphql-spec/ resolve. | GraphQL specification; GraphQL Foundation announcement | yes |
| 2 | Boot 4.2.1 manages Spring GraphQL 2.1.1 and GraphQL Java 26.2; schema default locations classpath:graphql/**; @QueryMapping/@BatchMapping/@Argument; BatchLoaderRegistry; HttpGraphQlTester. | Boot 4.2.1 release/BOM; Boot 4.2 Spring for GraphQL; Spring GraphQL 2.1 docs | yes |
| 3 | Boot 4.2 native gRPC starters include server, client, and test starters; Boot Gradle plugin configures protobuf/gRPC generation when protobuf grpc plugin is configured; @GrpcService binds generated services. | Boot 4.2 gRPC reference; Spring gRPC 1.1 server/client docs; lab build | yes (exact plugin 0.10.1 + artifact setup verified by lab build, not vendor docs) |
| 4 | @AutoConfigureTestGrpcTransport enables in-process test transport; @ImportGrpcClients imports generated client stubs (not a test-only annotation). | Boot 4.2 gRPC reference; ImportGrpcClients API | yes |
| 5 | gRPC supports unary/server/client/bidi streaming, deadlines, metadata, status codes; SSE is one-way text/event-stream; WebSocket is bidirectional. | gRPC Core Concepts; Protobuf proto3; MDN SSE; MDN WebSockets | yes |
| 6 | Boot 4.2.1 disables gRPC reflection by default with spring.grpc.server.reflection.enabled opt-in. | Boot 4.2.1 release notes | yes |
| 7 | Lab verifies batched author loading once, GraphQL variable query with X-API-Version header, unary gRPC reply, server streaming two replies, and 100 ms deadline DEADLINE_EXCEEDED. | GraphQlApiTest and GrpcCatalogTest local run | yes |

## Code and gates

- [x] Lab tests for this chapter pass on Java 27 / Spring Boot 4.2.1 (`code/java-api-design/`).
- [x] `./gradlew --no-daemon test build` in `code/java-api-design` — 28 tests, 0 failures.
- [x] Repository gates run after bookkeeping update.

## Findings

No blocking findings. Clarified @ImportGrpcClients is not test-only, framing of the lab protobuf plugin setup, and that exact Boot-managed Spring gRPC 1.1.2 version is confirmed from the Boot 4.2.1 BOM/lab dependency resolution. The independent verifier could not read local workspace files; claim lists and official URLs were supplied and checked against public official sources, and lab behavior was checked by the local test run.

## Verdict

pass — chapter is authored from current-only evidence and marked `verified` with `verified_at: 2026-12-23`.
