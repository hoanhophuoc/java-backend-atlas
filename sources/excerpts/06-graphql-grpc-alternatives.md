---
id: packet.06.graphql-grpc-alternatives
chapter: 06.graphql-grpc-alternatives
created: 2026-12-23
updated: 2026-12-23
versions: { java: "27", spring_boot: "4.2.1", spring_graphql: "2.1.1", graphql_java: "26.2", spring_grpc: "1.1.2", grpc_java: "1.84.1", protobuf: "4.36.2" }
status: complete
---

# Research Packet: GraphQL, gRPC, and Alternatives

## Official excerpts (accessed 2026-12-23)

- GraphQL Specification September 2026 — https://spec.graphql.org/September2026/
  - Latest GraphQL specification release (published 12 November 2026); defines the query language, type system/schema, validation, execution, introspection, and response/error model. GraphQL is transport-agnostic.
- GraphQL Foundation release announcement — https://graphql.org/blog/2026-11-13-september-2026-graphql-spec/
  - September 2026 edition released; highlights include directives-on-directives, stronger `@oneOf` validation, clearer fragments, and empty selection sets. GraphQL over HTTP has a separate specification at https://http-spec.graphql.org/September2026/.
- Spring Boot 4.2.1 release — https://github.com/spring-projects/spring-boot/releases/tag/v4.2.1
  - Upgrades to Spring Framework 7.1.1, Spring GraphQL 2.1.1; Boot 4.2.1 no longer enables gRPC reflection by default (`spring.grpc.server.reflection.enabled` needs to be `true` to enable it).
- Spring Boot 4.2 Spring for GraphQL — https://docs.spring.io/spring-boot/4.2/reference/web/spring-graphql.html
  - `spring-boot-starter-graphql` is required; add a transport starter such as `spring-boot-starter-webmvc`. Schema files `.graphqls`/`.gqls` are loaded from `src/main/resources/graphql/**` by default.
- Spring GraphQL 2.1 Controllers — https://docs.spring.io/spring-graphql/reference/2.1/controllers.html
  - `@Controller` methods use `@QueryMapping`, `@SchemaMapping`, and `@BatchMapping`. A `@BatchMapping` handler batches loading for a field given the list of source/parent objects; method argument can also use `@Argument`.
- Spring GraphQL 2.1 Data — https://docs.spring.io/spring-graphql/reference/2.1/data.html
  - `BatchLoaderRegistry` registers mapped batch loading functions; `DataLoader` arguments load entities per request.
- Spring GraphQL 2.1 Testing — https://docs.spring.io/spring-graphql/reference/2.1/testing.html
  - `GraphQlTester` is transport-independent; `HttpGraphQlTester` uses `WebTestClient` to execute GraphQL requests over HTTP. `WebTestClient.Builder` can be supplied via `HttpGraphQlTester.builder(clientBuilder)` with headers configured.
- Spring Boot 4.2 gRPC — https://docs.spring.io/spring-boot/4.2/reference/io/grpc.html
  - Boot provides `spring-boot-starter-grpc-server`, `spring-boot-starter-grpc-client`, and test starters. `.proto` files go in `src/main/proto`; the Boot Gradle plugin reacts to the `com.google.protobuf` plugin, configures `protoc` and `protoc-gen-grpc-java` when the `grpc` plugin is configured, and generated `BindableService` beans are exposed automatically. `@GrpcService` marks a service implementation. `@AutoConfigureTestGrpcTransport` replaces gRPC channels with in-process test transport; `@ImportGrpcClients(types = ...)` injects generated stubs. Set `spring.grpc.server.port=0` for random ports.
- Spring gRPC 1.1 Reference — https://docs.spring.io/spring-grpc/reference/1.1/server.html and https://docs.spring.io/spring-grpc/reference/1.1/client.html
  - `GrpcServerFactory` plus `BindableService` beans expose gRPC services; clients use `GrpcChannelFactory` / generated stubs; Spring Boot provides auto-configuration and starter POMs.
- gRPC Core Concepts — https://grpc.io/docs/what-is-grpc/core-concepts/
  - gRPC defines unary, server streaming, client streaming, and bidirectional streaming RPCs; deadlines/timeouts bound RPC duration; metadata carries non-payload key/value data; RPCs terminate with status codes.
- Protocol Buffers Language Guide (proto 3) — https://protobuf.dev/programming-guides/proto3/
  - Proto3 schema defines messages, fields with tags, services, and RPC methods; protoc generates typed language code.
- MDN Server-Sent Events — https://developer.mozilla.org/en-US/docs/Web/API/Server-sent_events/Using_server-sent_events
  - SSE is a one-way server-to-client push over HTTP with `text/event-stream`.
- MDN WebSockets API — https://developer.mozilla.org/en-US/docs/Web/API/WebSockets_API
  - WebSocket provides a persistent bidirectional client-server channel over a single TCP connection.
- GraphQL Java 26.2 / Spring GraphQL 2.1.1 / gRPC Java 1.84.1 / Protobuf 4.36.2 — managed by Boot 4.2.1 BOM: https://repo1.maven.org/maven2/org/springframework/boot/spring-boot-dependencies/4.2.1/spring-boot-dependencies-4.2.1.pom

## Lab evidence (`code/java-api-design/`, 2026-12-23)

- `src/main/resources/graphql/book-api.graphqls`: `Query { book(id: ID!): Book, books: [Book!]! }`; `Book { id, title, author: Author! }`; `Author { id, name }`.
- `BookGraphQlController` uses `@QueryMapping`, `@Argument`, and `@BatchMapping(typeName = "Book", field = "author")` returning `Map<BookNode, Author>`.
- `GraphQlApiTest` (2 tests): `HttpGraphQlTester` over a live random-port server with `X-API-Version: 1.1` queries selected fields and asserts authors for multiple books cause exactly one batch call; a variable query fetches `book-2`.
  - Note: with global MVC API versioning requiring a version header, the GraphQL HTTP request includes `X-API-Version: 1.1` in this lab; GraphQL has its own schema contract.
- `src/main/proto/catalog.proto`: `CatalogService` with unary `GetBook`, server-streaming `WatchBooks`, and unary `SlowBook`; generated Java package `bible.apidesign.proto`.
- `CatalogGrpcService` extends `CatalogServiceGrpc.CatalogServiceImplBase` and is annotated `@GrpcService`.
- `GrpcCatalogTest` (3 tests): `@AutoConfigureTestGrpcTransport` + `@ImportGrpcClients` injected blocking stub; unary `GetBook` returns typed `BookReply`; `WatchBooks` streams two replies in order; `SlowBook` with a 100 ms deadline throws `DEADLINE_EXCEEDED`.

## Open questions

- None blocking. GraphQL depth/complexity instrumentation, persisted queries, gRPC TLS/mTLS/interceptors, and cross-language streaming backpressure are covered from official docs in prose; the lab demonstrates query batching and gRPC unary/streaming/deadline behavior.
