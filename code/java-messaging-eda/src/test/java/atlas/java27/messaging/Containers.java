package atlas.java27.messaging;

import java.util.List;
import java.util.concurrent.TimeUnit;
import org.apache.kafka.clients.admin.AdminClient;
import org.apache.kafka.clients.admin.NewTopic;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.containers.RabbitMQContainer;
import org.testcontainers.containers.wait.strategy.Wait;
import org.testcontainers.kafka.KafkaContainer;
import org.testcontainers.postgresql.PostgreSQLContainer;
import org.testcontainers.utility.DockerImageName;

final class Containers {
    static final KafkaContainer KAFKA = new KafkaContainer(DockerImageName.parse("apache/kafka:4.4.0"));
    static final PostgreSQLContainer POSTGRES = new PostgreSQLContainer("postgres:19.0-alpine");
    static final RabbitMQContainer RABBIT = new RabbitMQContainer("rabbitmq:4.4.2-management");
    static final GenericContainer<?> SQS = new GenericContainer<>("softwaremill/elasticmq-native:1.6.11")
            .withExposedPorts(9324)
            .waitingFor(Wait.forListeningPort());

    static {
        KAFKA.start();
        POSTGRES.start();
        RABBIT.start();
        SQS.start();
    }

    private Containers() {}

    static String kafkaBootstrap() {
        return KAFKA.getBootstrapServers();
    }

    static void createTopics(String bootstrap, int partitions, String... names) throws Exception {
        try (AdminClient admin = AdminClient.create(java.util.Map.of("bootstrap.servers", bootstrap))) {
            List<NewTopic> topics = java.util.Arrays.stream(names)
                    .map(name -> new NewTopic(name, partitions, (short) 1))
                    .toList();
            admin.createTopics(topics).all().get(15, TimeUnit.SECONDS);
        }
    }
}
