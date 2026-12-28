package atlas.java27.datastores;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import java.time.Duration;
import java.util.List;
import org.bson.Document;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.containers.wait.strategy.Wait;
import org.testcontainers.postgresql.PostgreSQLContainer;
import org.testcontainers.utility.DockerImageName;

public final class Containers {

    public static final PostgreSQLContainer POSTGRES =
            new PostgreSQLContainer(DockerImageName.parse("postgres:19.0-alpine"));
    public static final GenericContainer<?> REDIS =
            new GenericContainer<>(DockerImageName.parse("redis:8.12.2-alpine"))
                    .withExposedPorts(6379);
    public static final GenericContainer<?> MONGO =
            new GenericContainer<>(DockerImageName.parse("mongo:9.0.9"))
                    .withNetworkMode("host")
                    .withCommand("--replSet", "rs0", "--bind_ip_all", "--port", "27017")
                    .waitingFor(Wait.forLogMessage(".*Waiting for connections.*", 1));

    static {
        POSTGRES.start();
        REDIS.start();
        MONGO.start();
        initMongoReplicaSet();
    }

    private Containers() {
    }

    public static String mongoUri() {
        return "mongodb://127.0.0.1:27017/?replicaSet=rs0&serverSelectionTimeoutMS=5000";
    }

    private static void initMongoReplicaSet() {
        try (MongoClient direct = MongoClients.create(
                "mongodb://127.0.0.1:27017/?directConnection=true&serverSelectionTimeoutMS=5000")) {
            try {
                Document config = new Document("_id", "rs0")
                        .append("members", List.of(new Document("_id", 0).append("host", "127.0.0.1:27017")));
                direct.getDatabase("admin").runCommand(new Document("replSetInitiate", config));
            } catch (RuntimeException alreadyInitialized) {
                if (!alreadyInitialized.getMessage().contains("already initialized")) {
                    throw alreadyInitialized;
                }
            }
            long deadline = System.nanoTime() + Duration.ofSeconds(30).toNanos();
            while (System.nanoTime() < deadline) {
                Document hello = direct.getDatabase("admin").runCommand(new Document("hello", 1));
                if (hello.getBoolean("isWritablePrimary", false)) {
                    return;
                }
                try {
                    Thread.sleep(200);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    throw new IllegalStateException("interrupted while waiting for MongoDB primary", e);
                }
            }
            throw new IllegalStateException("MongoDB replica set did not elect a primary");
        }
    }
}
