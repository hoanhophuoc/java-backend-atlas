---
id: 06.graphql-grpc-alternatives
title: GraphQL, gRPC, and Alternatives
part: 06-api-design
chapter: 6
level: senior
status: verified
verified_at: "2026-12-23"
versions:
  java: "27"
  spring-boot: "4.2.1"
  spring-graphql: "2.1.1"
  graphql-java: "26.2"
  graphql-spec: "September 2026"
  spring-grpc: "1.1.2"
  grpc-java: "1.84.1"
  protobuf: "4.36.2"
sources:
  - id: graphql-spec-2026
    type: official
    locator: "GraphQL Specification, September 2026 Edition"
    url: "https://spec.graphql.org/September2026/"
  - id: graphql-spec-release-blog
    type: official
    locator: "GraphQL Foundation: September 2026 GraphQL Spec released"
    url: "https://graphql.org/blog/2026-11-13-september-2026-graphql-spec/"
  - id: boot-421-release
    type: official
    locator: "Spring Boot 4.2.1 Release Notes"
    url: "https://github.com/spring-projects/spring-boot/releases/tag/v4.2.1"
  - id: boot-42-graphql
    type: official
    locator: "Spring Boot 4.2 Reference: Spring for GraphQL"
    url: "https://docs.spring.io/spring-boot/4.2/reference/web/spring-graphql.html"
  - id: spring-graphql-controllers
    type: official
    locator: "Spring for GraphQL 2.1: Annotated Controllers"
    url: "https://docs.spring.io/spring-graphql/reference/2.1/controllers.html"
  - id: spring-graphql-data
    type: official
    locator: "Spring for GraphQL 2.1: Data"
    url: "https://docs.spring.io/spring-graphql/reference/2.1/data.html"
  - id: spring-graphql-testing
    type: official
    locator: "Spring for GraphQL 2.1: Testing"
    url: "https://docs.spring.io/spring-graphql/reference/2.1/testing.html"
  - id: boot-42-grpc
    type: official
    locator: "Spring Boot 4.2 Reference: gRPC"
    url: "https://docs.spring.io/spring-boot/4.2/reference/io/grpc.html"
  - id: spring-grpc-server
    type: official
    locator: "Spring gRPC 1.1: gRPC Server"
    url: "https://docs.spring.io/spring-grpc/reference/1.1/server.html"
  - id: spring-grpc-client
    type: official
    locator: "Spring gRPC 1.1: gRPC Clients"
    url: "https://docs.spring.io/spring-grpc/reference/1.1/client.html"
  - id: grpc-core-concepts
    type: official
    locator: "gRPC: Core Concepts"
    url: "https://grpc.io/docs/what-is-grpc/core-concepts/"
  - id: protobuf-proto3
    type: official
    locator: "Protocol Buffers Language Guide (proto 3)"
    url: "https://protobuf.dev/programming-guides/proto3/"
  - id: mdn-sse
    type: official
    locator: "MDN: Using Server-Sent Events"
    url: "https://developer.mozilla.org/en-US/docs/Web/API/Server-sent_events/Using_server-sent_events"
  - id: mdn-websockets
    type: official
    locator: "MDN: WebSockets API"
    url: "https://developer.mozilla.org/en-US/docs/Web/API/WebSockets_API"
  - id: boot-421-bom
    type: official
    locator: "Spring Boot 4.2.1 BOM"
    url: "https://repo1.maven.org/maven2/org/springframework/boot/spring-boot-dependencies/4.2.1/spring-boot-dependencies-4.2.1.pom"
  - id: packet-06-graphql-grpc-alternatives
    type: internal
    locator: "sources/excerpts/06-graphql-grpc-alternatives.md"
prerequisites:
  - 06.rest-api-design-principles
  - 02.web-mvc-and-rest
related:
  - 05.event-driven-patterns
tags:
  - api
  - grpc
  - graphql
---

# GraphQL, gRPC, and Alternatives

> **TL;DR.** Choose by interaction shape: REST for resource-oriented HTTP/caching, GraphQL for client-shaped graphs over one schema, gRPC for typed high-throughput service RPC and streaming, SSE for one-way server push, and WebSocket for bidirectional sessions. GraphQL needs batching (`@BatchMapping`/DataLoader) and query limits; gRPC needs protobuf schemas, deadlines, and error-channel awareness. Boot 4.2.1 manages Spring GraphQL 2.1.1/GraphQL Java 26.2 and provides native `spring-boot-starter-grpc-server`/`-test` starters backed by Spring gRPC 1.1.2 and gRPC Java 1.84.1.

## 1. Why it matters / mental model

One API style cannot fit every interaction. A public catalogue with CDN caching fits REST; a mobile screen needing nested fields across many resources fits GraphQL; an internal service needing typed low-latency calls or server streaming fits gRPC; live one-way notifications fit SSE; chat/collaboration fits WebSocket. Each style changes contract tooling, error handling, security, caching, browser support, and operations.

Mental model:

| Need | Style | Primary cost |
|---|---|---|
| Resource CRUD, HTTP caches, broad clients | REST + OpenAPI | Endpoint-by-endpoint shape |
| Client-selected fields across a graph | GraphQL | Query cost control, N+1, caching |
| Typed internal RPC, streaming, high throughput | gRPC + Protobuf | Browser/proxy support, schemas/codegen |
| One-way server push | SSE | One-way only, connection limits |
| Bidirectional realtime | WebSocket | Stateful connections, scaling/backpressure |

## 2. How it works (deep dive)

**GraphQL language and schema.** GraphQL is a query language and execution engine for describing data requirements and interactions; the latest September 2026 edition was published on 12 November 2026 [GraphQL Specification](https://spec.graphql.org/September2026/), [release announcement](https://graphql.org/blog/2026-11-13-september-2026-graphql-spec/). A schema defines object types, fields, arguments, `Query`/`Mutation`/`Subscription` roots, enums, interfaces, unions, input types, and directives. Clients send a document with selected fields, variables, fragments, and directives; the server validates it against the schema and executes resolvers.

**GraphQL validation, errors, and evolution.** GraphQL returns HTTP `200` with a JSON `data` object and/or an `errors` array for execution/validation failures at the GraphQL layer; transport failures still use HTTP statuses. Clients should use variables instead of string interpolation, and servers should validate schema input and authorization per field. Evolve schemas with additive nullable fields and `@deprecated`; removing fields breaks clients. Introspection exposes the schema (useful for tooling; restrict in sensitive environments if needed).

**GraphQL performance.** Resolver-per-field execution causes N+1 queries when a list field's child resolver loads per parent. Spring GraphQL's `@BatchMapping` batches a field load given the list of source/parent objects, and `BatchLoaderRegistry`/`DataLoader` register mapped batch loaders [Spring GraphQL Controllers](https://docs.spring.io/spring-graphql/reference/2.1/controllers.html), [Spring GraphQL Data](https://docs.spring.io/spring-graphql/reference/2.1/data.html). Add query depth/complexity/timeout limits, pagination on list fields, persisted queries for trusted clients, and caching where safe. Avoid expensive unbounded queries and introspection abuse.

**GraphQL in Spring.** Boot 4.2 auto-configures Spring for GraphQL; add `spring-boot-starter-graphql` and a transport starter such as `spring-boot-starter-webmvc`. By default schemas live under `src/main/resources/graphql/**` with `.graphqls`/`.gqls` extensions [Boot Spring for GraphQL](https://docs.spring.io/spring-boot/4.2/reference/web/spring-graphql.html). Controllers use `@QueryMapping`, `@MutationMapping`, `@SchemaMapping`, `@BatchMapping`, and `@Argument`; Boot 4.2.1 manages Spring GraphQL 2.1.1 and GraphQL Java 26.2 [Boot 4.2.1 release](https://github.com/spring-projects/spring-boot/releases/tag/v4.2.1), [Boot BOM](https://repo1.maven.org/maven2/org/springframework/boot/spring-boot-dependencies/4.2.1/spring-boot-dependencies-4.2.1.pom).

Testing uses `GraphQlTester`; `HttpGraphQlTester` executes requests over HTTP via `WebTestClient` [Spring GraphQL Testing](https://docs.spring.io/spring-graphql/reference/2.1/testing.html). If the app also enables global Spring MVC API versioning that requires a version header, GraphQL HTTP requests must carry that header (the lab sends `X-API-Version: 1.1`) or the versioning strategy must exclude that path; GraphQL's schema is its own contract.

**gRPC and Protocol Buffers.** A `.proto` file defines services and messages; `protoc` generates typed Java classes and gRPC stubs [Protobuf proto3](https://protobuf.dev/programming-guides/proto3/). gRPC supports unary, server streaming, client streaming, and bidirectional streaming RPCs over HTTP/2; deadlines/timeouts bound call duration, metadata carries out-of-band key/value pairs, and calls terminate with a status code [gRPC Core Concepts](https://grpc.io/docs/what-is-grpc/core-concepts/). Use deadlines on every call and propagate cancellation; handle gRPC status codes separately from HTTP ProblemDetail. For browsers, gRPC needs gRPC-Web/a proxy or an HTTP edge.

**Spring gRPC and Boot 4.2.** Boot 4.2.1 manages Spring gRPC 1.1.2 and provides `spring-boot-starter-grpc-server`, `spring-boot-starter-grpc-client`, and test starters. Put `.proto` files in `src/main/proto`; the Boot Gradle plugin reacts to the `com.google.protobuf` plugin (`com.google.protobuf` plugin version 0.10.1 in the lab) and configures `protoc` and `protoc-gen-grpc-java` when the protobuf `grpc` plugin is configured [Boot gRPC](https://docs.spring.io/spring-boot/4.2/reference/io/grpc.html). Expose generated `BindableService` beans (for example with `@GrpcService`) and Boot registers them with the gRPC server; `GrpcServerFactory`/`GrpcChannelFactory` are the Spring gRPC abstractions [Spring gRPC Server](https://docs.spring.io/spring-grpc/reference/1.1/server.html), [Client](https://docs.spring.io/spring-grpc/reference/1.1/client.html). Boot 4.2.1 disables gRPC reflection by default; set `spring.grpc.server.reflection.enabled=true` only when reflection is needed [Boot 4.2.1 release](https://github.com/spring-projects/spring-boot/releases/tag/v4.2.1). Tests use `@AutoConfigureTestGrpcTransport` for the in-process transport; `@ImportGrpcClients(types = ...)` imports generated client stub beans and is used in tests here, not a test-only annotation [Boot gRPC](https://docs.spring.io/spring-boot/4.2/reference/io/grpc.html).

**Realtime alternatives.** Server-Sent Events (SSE) is a one-way server-to-client stream over HTTP using `text/event-stream` [MDN SSE](https://developer.mozilla.org/en-US/docs/Web/API/Server-sent_events/Using_server-sent_events); WebSocket provides a persistent bidirectional channel [MDN WebSockets](https://developer.mozilla.org/en-US/docs/Web/API/WebSockets_API); gRPC streaming offers typed unary/streaming patterns with HTTP/2; polling is simplest but scales poorly at high frequency. Choose by direction, browser/proxy support, backpressure needs, and connection state.

**When to keep REST.** Public CRUD, CDN/HTTP caching, file upload/download, simple clients, broad tooling, and resource-oriented contracts remain strong REST fits. Use GraphQL or gRPC behind an edge when their benefits justify the added operational and security surface.

## 3. Modern usage (Java 27 / Spring Boot 4.2.1)

GraphQL schema (`src/main/resources/graphql/book-api.graphqls`):

```graphql
type Query {
  book(id: ID!): Book
  books: [Book!]!
}

type Book {
  id: ID!
  title: String!
  author: Author!
}

type Author {
  id: ID!
  name: String!
}
```

Batched resolver (from `BookGraphQlController`):

```java
@Controller
public class BookGraphQlController {

    @QueryMapping
    BookNode book(@Argument String id) {
        return catalog.findById(id).map(this::toNode).orElse(null);
    }

    @QueryMapping
    List<BookNode> books() {
        return catalog.all().stream().map(this::toNode).toList();
    }

    @BatchMapping(typeName = "Book", field = "author")
    Map<BookNode, Author> author(List<BookNode> books) {
        authorBatchCalls.incrementAndGet();
        return books.stream().collect(Collectors.toMap(Function.identity(),
                node -> catalog.findAuthor(node.authorId())
                        .orElseThrow(() -> new IllegalStateException("Unknown author " + node.authorId()))));
    }
}
```

gRPC contract (`src/main/proto/catalog.proto`):

```protobuf
syntax = "proto3";

package bible.apidesign.catalog;

option java_package = "bible.apidesign.proto";
option java_multiple_files = true;

service CatalogService {
  rpc GetBook (BookRequest) returns (BookReply);
  rpc WatchBooks (WatchRequest) returns (stream BookReply);
  rpc SlowBook (BookRequest) returns (BookReply);
}

message BookRequest { string id = 1; }
message WatchRequest { repeated string ids = 1; }
message BookReply {
  string id = 1;
  string title = 2;
  string author = 3;
  int32 year = 4;
}
```

Spring gRPC service (from `CatalogGrpcService`): extend the generated `CatalogServiceGrpc.CatalogServiceImplBase`, annotate with `@GrpcService`, and call `responseObserver.onNext(...)`/`onCompleted()` or `onError(Status.NOT_FOUND...asRuntimeException())`. Client test setup in the lab:

```java
@SpringBootTest
@AutoConfigureTestGrpcTransport
@ImportGrpcClients(types = CatalogServiceGrpc.CatalogServiceBlockingStub.class)
class GrpcCatalogTest {

    @Autowired
    private CatalogServiceGrpc.CatalogServiceBlockingStub stub;

    @Test
    void deadlineExceededCancelsSlowCall() {
        assertThatThrownBy(() -> stub.withDeadlineAfter(100, TimeUnit.MILLISECONDS)
                .slowBook(BookRequest.newBuilder().setId("book-1").build()))
                .isInstanceOf(StatusRuntimeException.class)
                .satisfies(error -> assertThat(Status.fromThrowable(error).getCode())
                        .isEqualTo(Status.Code.DEADLINE_EXCEEDED));
    }
}
```

In the lab, Gradle protobuf setup applies `id("org.springframework.boot") version "4.2.1"` and `id("com.google.protobuf") version "0.10.1"`, configure `protobuf { protoc { artifact = "com.google.protobuf:protoc:4.36.2" } plugins { create("grpc") { artifact = "io.grpc:protoc-gen-grpc-java:1.84.1" } } }`; Boot's Gradle plugin configures the protobuf/gRPC generator when the `grpc` protobuf plugin is configured, and the lab build verifies this setup [Boot gRPC](https://docs.spring.io/spring-boot/4.2/reference/io/grpc.html).

## 4. Latest capabilities in the pinned version (current APIs only)

- GraphQL Specification September 2026 (published 12 November 2026) [spec](https://spec.graphql.org/September2026/); separate GraphQL over HTTP specification announcement in the release blog [release](https://graphql.org/blog/2026-11-13-september-2026-graphql-spec/).
- Spring GraphQL 2.1.1 / GraphQL Java 26.2 managed by Boot 4.2.1 [Boot 4.2.1 release](https://github.com/spring-projects/spring-boot/releases/tag/v4.2.1).
- Boot 4.2.1 native gRPC starters (`spring-boot-starter-grpc-server`, `-grpc-client`, `-grpc-server-test`) backed by Spring gRPC 1.1.2 and gRPC Java 1.84.1 [Boot gRPC](https://docs.spring.io/spring-boot/4.2/reference/io/grpc.html).
- `@AutoConfigureTestGrpcTransport` for in-process gRPC tests and `@ImportGrpcClients` to import generated client stubs [Boot gRPC](https://docs.spring.io/spring-boot/4.2/reference/io/grpc.html).
- `@BatchMapping` / `BatchLoaderRegistry` for GraphQL batching [Spring GraphQL Controllers](https://docs.spring.io/spring-graphql/reference/2.1/controllers.html).

## 5. Alternatives and trade-offs

- **REST vs GraphQL:** REST is cache/proxy-friendly with per-endpoint semantics; GraphQL reduces over/under-fetching but adds query-cost control, N+1 risk, authorization-per-field, and caching complexity.
- **REST/GraphQL vs gRPC:** gRPC is typed, efficient, and streaming-capable but has browser/proxy friction and tooling requirements; keep gRPC internal where possible.
- **SSE vs WebSocket vs gRPC streaming:** SSE is simple one-way push over HTTP; WebSocket gives bidirectional but stateful scaling/backpressure; gRPC streaming gives typed streaming between services.
- **Schema-first vs code-first:** schema-first aligns clients and teams; code-first is faster for small internal services but less reviewable.
- **Batching vs per-field queries:** `@BatchMapping`/DataLoader removes N+1; complexity in batching/authorization must be tested.
- **When to keep REST:** public CRUD, HTTP caching/CDN, file transfers, simple clients, and broad compatibility.

## 6. Decision guide

| Situation | Prefer | Avoid / note |
|---|---|---|
| Public resource API with HTTP caching | REST + OpenAPI | GraphQL/gRPC for simple CRUD |
| Client needs flexible field selection | GraphQL + `@BatchMapping`/DataLoader + limits | Unbounded queries/N+1 |
| Internal typed RPC or streaming | gRPC + `.proto` + deadlines | Direct browser gRPC without edge support |
| One-way live updates | SSE | WebSocket when only server push is needed |
| Bidirectional realtime | WebSocket or gRPC bidi streaming | High-frequency polling |
| gRPC reflection in production | Explicitly opt in only if required | Assuming reflection is on by default |

## 7. Production checklist

- [ ] GraphQL query depth/complexity/timeouts, pagination, and payload limits are configured; introspection policy is explicit.
- [ ] GraphQL N+1 paths use batch loading and are tested for batch count.
- [ ] gRPC deadlines/cancellation are set and propagated; status codes and retries are mapped consistently.
- [ ] Generated GraphQL/protobuf code is reproducible and built from reviewed schemas; versions pinned.
- [ ] Auth/authz is enforced per resolver/RPC; TLS/mTLS is configured for gRPC where needed.
- [ ] Metrics/traces cover per-resolver/per-RPC latency and errors.

## 8. Pitfalls

1. **GraphQL N+1 resolvers:** each child field queries per parent; use `@BatchMapping`/DataLoader and verify batch counts.
2. **Unbounded GraphQL queries:** expensive nested queries and introspection abuse; add depth/complexity/timeouts.
3. **gRPC without deadlines:** slow calls hold resources; set deadlines and handle `DEADLINE_EXCEEDED`.
4. **Expecting browser gRPC support:** browsers need gRPC-Web and proxy support; terminate at an HTTP edge or use REST/GraphQL externally.
5. **Mixing error models:** GraphQL errors, gRPC status codes, and HTTP ProblemDetail differ; document client handling per protocol.
6. **Forgetting the MVC version header on GraphQL:** global API versioning can reject GraphQL requests without the header; test the endpoint with the configured versioning strategy.

## 9. Verified example

`code/java-api-design/` runs Java 27 / Spring Boot 4.2.1 with Spring GraphQL 2.1.1 / GraphQL Java 26.2 and Spring gRPC 1.1.2 / gRPC Java 1.84.1 / Protobuf 4.36.2.

- `GraphQlApiTest` (2 tests):
  - `queryReturnsSelectedFieldsAndBatchesAuthorsOnce`: `HttpGraphQlTester` over a random-port server executes `{ books { id title author { name } } }` and checks titles/authors; `BookGraphQlController.authorBatchCalls()` increases by exactly one for the whole list.
  - `queryWithVariableFetchesSingleBook`: a query variable fetches `book-2` with title `Clean Code` and author `Robert C. Martin`.
- `GrpcCatalogTest` (3 tests, `@AutoConfigureTestGrpcTransport`):
  - `unaryGetBookReturnsTypedReply`: `GetBook("book-1")` returns typed `BookReply` (Effective Java, Joshua Bloch, 2018).
  - `serverStreamingEmitsOneReplyPerRequestedBook`: `WatchBooks(["book-1", "book-4"])` yields both titles in order.
  - `deadlineExceededCancelsSlowCall`: `SlowBook` with a 100 ms deadline fails with gRPC `DEADLINE_EXCEEDED`.

Run:

```bash
cd code/java-api-design
./gradlew --no-daemon test build
```

The module passes 28 tests.

## 10. Self-check

1. Which problem does GraphQL solve better than REST, and what new costs does it add?
2. How do `@BatchMapping` and DataLoader prevent N+1 queries?
3. What are the four gRPC RPC shapes, and why are deadlines required?
4. When would you choose SSE versus WebSocket versus gRPC streaming?
5. When should gRPC remain internal behind a REST or GraphQL edge?

## 11. Sources

| # | Source | Type | Used for | Verified |
|---|---|---|---|---|
| 1 | [GraphQL Specification September 2026](https://spec.graphql.org/September2026/) and [release blog](https://graphql.org/blog/2026-11-13-september-2026-graphql-spec/) | official | Current GraphQL spec edition and release highlights | 2026-12-23 |
| 2 | [Boot 4.2.1 release](https://github.com/spring-projects/spring-boot/releases/tag/v4.2.1) and [Boot 4.2.1 BOM](https://repo1.maven.org/maven2/org/springframework/boot/spring-boot-dependencies/4.2.1/spring-boot-dependencies-4.2.1.pom) | official | Spring GraphQL 2.1.1, GraphQL Java 26.2, Spring gRPC 1.1.2, gRPC Java 1.84.1, protobuf 4.36.2, reflection default | 2026-12-23 |
| 3 | [Boot 4.2 Spring for GraphQL](https://docs.spring.io/spring-boot/4.2/reference/web/spring-graphql.html) | official | GraphQL starter, schema locations, transports | 2026-12-23 |
| 4 | [Spring GraphQL Controllers](https://docs.spring.io/spring-graphql/reference/2.1/controllers.html), [Data](https://docs.spring.io/spring-graphql/reference/2.1/data.html), [Testing](https://docs.spring.io/spring-graphql/reference/2.1/testing.html) | official | `@QueryMapping`, `@BatchMapping`, `BatchLoaderRegistry`, `HttpGraphQlTester` | 2026-12-23 |
| 5 | [Boot 4.2 gRPC](https://docs.spring.io/spring-boot/4.2/reference/io/grpc.html), [Spring gRPC Server](https://docs.spring.io/spring-grpc/reference/1.1/server.html), [Client](https://docs.spring.io/spring-grpc/reference/1.1/client.html) | official | Boot gRPC starters, proto plugin setup, `@GrpcService`, test transport | 2026-12-23 |
| 6 | [gRPC Core Concepts](https://grpc.io/docs/what-is-grpc/core-concepts/) and [Protobuf proto3](https://protobuf.dev/programming-guides/proto3/) | official | RPC shapes, deadlines, metadata, status codes, proto schema | 2026-12-23 |
| 7 | [MDN SSE](https://developer.mozilla.org/en-US/docs/Web/API/Server-sent_events/Using_server-sent_events) and [WebSockets](https://developer.mozilla.org/en-US/docs/Web/API/WebSockets_API) | official | One-way push vs bidirectional channel trade-offs | 2026-12-23 |
| 8 | `sources/excerpts/06-graphql-grpc-alternatives.md` | internal | Packet excerpts and lab evidence | 2026-12-23 |

## 12. Changelog

- 2026-12-17: created (outline).
- 2026-12-22: detailed outline added.
- 2026-12-23: migrated outline to Java 27 / Boot 4.2.1; authored and verified with packet, lab, and verification record.
