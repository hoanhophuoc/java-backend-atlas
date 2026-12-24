package bible.java27.messaging;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Instant;
import java.util.Map;
import java.util.Properties;
import java.util.UUID;
import org.apache.kafka.common.serialization.Serdes;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.apache.kafka.common.serialization.StringSerializer;
import org.apache.kafka.streams.StreamsConfig;
import org.apache.kafka.streams.TestInputTopic;
import org.apache.kafka.streams.TestOutputTopic;
import org.apache.kafka.streams.TopologyTestDriver;
import org.apache.kafka.streams.state.KeyValueStore;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.kafka.support.serializer.JacksonJsonDeserializer;
import org.springframework.kafka.support.serializer.JacksonJsonSerializer;
import tools.jackson.core.type.TypeReference;

class KafkaStreamsTest {
    private TopologyTestDriver driver;
    private TestInputTopic<String, OrderEvent> orders;
    private TestInputTopic<String, ProductRef> products;
    private TestOutputTopic<String, EnrichedOrder> enriched;
    private TestOutputTopic<String, String> windowCounts;

    @BeforeEach
    void setUp() {
        Properties props = new Properties();
        props.put(StreamsConfig.APPLICATION_ID_CONFIG, "streams-unit-" + UUID.randomUUID());
        props.put(StreamsConfig.BOOTSTRAP_SERVERS_CONFIG, "dummy:1234");
        props.put(StreamsConfig.DEFAULT_KEY_SERDE_CLASS_CONFIG, Serdes.StringSerde.class);
        props.put(StreamsConfig.DEFAULT_VALUE_SERDE_CLASS_CONFIG, Serdes.StringSerde.class);
        driver = new TopologyTestDriver(OrderStreamsTopology.build(), props, Instant.ofEpochMilli(0));

        orders = driver.createInputTopic(OrderStreamsTopology.ORDERS,
                new StringSerializer(), orderSerializer());
        products = driver.createInputTopic(OrderStreamsTopology.PRODUCTS,
                new StringSerializer(), productSerializer());
        enriched = driver.createOutputTopic(OrderStreamsTopology.ENRICHED_ORDERS,
                new StringDeserializer(), new JacksonJsonDeserializer<>(EnrichedOrder.class, false));
        windowCounts = driver.createOutputTopic(OrderStreamsTopology.WINDOW_COUNTS,
                new StringDeserializer(), new StringDeserializer());
    }

    @AfterEach
    void tearDown() {
        driver.close();
    }

    private static JacksonJsonSerializer<OrderEvent> orderSerializer() {
        JacksonJsonSerializer<OrderEvent> serializer = new JacksonJsonSerializer<>(new TypeReference<OrderEvent>() {});
        serializer.setAddTypeInfo(false);
        return serializer;
    }

    private static JacksonJsonSerializer<ProductRef> productSerializer() {
        JacksonJsonSerializer<ProductRef> serializer = new JacksonJsonSerializer<>(new TypeReference<ProductRef>() {});
        serializer.setAddTypeInfo(false);
        return serializer;
    }

    @Test
    void filtersInvalidOrdersAndJoinsProductTable() {
        products.pipeInput("sku-1", new ProductRef("Keyboard", 100), Instant.ofEpochMilli(1000));
        orders.pipeInput("sku-1", new OrderEvent("e1", "order-1", "sku-1", 2), Instant.ofEpochMilli(2000));
        orders.pipeInput("sku-1", new OrderEvent("e2", "order-2", "sku-1", 0), Instant.ofEpochMilli(2000));

        EnrichedOrder output = enriched.readValue();
        assertEquals(new EnrichedOrder("e1", "order-1", "sku-1", "Keyboard", 200), output);
        assertTrue(enriched.isEmpty(), "invalid quantity must not emit an enriched order");
    }

    @Test
    void countsOrdersPerKeyInStateStore() {
        orders.pipeInput("order-1", new OrderEvent("e1", "order-1", "sku-1", 1), Instant.ofEpochMilli(1000));
        orders.pipeInput("order-1", new OrderEvent("e2", "order-1", "sku-1", 1), Instant.ofEpochMilli(2000));
        orders.pipeInput("order-2", new OrderEvent("e3", "order-2", "sku-1", 1), Instant.ofEpochMilli(3000));

        KeyValueStore<String, Long> store = driver.getKeyValueStore(OrderStreamsTopology.COUNT_STORE);
        assertEquals(2L, store.get("order-1"));
        assertEquals(1L, store.get("order-2"));
    }

    @Test
    void windowsOrdersByEventTimeWithOneMinuteTumblingWindows() {
        orders.pipeInput("order-1", new OrderEvent("e1", "order-1", "sku-1", 1), Instant.ofEpochMilli(0));
        orders.pipeInput("order-1", new OrderEvent("e2", "order-1", "sku-1", 1), Instant.ofEpochMilli(30_000));
        orders.pipeInput("order-1", new OrderEvent("e3", "order-1", "sku-1", 1), Instant.ofEpochMilli(61_000));

        Map<String, String> counts = windowCounts.readKeyValuesToMap();
        assertEquals("2", counts.get("order-1@0"));
        assertEquals("1", counts.get("order-1@60000"));
    }
}
