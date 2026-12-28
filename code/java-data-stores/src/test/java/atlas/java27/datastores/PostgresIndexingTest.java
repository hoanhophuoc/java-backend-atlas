package atlas.java27.datastores;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.simple.JdbcClient;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class PostgresIndexingTest extends DataStoresIntegrationTest {

    @Autowired
    private JdbcClient jdbc;

    @BeforeAll
    void seedOrders() {
        jdbc.sql("""
                drop table if exists orders;
                create table orders (
                    id bigint generated always as identity primary key,
                    customer_id int not null,
                    status text not null,
                    created_at timestamptz not null,
                    total numeric(12,2) not null,
                    payload jsonb not null
                )
                """).update();
        jdbc.sql("""
                insert into orders (customer_id, status, created_at, total, payload)
                select g % 500,
                       case when g <= 20 then 'OPEN' else 'CLOSED' end,
                       timestamptz '2026-01-01 00:00:00+00' + (g * interval '1 second'),
                       (g % 1000)::numeric(12,2),
                       jsonb_build_object(
                           'vip', (g % 20000 = 0),
                           'channel', case when g % 2 = 0 then 'web' else 'app' end)
                from generate_series(1, 100000) as g
                """).update();
        jdbc.sql("analyze orders").update();
    }

    @BeforeEach
    void dropTestIndexes() {
        jdbc.sql("""
                drop index if exists idx_orders_customer_status_created;
                drop index if exists idx_orders_open;
                drop index if exists idx_orders_lower_status_created;
                drop index if exists idx_orders_payload_gin
                """).update();
        jdbc.sql("analyze orders").update();
    }

    private String explain(String query) {
        return jdbc.sql("explain (format json) " + query).query(String.class).single();
    }

    @Test
    void compositeIndexRemovesSequentialScanForCustomerStatusQuery() {
        String query = "select id from orders "
                + "where customer_id = 10 and status = 'OPEN' "
                + "order by created_at desc limit 10";
        assertThat(jdbc.sql(query).query(Long.class).list()).isNotEmpty();
        assertThat(explain(query)).contains("Seq Scan");

        jdbc.sql("create index idx_orders_customer_status_created "
                + "on orders (customer_id, status, created_at desc)").update();
        jdbc.sql("analyze orders").update();

        String plan = explain(query);
        assertThat(plan).contains("idx_orders_customer_status_created");
        assertThat(plan).doesNotContain("Seq Scan");
    }

    @Test
    void partialIndexServesSmallOpenSubset() {
        String query = "select id from orders where status = 'OPEN' "
                + "order by created_at desc limit 10";
        assertThat(jdbc.sql(query).query(Long.class).list()).hasSize(10);
        assertThat(explain(query)).contains("Seq Scan");

        jdbc.sql("create index idx_orders_open on orders (created_at desc) "
                + "where status = 'OPEN'").update();
        jdbc.sql("analyze orders").update();

        String plan = explain(query);
        assertThat(plan).contains("idx_orders_open");
        assertThat(plan).doesNotContain("Seq Scan");
    }

    @Test
    void expressionIndexMatchesLowercasePredicate() {
        String query = "select id from orders where lower(status) = 'open' "
                + "order by created_at desc limit 10";
        assertThat(explain(query)).doesNotContain("idx_orders_lower_status_created");

        jdbc.sql("create index idx_orders_lower_status_created "
                + "on orders (lower(status), created_at desc)").update();
        jdbc.sql("analyze orders").update();

        String plan = explain(query);
        assertThat(plan).contains("idx_orders_lower_status_created");
        assertThat(plan).doesNotContain("Seq Scan");
    }

    @Test
    void ginIndexSupportsJsonbContainmentQuery() {
        String query = "select count(*) from orders where payload @> '{\"vip\": true}'::jsonb";
        assertThat(jdbc.sql(query).query(Long.class).single()).isEqualTo(5L);
        assertThat(explain(query)).contains("Seq Scan");

        jdbc.sql("create index idx_orders_payload_gin on orders using gin (payload)").update();
        jdbc.sql("analyze orders").update();

        String plan = explain(query);
        assertThat(plan).contains("idx_orders_payload_gin");
        assertThat(plan).contains("Bitmap Index Scan");
    }
}
