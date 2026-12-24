package bible.java27.datastores;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.zaxxer.hikari.HikariDataSource;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.util.Map;
import javax.sql.DataSource;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

class PostgresEssentialsTest extends DataStoresIntegrationTest {

    @Autowired
    private JdbcClient jdbc;

    @Autowired
    private DataSource dataSource;

    @Autowired
    private PlatformTransactionManager transactionManager;

    @BeforeEach
    void createCatalogTable() {
        jdbc.sql("""
                drop table if exists catalog_item;
                create table catalog_item (
                    id bigint generated always as identity primary key,
                    sku text not null unique,
                    name text not null check (length(name) > 0),
                    payload jsonb not null,
                    created_at timestamptz not null
                )
                """).update();
    }

    @Test
    void connectsToPostgresNineteenThroughBoundedHikariPool() {
        String version = jdbc.sql("select version()").query(String.class).single();
        int versionNum = jdbc.sql("select current_setting('server_version_num')::int")
                .query(Integer.class).single();

        assertThat(version).startsWith("PostgreSQL 19");
        assertThat(versionNum).isGreaterThanOrEqualTo(190000);
        assertThat(dataSource).isInstanceOf(HikariDataSource.class);
        assertThat(((HikariDataSource) dataSource).getMaximumPoolSize()).isEqualTo(4);
        assertThat(jdbc.sql("select current_schema()").query(String.class).single()).isEqualTo("public");
    }

    @Test
    void supportsIdentityUuidV7JsonbAndTimeZoneAwareTimestamps() {
        OffsetDateTime instant = OffsetDateTime.parse("2026-01-01T00:00:00Z");
        jdbc.sql("""
                insert into catalog_item (sku, name, payload, created_at)
                values (:sku, :name, cast(:payload as jsonb), :createdAt)
                """)
                .param("sku", "sku-1")
                .param("name", "Database Book")
                .param("payload", "{\"category\":\"db\",\"tags\":[\"postgres\",\"jsonb\"]}")
                .param("createdAt", instant)
                .update();

        String category = jdbc.sql("""
                select payload->>'category' from catalog_item
                where payload @> '{"tags":["postgres"]}'::jsonb and sku = :sku
                """).param("sku", "sku-1").query(String.class).single();
        LocalDateTime utc = jdbc.sql("select created_at at time zone 'UTC' from catalog_item where sku = :sku")
                .param("sku", "sku-1").query(LocalDateTime.class).single();
        String uuidV7 = jdbc.sql("select uuidv7()::text").query(String.class).single();

        assertThat(category).isEqualTo("db");
        assertThat(utc).isEqualTo(LocalDateTime.of(2026, 1, 1, 0, 0));
        assertThat(uuidV7).matches("[0-9a-f]{8}-[0-9a-f]{4}-7[0-9a-f]{3}-[89ab][0-9a-f]{3}-[0-9a-f]{12}");
        assertThat(jdbc.sql("select count(*) from catalog_item").query(Long.class).single()).isEqualTo(1L);
    }

    @Test
    void rejectsDuplicateSkuAndBlankNameWithDatabaseConstraints() {
        Map<String, Object> valid = Map.of(
                "sku", "sku-unique",
                "name", "Valid Name",
                "payload", "{\"category\":\"db\"}",
                "createdAt", OffsetDateTime.parse("2026-01-01T00:00:00Z"));
        jdbc.sql("""
                insert into catalog_item (sku, name, payload, created_at)
                values (:sku, :name, cast(:payload as jsonb), :createdAt)
                """).params(valid).update();

        assertThatThrownBy(() -> jdbc.sql("""
                insert into catalog_item (sku, name, payload, created_at)
                values (:sku, :name, cast(:payload as jsonb), :createdAt)
                """).params(valid).update())
                .isInstanceOf(DataIntegrityViolationException.class);

        assertThatThrownBy(() -> jdbc.sql("""
                insert into catalog_item (sku, name, payload, created_at)
                values ('sku-blank', '', '{}'::jsonb, now())
                """).update())
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void transactionRollsBackOnUncheckedFailure() {
        TransactionTemplate tx = new TransactionTemplate(transactionManager);
        assertThatThrownBy(() -> tx.executeWithoutResult(status -> {
            jdbc.sql("""
                    insert into catalog_item (sku, name, payload, created_at)
                    values ('rollback-sku', 'Rollback Book', '{}'::jsonb, now())
                    """).update();
            throw new IllegalStateException("force rollback");
        })).isInstanceOf(IllegalStateException.class);

        assertThat(jdbc.sql("select count(*) from catalog_item where sku = 'rollback-sku'")
                .query(Long.class).single()).isZero();
    }
}
