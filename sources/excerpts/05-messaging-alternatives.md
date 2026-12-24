---
id: packet.05.messaging-alternatives
chapter: 05.messaging-alternatives
created: 2026-12-23
updated: 2026-12-23
versions: { java: "27", spring_boot: "4.2.1", spring_amqp: "4.2.1", rabbitmq: "4.4.2", aws_sdk_sqs: "2.61.7", kafka_clients: "4.4.0" }
status: complete
---

# Research Packet: RabbitMQ, SQS, and Broker Trade-offs

## Official excerpts (accessed 2026-12-23)

- Spring Boot 4.2 AMQP reference — https://docs.spring.io/spring-boot/4.2/reference/messaging/amqp.html
  - Spring Boot 4.2 provides auto-configuration for three AMQP styles: generic AMQP 1.0 via `spring-boot-starter-amqp` (Qpid ProtonJ2), RabbitMQ AMQP 1.0 via `spring-boot-starter-amqp-rabbitmq` (RabbitMQ AMQP 1.0 Java client), and RabbitMQ AMQP 0.9.1 via `spring-boot-starter-rabbitmq` (Spring AMQP, `RabbitTemplate`, `@RabbitListener`, `spring.rabbitmq.*`, Streams support).
  - The RabbitMQ 4.4.2 release notes cover AMQP starter naming: `spring-boot-amqp` became `spring-boot-rabbitmq` and classes moved to `org.springframework.boot.rabbitmq`. https://github.com/spring-projects/spring-boot/wiki/Spring-Boot-4.2-Release-Notes
- RabbitMQ 4.4.2 Exchanges — https://www.rabbitmq.com/docs/exchanges
  - Routing is performed by exchanges, which are named routing tables; table entries are bindings. Built-in types: direct (routing key), topic (pattern), fanout (broadcast), headers (headers).
- RabbitMQ 4.4.2 Consumer Acknowledgments and Publisher Confirms — https://www.rabbitmq.com/docs/confirms
  - Manual consumer acknowledgments use `basic.ack`; `basic.reject`/`basic.nack` can reject and requeue or discard. Publisher confirms track messages accepted by RabbitMQ; a confirm for a persistent message routed to durable queues represents persistence, and quorum confirms require acceptance by a quorum of replicas.
- RabbitMQ 4.4.2 Negative Acknowledgments — https://www.rabbitmq.com/docs/nack
  - `basic.nack` supports batch/multiple rejection and requeue behavior; requeued messages may return near the head of the queue.
- RabbitMQ 4.4.2 Consumer Prefetch — https://www.rabbitmq.com/docs/consumer-prefetch
  - `basic.qos` prefetch sets the max number of unacknowledged deliveries; 0 means unlimited.
- RabbitMQ 4.4.2 Queues / Quorum Queues — https://www.rabbitmq.com/docs/queues and https://www.rabbitmq.com/docs/quorum-queues
  - Durable queue metadata alone is insufficient for durability: publishers must also mark messages persistent. Quorum queues are durable, replicated queues; they are always durable and persist messages.
- RabbitMQ 4.4.2 TTL / Dead-Letter Exchanges — https://www.rabbitmq.com/docs/ttl and https://www.rabbitmq.com/docs/dlx
  - Message/queue TTL controls expiry; a DLX receives messages rejected without requeue, expired, dropped by queue length limits, or exceeding a quorum queue delivery limit.
- Spring AMQP 4.2 Template — https://docs.spring.io/spring-amqp/reference/4.2/amqp/template.html
  - `RabbitTemplate` is Spring AMQP's Rabbit implementation of `AmqpTemplate` for sending/receiving.
- Spring AMQP 4.2 Annotation-Driven Listeners — https://docs.spring.io/spring-amqp/reference/4.2/amqp/receiving-messages/async-annotation-driven.html and Container Attributes — https://docs.spring.io/spring-amqp/reference/4.2/amqp/containerAttributes.html
  - `@RabbitListener` exposes a managed asynchronous listener endpoint backed by a listener container. `AcknowledgeMode.AUTO` (default) acks unless the listener throws; `MANUAL` requires listener acknowledgments; `NONE` means broker autoack. Rejected-message requeue is controlled by `defaultRequeueRejected`; default error handler is `ConditionalRejectingErrorHandler`.
- Spring AMQP 4.2 Message Converters — https://docs.spring.io/spring-amqp/reference/4.2/amqp/message-converters.html
  - `JacksonJsonMessageConverter` is the Jackson 3-based converter for JSON payloads; type mapper trusted packages must be constrained.
- Amazon SQS Standard Queues — https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/standard-queues.html
  - Standard queues provide at-least-once delivery and best-effort ordering; consumers must tolerate duplicates and out-of-order messages.
- Amazon SQS FIFO Queues / Delivery Logic — https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/sqs-fifo-queues.html and https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/FIFO-queues-understanding-logic.html
  - FIFO queues preserve ordering per message group and support deduplication via message deduplication IDs or content-based deduplication; ordering is per `MessageGroupId`, not globally across unrelated groups.
- Amazon SQS Visibility Timeout — https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/sqs-visibility-timeout.html
  - Receiving makes a message invisible temporarily; if not deleted before the visibility timeout expires, it becomes available again. At-least-once delivery can still produce duplicates during the timeout.
- Amazon SQS Polling / Quotas / Batch Actions — https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/sqs-short-and-long-polling.html, https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/quotas-messages.html, https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/sqs-batch-api-actions.html
  - Long polling waits up to the configured wait time. Default retention is 4 days (1 minute to 14 days). Send/delete/change-visibility batch actions support up to 10 messages; `ReceiveMessage` can return up to 10.
- Amazon SQS Dead-Letter Queues — https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/sqs-dead-letter-queues.html
  - A redrive policy `maxReceiveCount` sets how many receives occur before the message moves to a DLQ.
- Amazon SQS IAM permissions / Encryption — https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/sqs-api-permissions-reference.html and https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/sqs-server-side-encryption.html
  - Actions require IAM permissions such as `sqs:ReceiveMessage` and `sqs:DeleteMessage`; SSE uses SQS-managed keys (SSE-SQS) or KMS keys (SSE-KMS).
- AWS SDK for Java v2 SQS examples — https://docs.aws.amazon.com/sdk-for-java/latest/developer-guide/examples-sqs-messages.html
  - SQS client class is `software.amazon.awssdk.services.sqs.SqsClient`; send/batch use `SendMessageRequest`/`SendMessageBatchRequest`; Maven module `software.amazon.awssdk:sqs`.
- Testcontainers RabbitMQ module — https://testcontainers.com/modules/rabbitmq/
  - Community module for RabbitMQ integration tests (Testcontainers 2.0.5 in lab).
- ElasticMQ project — https://github.com/softwaremill/elasticmq
  - Third-party SQS-compatible emulator for local tests; not an AWS service and does not prove full AWS parity.

## Lab evidence (`code/java-messaging-eda/`, 2026-12-23)

- `MessagingAlternativesTest` (4 tests):
  - RabbitMQ 4.4.2 (Testcontainers `rabbitmq:4.4.2-management`) topic exchange routes `orders.created.eu` to `orders.created.*` and `orders.#` queues; Spring AMQP `RabbitTemplate` with `JacksonJsonMessageConverter` round-trips `OrderMessage`;
  - RabbitMQ `basicNack(..., requeue=false)` dead-letters a rejected message to the configured DLX/DLQ;
  - SQS (ElasticMQ 1.6.11 via AWS SDK v2 `SqsClient`) message becomes visible again after a 1-second visibility timeout when not deleted;
  - SQS redrive policy with `maxReceiveCount=2` moves a repeatedly received, undeleted message to the dead-letter queue.
- Build uses Spring Boot 4.2.1 `spring-boot-starter-rabbitmq` (AMQP 0.9.1 Spring AMQP), Spring AMQP 4.2.1, Spring Boot 4.2.1 `spring-boot-starter-kafka` with Kafka clients 4.4.0, and AWS SDK SQS 2.61.7. The lab replaces starter-amqp with starter-rabbitmq after compile showed starter-amqp provides generic AMQP 1.0 in Boot 4.2.

## Open questions

- None blocking. Real AWS SQS (IAM, SSE-KMS, FIFO throughput), RabbitMQ cluster/quorum queue failover, and LocalStack parity are described from official docs; lab uses single-node RabbitMQ and ElasticMQ.
