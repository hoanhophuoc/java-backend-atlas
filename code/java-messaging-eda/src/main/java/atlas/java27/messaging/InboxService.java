package atlas.java27.messaging;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import javax.sql.DataSource;

/** Deduplicates events with a database unique key instead of check-then-insert. */
public final class InboxService {
    private final DataSource dataSource;

    public InboxService(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    public boolean markProcessed(String eventId) throws SQLException {
        try (Connection connection = dataSource.getConnection();
             PreparedStatement insert = connection.prepareStatement(
                     "INSERT INTO inbox(event_id) VALUES (?) ON CONFLICT (event_id) DO NOTHING")) {
            insert.setString(1, eventId);
            return insert.executeUpdate() == 1;
        }
    }
}
