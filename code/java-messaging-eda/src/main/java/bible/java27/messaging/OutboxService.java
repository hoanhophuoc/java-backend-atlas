package bible.java27.messaging;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import javax.sql.DataSource;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.apache.kafka.clients.producer.KafkaProducer;

/** Writes business state and its outbox event in one database transaction. */
public final class OutboxService {
    public record PendingEvent(long id, String eventId, String payload) {}

    private final DataSource dataSource;

    public OutboxService(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    public void recordOrderAndOutbox(OrderEvent event, int amount) throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            connection.setAutoCommit(false);
            try {
                try (PreparedStatement order = connection.prepareStatement(
                        "INSERT INTO orders(order_id, amount, status) VALUES (?, ?, 'PLACED')")) {
                    order.setString(1, event.orderId());
                    order.setInt(2, amount);
                    order.executeUpdate();
                }
                try (PreparedStatement outbox = connection.prepareStatement(
                        "INSERT INTO outbox(event_id, topic, payload) VALUES (?, 'outbox-orders', ?)")) {
                    outbox.setString(1, event.eventId());
                    outbox.setString(2, eventPayload(event));
                    outbox.executeUpdate();
                }
                connection.commit();
            } catch (SQLException e) {
                connection.rollback();
                throw e;
            }
        }
    }

    public int publishPending(KafkaProducer<String, String> producer, String topic, int limit)
            throws SQLException, InterruptedException, ExecutionException, TimeoutException {
        List<PendingEvent> pending = new ArrayList<>();
        try (Connection connection = dataSource.getConnection()) {
            connection.setAutoCommit(false);
            try {
                try (PreparedStatement select = connection.prepareStatement(
                        "SELECT id, event_id, payload FROM outbox WHERE published = false "
                                + "ORDER BY id LIMIT ? FOR UPDATE SKIP LOCKED")) {
                    select.setInt(1, limit);
                    try (ResultSet rs = select.executeQuery()) {
                        while (rs.next()) {
                            pending.add(new PendingEvent(rs.getLong(1), rs.getString(2), rs.getString(3)));
                        }
                    }
                }
                for (PendingEvent event : pending) {
                    producer.send(new ProducerRecord<>(topic, event.eventId(), event.payload())).get(10, TimeUnit.SECONDS);
                    try (PreparedStatement mark = connection.prepareStatement(
                            "UPDATE outbox SET published = true, published_at = now() WHERE id = ?")) {
                        mark.setLong(1, event.id());
                        mark.executeUpdate();
                    }
                }
                connection.commit();
            } catch (SQLException | ExecutionException | InterruptedException | TimeoutException e) {
                connection.rollback();
                throw e;
            }
        }
        return pending.size();
    }

    public static String eventPayload(OrderEvent event) {
        return "{\"eventId\":\"" + event.eventId() + "\",\"orderId\":\"" + event.orderId()
                + "\",\"sku\":\"" + event.sku() + "\",\"quantity\":" + event.quantity() + "}";
    }
}
