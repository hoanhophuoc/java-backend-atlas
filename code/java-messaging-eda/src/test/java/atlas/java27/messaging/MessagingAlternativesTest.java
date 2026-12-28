package atlas.java27.messaging;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.rabbitmq.client.Channel;
import com.rabbitmq.client.ConnectionFactory;
import com.rabbitmq.client.GetResponse;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;
import org.awaitility.Awaitility;
import org.junit.jupiter.api.Test;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.rabbit.connection.CachingConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitAdmin;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.sqs.SqsClient;
import software.amazon.awssdk.services.sqs.model.GetQueueAttributesRequest;
import software.amazon.awssdk.services.sqs.model.Message;
import software.amazon.awssdk.services.sqs.model.QueueAttributeName;

class MessagingAlternativesTest {
    record OrderMessage(String orderId, String status) {}

    @Test
    void rabbitTopicExchangeRoutesByBindingPattern() {
        String suffix = UUID.randomUUID().toString();
        String exchangeName = "orders.topic-" + suffix;
        String createdQueue = "orders.created-" + suffix;
        String allQueue = "orders.all-" + suffix;
        CachingConnectionFactory connectionFactory =
                new CachingConnectionFactory(URI.create(Containers.RABBIT.getAmqpUrl()));
        try {
            RabbitAdmin admin = new RabbitAdmin(connectionFactory);
            TopicExchange exchange = new TopicExchange(exchangeName, true, false);
            Queue created = QueueBuilder.durable(createdQueue).build();
            Queue all = QueueBuilder.durable(allQueue).build();
            admin.declareExchange(exchange);
            admin.declareQueue(created);
            admin.declareQueue(all);
            admin.declareBinding(BindingBuilder.bind(created).to(exchange).with("orders.created.*"));
            admin.declareBinding(BindingBuilder.bind(all).to(exchange).with("orders.#"));

            RabbitTemplate template = new RabbitTemplate(connectionFactory);
            JacksonJsonMessageConverter converter = new JacksonJsonMessageConverter();
            converter.getJavaTypeMapper().addTrustedPackages("atlas.java27.messaging");
            template.setMessageConverter(converter);

            OrderMessage message = new OrderMessage("order-1", "CREATED");
            template.convertAndSend(exchangeName, "orders.created.eu", message);

            assertEquals(message, template.receiveAndConvert(createdQueue, 5000));
            assertEquals(message, template.receiveAndConvert(allQueue, 5000));
        } finally {
            connectionFactory.destroy();
        }
    }

    @Test
    void rabbitRejectedMessageIsDeadLetteredToDlx() throws Exception {
        String suffix = UUID.randomUUID().toString();
        String mainQueue = "orders.main-" + suffix;
        String deadQueue = "orders.dead-" + suffix;
        String dlx = "orders.dlx-" + suffix;
        ConnectionFactory factory = new ConnectionFactory();
        factory.setUri(Containers.RABBIT.getAmqpUrl());
        try (com.rabbitmq.client.Connection connection = factory.newConnection();
             Channel channel = connection.createChannel()) {
            channel.exchangeDeclare(dlx, "direct", true);
            channel.queueDeclare(deadQueue, true, false, false, null);
            channel.queueBind(deadQueue, dlx, "dead");
            Map<String, Object> args = new HashMap<>();
            args.put("x-dead-letter-exchange", dlx);
            args.put("x-dead-letter-routing-key", "dead");
            channel.queueDeclare(mainQueue, true, false, false, args);

            channel.basicPublish("", mainQueue, null, "poison".getBytes(StandardCharsets.UTF_8));
            GetResponse first = channel.basicGet(mainQueue, false);
            assertNotNull(first);
            channel.basicNack(first.getEnvelope().getDeliveryTag(), false, false);

            AtomicReference<String> deadBody = new AtomicReference<>();
            Awaitility.await().atMost(Duration.ofSeconds(10)).untilAsserted(() -> {
                GetResponse dead = channel.basicGet(deadQueue, true);
                if (dead != null) {
                    deadBody.set(new String(dead.getBody(), StandardCharsets.UTF_8));
                }
                assertEquals("poison", deadBody.get());
            });
        }
    }

    @Test
    void sqsMessageBecomesVisibleAgainAfterVisibilityTimeout() {
        try (SqsClient sqs = sqsClient()) {
            String queueName = "sqs-visibility-" + UUID.randomUUID();
            String queueUrl = sqs.createQueue(builder -> builder.queueName(queueName)
                    .attributes(Map.of(QueueAttributeName.VISIBILITY_TIMEOUT, "1"))).queueUrl();
            sqs.sendMessage(builder -> builder.queueUrl(queueUrl).messageBody("hello"));

            Message first = sqs.receiveMessage(builder -> builder.queueUrl(queueUrl).maxNumberOfMessages(1))
                    .messages().getFirst();
            assertEquals("hello", first.body());

            AtomicReference<Message> redelivered = new AtomicReference<>();
            Awaitility.await().atMost(Duration.ofSeconds(15)).untilAsserted(() -> {
                List<Message> messages = sqs.receiveMessage(builder -> builder.queueUrl(queueUrl)
                        .maxNumberOfMessages(1).waitTimeSeconds(1)).messages();
                assertFalse(messages.isEmpty(), "message must return after visibility timeout");
                redelivered.set(messages.getFirst());
            });
            assertEquals("hello", redelivered.get().body());
            sqs.deleteMessage(builder -> builder.queueUrl(queueUrl)
                    .receiptHandle(redelivered.get().receiptHandle()));
        }
    }

    @Test
    void sqsRedrivePolicyMovesPoisonMessageToDeadLetterQueue() {
        try (SqsClient sqs = sqsClient()) {
            String suffix = UUID.randomUUID().toString();
            String deadName = "sqs-dead-" + suffix;
            String mainName = "sqs-main-" + suffix;
            String deadUrl = sqs.createQueue(builder -> builder.queueName(deadName)).queueUrl();
            String deadArn = sqs.getQueueAttributes(GetQueueAttributesRequest.builder()
                            .queueUrl(deadUrl).attributeNames(QueueAttributeName.QUEUE_ARN).build())
                    .attributes().get(QueueAttributeName.QUEUE_ARN);
            String redrive = "{\"deadLetterTargetArn\":\"" + deadArn + "\",\"maxReceiveCount\":\"2\"}";
            String mainUrl = sqs.createQueue(builder -> builder.queueName(mainName)
                    .attributes(Map.of(QueueAttributeName.VISIBILITY_TIMEOUT, "0",
                            QueueAttributeName.REDRIVE_POLICY, redrive))).queueUrl();

            sqs.sendMessage(builder -> builder.queueUrl(mainUrl).messageBody("poison-sqs"));
            int deliveries = 0;
            for (int attempt = 0; attempt < 4; attempt++) {
                List<Message> fromMain = sqs.receiveMessage(builder -> builder.queueUrl(mainUrl)
                        .maxNumberOfMessages(1).waitTimeSeconds(0)).messages();
                if (!fromMain.isEmpty()) {
                    deliveries++;
                    assertEquals("poison-sqs", fromMain.getFirst().body());
                }
            }
            assertTrue(deliveries >= 2, "message should be delivered repeatedly before redrive");
            Awaitility.await().atMost(Duration.ofSeconds(20)).untilAsserted(() -> {
                List<Message> deadMessages = sqs.receiveMessage(builder -> builder.queueUrl(deadUrl)
                        .maxNumberOfMessages(1).waitTimeSeconds(1)).messages();
                assertFalse(deadMessages.isEmpty(), "message must land in the dead-letter queue");
                assertEquals("poison-sqs", deadMessages.getFirst().body());
            });
        }
    }

    private static SqsClient sqsClient() {
        String endpoint = "http://" + Containers.SQS.getHost() + ":" + Containers.SQS.getMappedPort(9324);
        return SqsClient.builder()
                .endpointOverride(URI.create(endpoint))
                .region(Region.US_EAST_1)
                .credentialsProvider(StaticCredentialsProvider.create(
                        AwsBasicCredentials.create("test", "test")))
                .build();
    }
}
