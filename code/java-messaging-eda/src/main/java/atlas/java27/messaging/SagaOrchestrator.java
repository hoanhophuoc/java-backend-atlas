package atlas.java27.messaging;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import javax.sql.DataSource;

/** Orchestrates local steps with idempotent compensation for a failed payment. */
public final class SagaOrchestrator {
    public record SagaResult(String orderId, String state, boolean reserved, boolean released) {}

    private final DataSource dataSource;

    public SagaOrchestrator(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    public SagaResult runOrder(String orderId, int amount, int paymentLimit) throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            connection.setAutoCommit(false);
            try {
                boolean reserved = reserve(connection, orderId);
                if (amount <= paymentLimit) {
                    state(connection, orderId, "COMPLETED");
                    connection.commit();
                    return new SagaResult(orderId, "COMPLETED", reserved, false);
                }
                boolean released = release(connection, orderId);
                state(connection, orderId, "COMPENSATED");
                connection.commit();
                return new SagaResult(orderId, "COMPENSATED", reserved, released);
            } catch (SQLException e) {
                connection.rollback();
                throw e;
            }
        }
    }

    private static boolean reserve(Connection connection, String orderId) throws SQLException {
        try (PreparedStatement insert = connection.prepareStatement(
                "INSERT INTO saga_inventory(order_id, status) VALUES (?, 'RESERVED') "
                        + "ON CONFLICT (order_id) DO NOTHING")) {
            insert.setString(1, orderId);
            return insert.executeUpdate() == 1;
        }
    }

    private static boolean release(Connection connection, String orderId) throws SQLException {
        try (PreparedStatement update = connection.prepareStatement(
                "UPDATE saga_inventory SET status = 'RELEASED' WHERE order_id = ? AND status = 'RESERVED'")) {
            update.setString(1, orderId);
            return update.executeUpdate() == 1;
        }
    }

    private static void state(Connection connection, String orderId, String state) throws SQLException {
        try (PreparedStatement upsert = connection.prepareStatement(
                "INSERT INTO saga_state(order_id, state) VALUES (?, ?) "
                        + "ON CONFLICT (order_id) DO UPDATE SET state = EXCLUDED.state")) {
            upsert.setString(1, orderId);
            upsert.setString(2, state);
            upsert.executeUpdate();
        }
    }
}
