---
id: 05.messaging-alternatives
title: RabbitMQ, SQS, and Broker Trade-offs
part: 05-messaging-eda
chapter: 5
level: senior
status: verified
verified_at: "2026-12-23"
versions:
  java: "27"
  spring-boot: "4.2.1"
  spring-amqp: "4.2.1"
  rabbitmq: "4.4.2"
  aws-sdk-sqs: "2.61.7"
  kafka-clients: "4.4.0"
  gradle: "9.9.4"
sources:
  - id: boot-42-amqp
    type: official
    locator: "Spring Boot 4.2 Reference: AMQP"
    url: "https://docs.spring.io/spring-boot/4.2/reference/messaging/amqp.html"
  - id: rabbitmq-44-exchanges
    type: official
    locator: "RabbitMQ 4.4 Documentation: Exchanges"
    url: "https://www.rabbitmq.com/docs/exchanges"
  - id: rabbitmq-44-confirms
    type: official
    locator: "RabbitMQ 4.4 Documentation: Consumer Acknowledgments and Publisher Confirms"
    url: "https://www.rabbitmq.com/docs/confirms"
  - id: rabbitmq-44-nack
    type: official
    locator: "RabbitMQ 4.4 Documentation: Negative Acknowledgments"
    url: "https://www.rabbitmq.com/docs/nack"
  - id: rabbitmq-44-prefetch
    type: official
    locator: "RabbitMQ 4.4 Documentation: Consumer Prefetch"
    url: "https://www.rabbitmq.com/docs/consumer-prefetch"
  - id: rabbitmq-44-queues
    type: official
    locator: "RabbitMQ 4.4 Documentation: Queues"
    url: "https://www.rabbitmq.com/docs/queues"
  - id: rabbitmq-44-quorum
    type: official
    locator: "RabbitMQ 4.4 Documentation: Quorum Queues"
    url: "https://www.rabbitmq.com/docs/quorum-queues"
  - id: rabbitmq-44-dlx
    type: official
    locator: "RabbitMQ 4.4 Documentation: Dead Letter Exchanges"
    url: "https://www.rabbitmq.com/docs/dlx"
  - id: spring-amqp-42-template
    type: official
    locator: "Spring AMQP 4.2: RabbitTemplate"
    url: "https://docs.spring.io/spring-amqp/reference/4.2/amqp/template.html"
  - id: spring-amqp-42-listener
    type: official
    locator: "Spring AMQP 4.2: Annotation-Driven Listeners and Container Attributes"
    url: "https://docs.spring.io/spring-amqp/reference/4.2/amqp/receiving-messages/async-annotation-driven.html"
  - id: spring-amqp-42-converter
    type: official
    locator: "Spring AMQP 4.2: Message Converters"
    url: "https://docs.spring.io/spring-amqp/reference/4.2/amqp/message-converters.html"
  - id: sqs-standard-queues
    type: official
    locator: "Amazon SQS Developer Guide: Standard Queues"
    url: "https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/standard-queues.html"
  - id: sqs-fifo-queues
    type: official
    locator: "Amazon SQS Developer Guide: FIFO Queues"
    url: "https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/sqs-fifo-queues.html"
  - id: sqs-visibility-timeout
    type: official
    locator: "Amazon SQS Developer Guide: Visibility Timeout"
    url: "https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/sqs-visibility-timeout.html"
  - id: sqs-dlq
    type: official
    locator: "Amazon SQS Developer Guide: Dead-Letter Queues"
    url: "https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/sqs-dead-letter-queues.html"
  - id: sqs-polling-quotas
    type: official
    locator: "Amazon SQS Developer Guide: Polling, Quotas, and Batch Actions"
    url: "https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/sqs-short-and-long-polling.html"
  - id: sqs-iam-encryption
    type: official
    locator: "Amazon SQS Developer Guide: IAM Permissions and Server-Side Encryption"
    url: "https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/sqs-server-side-encryption.html"
  - id: aws-sdk-sqs-examples
    type: official
    locator: "AWS SDK for Java v2: SQS Examples"
    url: "https://docs.aws.amazon.com/sdk-for-java/latest/developer-guide/examples-sqs-messages.html"
  - id: testcontainers-rabbitmq
    type: official
    locator: "Testcontainers for Java: RabbitMQ Module"
    url: "https://testcontainers.com/modules/rabbitmq/"
  - id: elasticmq
    type: reference
    locator: "ElasticMQ Project"
    url: "https://github.com/softwaremill/elasticmq"
  - id: packet-05-messaging-alternatives
    type: internal
    locator: "sources/excerpts/05-messaging-alternatives.md"
prerequisites:
  - 05.kafka-4-fundamentals
related:
  - 05.event-driven-patterns
tags:
  - messaging
  - architecture
---

# RabbitMQ, SQS, and Broker Trade-offs

> **TL;DR.** Pick the broker by delivery and routing needs, not by familiarity. Kafka is a partitioned replayable log for streams and high throughput. RabbitMQ routes messages through exchanges/bindings into queues with consumer acks, prefetch, quorum queues, and DLX. SQS is a managed queue API with standard at-least-once queues, FIFO message groups, visibility timeouts, long polling, and DLQ redrive. In Spring Boot 4.2, `spring-boot-starter-rabbitmq` provides the RabbitMQ AMQP 0.9.1 `RabbitTemplate`/`@RabbitListener` stack; `spring-boot-starter-amqp` is generic AMQP 1.0.

## 1. Why it matters / mental model

Messaging choices shape failure behavior, ordering, operations, and cost. Three models:

- **RabbitMQ:** producers publish to exchanges; exchanges route via bindings to queues; consumers ack/nack deliveries. Routing is flexible and broker-managed.
- **Amazon SQS:** a managed queue service; consumers receive messages, which become invisible for a visibility timeout; delete completes them; unacknowledged messages return. Standard is at-least-once/best-effort ordering; FIFO adds per-message-group ordering and dedupe.
- **Kafka:** durable partitioned log with consumer-group offsets and replay by offset/time.

In Spring Boot 4.2, the AMQP starter names matter [Boot 4.2 AMQP](https://docs.spring.io/spring-boot/4.2/reference/messaging/amqp.html):

| Starter | Protocol/client | Main API |
|---|---|---|
| `spring-boot-starter-amqp` | Generic AMQP 1.0 via Qpid ProtonJ2 | `spring.amqp.*`, generic AMQP 1.0 |
| `spring-boot-starter-amqp-rabbitmq` | RabbitMQ AMQP 1.0 Java client | RabbitMQ AMQP 1.0 |
| `spring-boot-starter-rabbitmq` | RabbitMQ AMQP 0.9.1 via Spring AMQP | `RabbitTemplate`, `@RabbitListener`, `spring.rabbitmq.*`, Streams support |

Use `spring-boot-starter-rabbitmq` for the classic AMQP 0.9.1 RabbitMQ integration with `RabbitTemplate` and `@RabbitListener`; its module is `spring-boot-rabbitmq` and classes are under `org.springframework.boot.rabbitmq` [Boot 4.2 release notes](https://github.com/spring-projects/spring-boot/wiki/Spring-Boot-4.2-Release-Notes).

## 2. How it works (deep dive)

**RabbitMQ topology and routing.** Routing is performed by exchanges, which are named routing tables whose entries are bindings [Exchanges](https://www.rabbitmq.com/docs/exchanges). Built-in types: direct (routing-key equality), topic (dot-separated pattern with `*` and `#`), fanout (broadcast), and headers (match message headers). Queues store messages; bindings connect queues to exchanges. Declare durable exchanges/queues and persistent messages for durability; durable queue metadata alone is insufficient if publishers send non-persistent messages [Queues](https://www.rabbitmq.com/docs/queues). Quorum queues are durable, replicated queues that always persist messages [Quorum queues](https://www.rabbitmq.com/docs/quorum-queues).

**RabbitMQ acknowledgments and flow control.** Consumers manually `basic.ack` successful deliveries; `basic.reject`/`basic.nack` can reject and requeue or discard; requeued messages may return near the head of the queue [Confirms](https://www.rabbitmq.com/docs/confirms), [Nack](https://www.rabbitmq.com/docs/nack). `basic.qos` prefetch caps unacknowledged deliveries per consumer (0 means unlimited) [Consumer prefetch](https://www.rabbitmq.com/docs/consumer-prefetch). Publisher confirms track broker acceptance; for persistent messages routed to durable queues, a confirm represents persistence, and quorum confirms require a quorum of replicas [Confirms](https://www.rabbitmq.com/docs/confirms). TTL expires messages; a dead-letter exchange receives messages rejected without requeue, expired, dropped by queue limits, or exceeding a quorum delivery limit [DLX](https://www.rabbitmq.com/docs/dlx).

**Spring AMQP.** `RabbitTemplate` sends and receives messages; `@RabbitListener` exposes managed asynchronous listeners backed by a listener container [Template](https://docs.spring.io/spring-amqp/reference/4.2/amqp/template.html), [Annotation listeners](https://docs.spring.io/spring-amqp/reference/4.2/amqp/receiving-messages/async-annotation-driven.html). Listener acknowledgment modes: `AUTO` (default; ack unless listener throws), `MANUAL` (listener issues acks), `NONE` (broker autoack). `defaultRequeueRejected` controls requeue on rejection; the default error handler is `ConditionalRejectingErrorHandler`. `JacksonJsonMessageConverter` is the Jackson 3 converter; constrain trusted packages on its type mapper [Message converters](https://docs.spring.io/spring-amqp/reference/4.2/amqp/message-converters.html).

**Amazon SQS semantics.** Standard queues provide at-least-once delivery and best-effort ordering, so consumers must tolerate duplicates and reordering [Standard queues](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/standard-queues.html). FIFO queues preserve order per `MessageGroupId` and support deduplication via message deduplication IDs or content-based deduplication; ordering is per group [FIFO queues](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/sqs-fifo-queues.html). Receiving a message makes it invisible for the queue's visibility timeout; if not deleted before timeout expiry, it becomes visible again; at-least-once delivery can still duplicate during the timeout [Visibility timeout](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/sqs-visibility-timeout.html). Long polling waits up to the configured wait time instead of returning immediately empty; retention defaults to 4 days (1 minute to 14 days); batch send/delete/change-visibility support 10 messages, and `ReceiveMessage` can return up to 10 [Polling](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/sqs-short-and-long-polling.html), [Quotas](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/quotas-messages.html). A redrive policy with `maxReceiveCount` moves a repeatedly received message to a DLQ [DLQs](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/sqs-dead-letter-queues.html). IAM actions such as `sqs:ReceiveMessage`/`sqs:DeleteMessage` and SSE-SQS or SSE-KMS provide access control and encryption [IAM/Encryption](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/sqs-server-side-encryption.html).

**Client integration.** AWS SDK for Java v2 provides `SqsClient`; send/batch use `SendMessageRequest`/`SendMessageBatchRequest` and the Maven module is `software.amazon.awssdk:sqs` [SDK SQS examples](https://docs.aws.amazon.com/sdk-for-java/latest/developer-guide/examples-sqs-messages.html).

**Testing.** Testcontainers provides a RabbitMQ module; the lab runs `rabbitmq:4.4.2-management`. For SQS, ElasticMQ is a third-party SQS-compatible emulator for local tests, not an AWS service [ElasticMQ](https://github.com/softwaremill/elasticmq). Emulator tests validate client wiring and ack/redrive logic, not full AWS parity (IAM, SSE-KMS, region behavior, throughput).

## 3. Modern usage (Java 27 / Spring Boot 4.2.1 / RabbitMQ 4.4.2 / AWS SDK SQS 2.61.7)

RabbitMQ dependency in Spring Boot 4.2.1:

```kotlin
implementation("org.springframework.boot:spring-boot-starter-rabbitmq")
```

Spring AMQP topology and Jackson 3 conversion (from `MessagingAlternativesTest`):

```java
CachingConnectionFactory connectionFactory =
        new CachingConnectionFactory(URI.create(Containers.RABBIT.getAmqpUrl()));
RabbitAdmin admin = new RabbitAdmin(connectionFactory);
TopicExchange exchange = new TopicExchange(exchangeName, true, false);
Queue created = QueueBuilder.durable(createdQueue).build();
admin.declareExchange(exchange);
admin.declareQueue(created);
admin.declareBinding(BindingBuilder.bind(created).to(exchange).with("orders.created.*"));

RabbitTemplate template = new RabbitTemplate(connectionFactory);
JacksonJsonMessageConverter converter = new JacksonJsonMessageConverter();
converter.getJavaTypeMapper().addTrustedPackages("atlas.java27.messaging");
template.setMessageConverter(converter);
template.convertAndSend(exchangeName, "orders.created.eu", message);
```

Raw RabbitMQ channel negative acknowledgment to dead-letter (from the same test):

```java
channel.basicPublish("", mainQueue, null, "poison".getBytes(StandardCharsets.UTF_8));
GetResponse first = channel.basicGet(mainQueue, false);
channel.basicNack(first.getEnvelope().getDeliveryTag(), false, false); // route to DLX/DLQ
```

SQS client setup and visibility/redrive calls (from the same test):

```java
// Check messages() is non-empty before getFirst() in production code.
String endpoint = "http://" + Containers.SQS.getHost() + ":" + Containers.SQS.getMappedPort(9324);
SqsClient sqs = SqsClient.builder()
        .endpointOverride(URI.create(endpoint))
        .region(Region.US_EAST_1)
        .credentialsProvider(StaticCredentialsProvider.create(
                AwsBasicCredentials.create("test", "test")))
        .build();
String queueUrl = sqs.createQueue(builder -> builder.queueName(queueName)
        .attributes(Map.of(QueueAttributeName.VISIBILITY_TIMEOUT, "1"))).queueUrl();
sqs.sendMessage(builder -> builder.queueUrl(queueUrl).messageBody("hello"));
Message message = sqs.receiveMessage(builder -> builder.queueUrl(queueUrl)
        .maxNumberOfMessages(1).waitTimeSeconds(1)).messages().getFirst();
```

RabbitMQ properties for Spring Boot auto-configuration:

```properties
spring.rabbitmq.host=localhost
spring.rabbitmq.port=5672
spring.rabbitmq.username=guest
spring.rabbitmq.password=guest
```

For production, inject credentials via environment and enable TLS; do not ship default guest credentials.

## 4. Latest capabilities in the pinned version (current APIs only)

- Spring Boot 4.2.1 AMQP starters: generic AMQP 1.0, RabbitMQ AMQP 1.0, and RabbitMQ AMQP 0.9.1 (`spring-boot-starter-rabbitmq`) [Boot 4.2 AMQP](https://docs.spring.io/spring-boot/4.2/reference/messaging/amqp.html).
- Spring AMQP 4.2.1 `RabbitTemplate`, `@RabbitListener`, `JacksonJsonMessageConverter`, `RabbitAdmin` [Spring AMQP template](https://docs.spring.io/spring-amqp/reference/4.2/amqp/template.html).
- RabbitMQ 4.4.2 exchanges/bindings, confirms, nack, prefetch, quorum queues, TTL/DLX [RabbitMQ docs](https://www.rabbitmq.com/docs/exchanges). Note: from RabbitMQ 4.3, `basic.nack` does not increment a quorum queue's delivery count; `basic.reject` does [Negative acknowledgments](https://www.rabbitmq.com/docs/nack).
- Amazon SQS standard/FIFO, visibility timeout, long polling, batch actions, DLQ redrive, IAM/SSE [SQS docs](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/standard-queues.html).
- AWS SDK for Java v2 `SqsClient` 2.61.7 [SDK examples](https://docs.aws.amazon.com/sdk-for-java/latest/developer-guide/examples-sqs-messages.html).

## 5. Alternatives and trade-offs

- **RabbitMQ vs Kafka:** RabbitMQ excels at flexible per-message routing, queues, and work distribution; Kafka excels at replayable ordered logs, stream processing, and high-throughput retention.
- **SQS vs RabbitMQ:** SQS is managed with minimal operations and IAM integration but limited routing and per-message control; RabbitMQ is self-managed with rich exchanges/bindings and protocol features.
- **Standard vs FIFO SQS:** FIFO adds per-message-group ordering and dedupe at higher cost/constraints; standard scales more simply but requires duplicate/order-tolerant consumers.
- **AMQP 1.0 starters vs AMQP 0.9.1 starter:** Boot 4.2 separates generic AMQP 1.0 (`starter-amqp`), RabbitMQ AMQP 1.0 (`starter-amqp-rabbitmq`), and RabbitMQ AMQP 0.9.1 (`starter-rabbitmq`); choose by protocol and API needs.
- **Managed vs self-hosted:** cloud queues reduce operations but add vendor/IAM/data-transfer considerations; self-hosted needs clustering, upgrades, backups, and monitoring.
- **When not to use a broker:** simple in-process async or a database outbox/queue can be simpler at small scale.

## 6. Decision guide

| Situation | Prefer | Avoid / note |
|---|---|---|
| Complex routing, delay, priority, per-message queues | RabbitMQ exchanges/bindings/TTL/DLX | Kafka for per-message routing |
| Cloud-native managed work queue | SQS + DLQ + IAM | Self-hosting RabbitMQ without operations capacity |
| Replay, streams, high-throughput log | Kafka | SQS/RabbitMQ for long replay and offset history |
| Ordering per entity/group | Kafka key / SQS FIFO `MessageGroupId` / single active consumer | Standard SQS global ordering |
| Poison message | DLQ + alerting + idempotent replay | Infinite immediate requeue loop |
| Large payloads | Claim-check pattern (store payload, send reference) | Pushing huge payloads through queues |

## 7. Production checklist

- [ ] Delivery semantics, ack/nack, idempotency, and DLQ/redrive are documented per queue/topic.
- [ ] Queue depth, age, unacked count, and DLQ size are alerted.
- [ ] Prefetch (RabbitMQ), visibility timeout (SQS), and consumer concurrency are tuned and tested.
- [ ] IAM/SASL/TLS/encryption and secret injection are configured; least privilege applies.
- [ ] Broker HA (quorum queues/cluster), upgrades, capacity, and backups are planned.
- [ ] Failure tests cover redelivery, DLQ, duplicate consumption, and consumer crash.

## 8. Pitfalls

1. **Infinite requeue loop:** a poison message spins CPU/queue; use DLX/redrive and classify non-retryable errors.
2. **Visibility timeout shorter than processing:** SQS redelivers while work is still running; extend visibility or align timeout and make handlers idempotent.
3. **Ack after side effect missing:** crash loses work; ack/delete only after successful idempotent processing.
4. **Unbounded prefetch:** RabbitMQ consumer memory and unacked limits suffer; tune QoS.
5. **Wrong Boot 4.2 starter:** using `spring-boot-starter-amqp` expecting `RabbitTemplate` yields generic AMQP 1.0 APIs; use `spring-boot-starter-rabbitmq`.
6. **Assuming exactly-once from a queue:** SQS and RabbitMQ are at-least-once; design idempotency.

## 9. Verified example

`code/java-messaging-eda/` runs RabbitMQ 4.4.2 (`rabbitmq:4.4.2-management`), ElasticMQ 1.6.11, Spring Boot 4.2.1, Spring AMQP 4.2.1, and AWS SDK SQS 2.61.7 on Java 27.

- `MessagingAlternativesTest` (4 tests):
  - `rabbitTopicExchangeRoutesByBindingPattern`: `orders.created.eu` routes to `orders.created.*` and `orders.#` queues; Spring AMQP `RabbitTemplate` with `JacksonJsonMessageConverter` round-trips `OrderMessage`.
  - `rabbitRejectedMessageIsDeadLetteredToDlx`: `basicNack(..., requeue=false)` routes the message through the dead-letter exchange to the DLQ.
  - `sqsMessageBecomesVisibleAgainAfterVisibilityTimeout`: after a 1-second visibility timeout, an undeleted message is received again.
  - `sqsRedrivePolicyMovesPoisonMessageToDeadLetterQueue`: with `maxReceiveCount=2`, repeated receives without deletion move the message to the DLQ.

Run:

```bash
cd code/java-messaging-eda
./gradlew --no-daemon test build
```

The module passes 21 tests.

## 10. Self-check

1. How do exchanges, bindings, and routing keys route messages in RabbitMQ?
2. What happens when an SQS message is not deleted before its visibility timeout expires?
3. Which broker would you choose for replayable streaming versus complex routing?
4. How do you stop a poison message from looping forever?
5. Which Spring Boot 4.2 starter provides `RabbitTemplate` and `@RabbitListener` over AMQP 0.9.1?

## 11. Sources

| # | Source | Type | Used for | Verified |
|---|---|---|---|---|
| 1 | [Spring Boot 4.2 AMQP](https://docs.spring.io/spring-boot/4.2/reference/messaging/amqp.html) | official | Three AMQP starters and RabbitMQ AMQP 0.9.1 | 2026-12-23 |
| 2 | [RabbitMQ 4.4 Exchanges](https://www.rabbitmq.com/docs/exchanges), [Confirms](https://www.rabbitmq.com/docs/confirms), [Nack](https://www.rabbitmq.com/docs/nack) | official | Routing, acks, publisher confirms, nack/requeue | 2026-12-23 |
| 3 | [RabbitMQ 4.4 Prefetch](https://www.rabbitmq.com/docs/consumer-prefetch), [Queues](https://www.rabbitmq.com/docs/queues), [Quorum](https://www.rabbitmq.com/docs/quorum-queues), [DLX](https://www.rabbitmq.com/docs/dlx) | official | QoS, durability, quorum, TTL/dead-lettering | 2026-12-23 |
| 4 | [Spring AMQP Template](https://docs.spring.io/spring-amqp/reference/4.2/amqp/template.html), [Listeners](https://docs.spring.io/spring-amqp/reference/4.2/amqp/receiving-messages/async-annotation-driven.html), [Converters](https://docs.spring.io/spring-amqp/reference/4.2/amqp/message-converters.html) | official | `RabbitTemplate`, listener ack modes, Jackson 3 converter | 2026-12-23 |
| 5 | [SQS Standard](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/standard-queues.html), [FIFO](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/sqs-fifo-queues.html), [Visibility Timeout](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/sqs-visibility-timeout.html), [DLQ](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/sqs-dead-letter-queues.html) | official | SQS delivery, ordering, visibility, redrive | 2026-12-23 |
| 6 | [SQS Polling/Quotas](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/sqs-short-and-long-polling.html), [Encryption](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/sqs-server-side-encryption.html), [SDK SQS](https://docs.aws.amazon.com/sdk-for-java/latest/developer-guide/examples-sqs-messages.html) | official | Long polling, retention, batch, IAM/SSE, `SqsClient` | 2026-12-23 |
| 7 | [Testcontainers RabbitMQ](https://testcontainers.com/modules/rabbitmq/) and [ElasticMQ](https://github.com/softwaremill/elasticmq) | official/reference | Local integration testing options | 2026-12-23 |
| 8 | `sources/excerpts/05-messaging-alternatives.md` | internal | Packet excerpts and lab evidence | 2026-12-23 |

## 12. Changelog

- 2026-12-17: created (outline).
- 2026-12-22: detailed outline added.
- 2026-12-23: migrated outline to Java 27 / Boot 4.2.1; authored and verified with packet, lab, and verification record.
