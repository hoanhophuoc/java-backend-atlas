package atlas.java27.messaging;

import java.time.Duration;
import org.apache.kafka.common.serialization.Serde;
import org.apache.kafka.common.serialization.Serdes;
import org.apache.kafka.streams.StreamsBuilder;
import org.apache.kafka.streams.Topology;
import org.apache.kafka.streams.kstream.Consumed;
import org.apache.kafka.streams.kstream.Grouped;
import org.apache.kafka.streams.kstream.Joined;
import org.apache.kafka.streams.kstream.KStream;
import org.apache.kafka.streams.kstream.KTable;
import org.apache.kafka.streams.kstream.Materialized;
import org.apache.kafka.streams.kstream.Produced;
import org.apache.kafka.streams.kstream.TimeWindows;
import org.apache.kafka.streams.kstream.Windowed;
import org.springframework.kafka.support.serializer.JacksonJsonDeserializer;
import org.springframework.kafka.support.serializer.JacksonJsonSerializer;
import tools.jackson.core.type.TypeReference;

public final class OrderStreamsTopology {
    public static final String ORDERS = "orders";
    public static final String PRODUCTS = "products";
    public static final String ENRICHED_ORDERS = "enriched-orders";
    public static final String ORDER_COUNTS = "order-counts";
    public static final String WINDOW_COUNTS = "orders-per-minute";
    public static final String COUNT_STORE = "order-counts-store";
    public static final String WINDOW_STORE = "orders-per-minute-store";

    private OrderStreamsTopology() {}

    public static Topology build() {
        Serde<OrderEvent> orderSerde = jsonSerde(
                new JacksonJsonSerializer<>(new TypeReference<OrderEvent>() {}),
                new JacksonJsonDeserializer<>(OrderEvent.class, false));
        Serde<ProductRef> productSerde = jsonSerde(
                new JacksonJsonSerializer<>(new TypeReference<ProductRef>() {}),
                new JacksonJsonDeserializer<>(ProductRef.class, false));
        Serde<EnrichedOrder> enrichedSerde = jsonSerde(
                new JacksonJsonSerializer<>(new TypeReference<EnrichedOrder>() {}),
                new JacksonJsonDeserializer<>(EnrichedOrder.class, false));

        StreamsBuilder builder = new StreamsBuilder();
        KStream<String, OrderEvent> orders = builder.stream(ORDERS, Consumed.with(Serdes.String(), orderSerde));
        KTable<String, ProductRef> products = builder.table(PRODUCTS, Consumed.with(Serdes.String(), productSerde));

        KStream<String, OrderEvent> validOrders = orders.filter((key, order) -> order != null && order.quantity() > 0);

        KStream<String, EnrichedOrder> enriched = validOrders.join(
                products,
                (order, product) -> new EnrichedOrder(
                        order.eventId(), order.orderId(), order.sku(), product.name(),
                        order.quantity() * product.unitPrice()),
                Joined.with(Serdes.String(), orderSerde, productSerde));
        enriched.to(ENRICHED_ORDERS, Produced.with(Serdes.String(), enrichedSerde));

        KTable<String, Long> counts = validOrders
                .groupByKey(Grouped.with(Serdes.String(), orderSerde))
                .count(Materialized.as(COUNT_STORE));
        counts.toStream().mapValues(String::valueOf).to(ORDER_COUNTS, Produced.with(Serdes.String(), Serdes.String()));

        KTable<Windowed<String>, Long> windowed = validOrders
                .groupByKey(Grouped.with(Serdes.String(), orderSerde))
                .windowedBy(TimeWindows.ofSizeWithNoGrace(Duration.ofMinutes(1)))
                .count(Materialized.as(WINDOW_STORE));
        windowed.toStream((windowKey, count) -> windowKey.key() + "@" + windowKey.window().start())
                .mapValues(String::valueOf)
                .to(WINDOW_COUNTS, Produced.with(Serdes.String(), Serdes.String()));

        return builder.build();
    }

    private static <T> Serde<T> jsonSerde(JacksonJsonSerializer<T> serializer,
                                         JacksonJsonDeserializer<T> deserializer) {
        serializer.setAddTypeInfo(false);
        return Serdes.serdeFrom(serializer, deserializer);
    }
}
