package atlas.java27.datastores;

import static org.assertj.core.api.Assertions.assertThat;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import javax.sql.DataSource;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.simple.JdbcClient;

class PostgresMvccTest extends DataStoresIntegrationTest {

    @Autowired
    private DataSource dataSource;

    @Autowired
    private JdbcClient jdbc;

    @BeforeEach
    void createAccounts() {
        jdbc.sql("""
                drop table if exists accounts;
                create table accounts (id int primary key, balance int not null);
                insert into accounts (id, balance) values (1, 100);
                """).update();
    }

    private int readBalance(Connection connection) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
                "select balance from accounts where id = 1");
                ResultSet result = statement.executeQuery()) {
            result.next();
            return result.getInt(1);
        }
    }

    private void writeBalance(Connection connection, int balance) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
                "update accounts set balance = ? where id = 1")) {
            statement.setInt(1, balance);
            statement.executeUpdate();
        }
    }

    @Test
    void readCommittedSeesConcurrentCommitWhileRepeatableReadKeepsSnapshot() throws Exception {
        try (Connection observer = dataSource.getConnection();
                Connection writer = dataSource.getConnection()) {
            observer.setAutoCommit(false);
            observer.setTransactionIsolation(Connection.TRANSACTION_READ_COMMITTED);
            assertThat(readBalance(observer)).isEqualTo(100);

            writeBalance(writer, 200);

            assertThat(readBalance(observer)).isEqualTo(200);
            observer.commit();

            observer.setTransactionIsolation(Connection.TRANSACTION_REPEATABLE_READ);
            assertThat(readBalance(observer)).isEqualTo(200);
            writeBalance(writer, 300);
            assertThat(readBalance(observer)).isEqualTo(200);
            observer.commit();
            assertThat(readBalance(observer)).isEqualTo(300);
        }
    }

    private long deadTuples(String table) throws SQLException {
        try (Connection connection = dataSource.getConnection();
                PreparedStatement flush = connection.prepareStatement("select pg_stat_force_next_flush()");
                PreparedStatement query = connection.prepareStatement(
                        "select coalesce(n_dead_tup, 0) from pg_stat_user_tables where relname = ?")) {
            flush.execute();
            query.setString(1, table);
            try (ResultSet result = query.executeQuery()) {
                result.next();
                return result.getLong(1);
            }
        }
    }

    @Test
    void vacuumCannotRemoveDeadTuplesVisibleToAnOpenSnapshotUntilItCloses() throws Exception {
        jdbc.sql("""
                drop table if exists churn;
                create table churn (id int primary key, value text not null);
                alter table churn set (autovacuum_enabled = false);
                insert into churn (id, value)
                select g, 'initial-' || g from generate_series(1, 100) as g;
                """).update();

        try (Connection blocker = dataSource.getConnection();
                Connection writer = dataSource.getConnection()) {
            blocker.setAutoCommit(false);
            blocker.setTransactionIsolation(Connection.TRANSACTION_REPEATABLE_READ);
            try (PreparedStatement statement = blocker.prepareStatement("select count(*) from churn");
                    ResultSet result = statement.executeQuery()) {
                result.next();
                assertThat(result.getInt(1)).isEqualTo(100);
            }

            jdbc.sql("update churn set value = value || '-updated'").update();
            assertThat(deadTuples("churn")).isGreaterThanOrEqualTo(100);

            jdbc.sql("vacuum churn").update();
            assertThat(deadTuples("churn")).isGreaterThanOrEqualTo(100);

            blocker.commit();
            jdbc.sql("vacuum churn").update();
            assertThat(deadTuples("churn")).isZero();
        }
    }

    @Test
    void serializableConflictIsRetriedToCompletion() throws Exception {
        jdbc.sql("""
                drop table if exists ledger;
                create table ledger (id int primary key, balance int not null);
                insert into ledger (id, balance) values (1, 0);
                """).update();
        CountDownLatch bothRead = new CountDownLatch(2);
        AtomicInteger conflicts = new AtomicInteger();
        Callable<Void> increment = () -> {
            for (int attempt = 0; attempt < 6; attempt++) {
                try (Connection connection = dataSource.getConnection()) {
                    connection.setAutoCommit(false);
                    connection.setTransactionIsolation(Connection.TRANSACTION_SERIALIZABLE);
                    int balance;
                    try (PreparedStatement select = connection.prepareStatement(
                            "select balance from ledger where id = 1");
                            ResultSet result = select.executeQuery()) {
                        result.next();
                        balance = result.getInt(1);
                    }
                    if (attempt == 0) {
                        bothRead.countDown();
                        bothRead.await(5, TimeUnit.SECONDS);
                    }
                    try (PreparedStatement update = connection.prepareStatement(
                            "update ledger set balance = ? where id = 1")) {
                        update.setInt(1, balance + 1);
                        update.executeUpdate();
                    }
                    connection.commit();
                    return null;
                } catch (SQLException e) {
                    if ("40001".equals(e.getSQLState())) {
                        conflicts.incrementAndGet();
                        continue;
                    }
                    throw e;
                }
            }
            throw new IllegalStateException("too many serialization conflicts");
        };

        ExecutorService pool = Executors.newFixedThreadPool(2);
        try {
            Future<Void> first = pool.submit(increment);
            Future<Void> second = pool.submit(increment);
            first.get(15, TimeUnit.SECONDS);
            second.get(15, TimeUnit.SECONDS);
        } finally {
            pool.shutdownNow();
        }

        assertThat(jdbc.sql("select balance from ledger where id = 1").query(Integer.class).single())
                .isEqualTo(2);
        assertThat(conflicts.get()).isGreaterThanOrEqualTo(1);
    }
}
