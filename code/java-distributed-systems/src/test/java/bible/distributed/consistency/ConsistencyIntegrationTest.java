package bible.distributed.consistency;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;
import bible.distributed.DistributedSystemsIntegrationTest;

class ConsistencyIntegrationTest extends DistributedSystemsIntegrationTest {

    @Autowired
    private AccountRepository accounts;

    @Autowired
    private OrderRepository orders;

    @Autowired
    private OutboxEventRepository outbox;

    @Autowired
    private OrderPlacementService orderPlacement;

    @Autowired
    private OutboxRelay outboxRelay;

    @Autowired
    private PlatformTransactionManager transactionManager;

    @BeforeEach
    void cleanDatabase() {
        outbox.deleteAll();
        orders.deleteAll();
        accounts.deleteAll();
    }

    @Test
    void optimisticLockingDetectsConcurrentLostUpdate() throws Exception {
        accounts.saveAndFlush(new AccountEntity(1L, "initial", 100));
        TransactionTemplate transactions = new TransactionTemplate(transactionManager);
        CountDownLatch loaded = new CountDownLatch(2);
        CountDownLatch proceed = new CountDownLatch(1);
        List<Throwable> failures = Collections.synchronizedList(new ArrayList<>());
        ExecutorService executor = Executors.newFixedThreadPool(2);
        try {
            List<Future<String>> futures = new ArrayList<>();
            for (int attempt = 0; attempt < 2; attempt++) {
                String owner = "owner-" + attempt;
                futures.add(executor.submit(() -> {
                    try {
                        transactions.executeWithoutResult(status -> {
                            AccountEntity account = accounts.findById(1L).orElseThrow();
                            loaded.countDown();
                            try {
                                if (!proceed.await(5, TimeUnit.SECONDS)) {
                                    throw new IllegalStateException("timed out waiting for peer");
                                }
                            } catch (InterruptedException ex) {
                                Thread.currentThread().interrupt();
                                throw new IllegalStateException(ex);
                            }
                            account.setOwner(owner);
                            accounts.saveAndFlush(account);
                        });
                        return owner;
                    } catch (OptimisticLockingFailureException conflict) {
                        failures.add(conflict);
                        return null;
                    }
                }));
            }
            assertThat(loaded.await(5, TimeUnit.SECONDS)).isTrue();
            proceed.countDown();
            List<String> winners = new ArrayList<>();
            for (Future<String> future : futures) {
                String winner = future.get(10, TimeUnit.SECONDS);
                if (winner != null) {
                    winners.add(winner);
                }
            }

            assertThat(winners).hasSize(1);
            assertThat(failures).hasSize(1);
            assertThat(failures.getFirst()).isInstanceOf(OptimisticLockingFailureException.class);
            AccountEntity stored = accounts.findById(1L).orElseThrow();
            assertThat(stored.getVersion()).isEqualTo(1);
            assertThat(stored.getOwner()).isEqualTo(winners.getFirst());
        } finally {
            executor.shutdownNow();
        }
    }

    @Test
    void orderAndOutboxEventCommitInOneTransaction() {
        OrderEntity order = orderPlacement.place("isbn-1", 2);

        assertThat(orders.findById(order.getId())).isPresent();
        List<OutboxEventEntity> events = outbox.findAll();
        assertThat(events).hasSize(1);
        OutboxEventEntity event = events.getFirst();
        assertThat(event.getAggregateId()).isEqualTo(String.valueOf(order.getId()));
        assertThat(event.getEventType()).isEqualTo("OrderPlaced");
        assertThat(event.getPayload()).isEqualTo("order:" + order.getId() + ":isbn-1:2");
        assertThat(event.getPublishedAt()).isNull();
    }

    @Test
    void relayPublishesEachPendingEventOnce() {
        orderPlacement.place("isbn-2", 1);
        List<String> delivered = new ArrayList<>();

        OutboxRelayResult first = outboxRelay.relayOnce(event -> delivered.add(event.getPayload()));
        OutboxRelayResult second = outboxRelay.relayOnce(event -> delivered.add(event.getPayload()));

        assertThat(first).isEqualTo(new OutboxRelayResult(1, 0));
        assertThat(second).isEqualTo(new OutboxRelayResult(0, 0));
        assertThat(delivered).hasSize(1);
        assertThat(delivered.getFirst()).contains("isbn-2");
        assertThat(outbox.findAll().getFirst().getPublishedAt()).isNotNull();
    }

    @Test
    void failedPublishStaysPendingAndRetryDeliversIt() {
        orderPlacement.place("isbn-3", 4);
        OutboxPublisher failing = event -> {
            throw new IllegalStateException("broker down");
        };

        OutboxRelayResult failed = outboxRelay.relayOnce(failing);

        assertThat(failed).isEqualTo(new OutboxRelayResult(0, 1));
        assertThat(outbox.findAll().getFirst().getPublishedAt()).isNull();

        List<String> delivered = new ArrayList<>();
        OutboxRelayResult retried = outboxRelay.relayOnce(event -> delivered.add(event.getPayload()));

        assertThat(retried).isEqualTo(new OutboxRelayResult(1, 0));
        assertThat(delivered).hasSize(1);
        assertThat(outbox.findAll().getFirst().getPublishedAt()).isNotNull();
    }

    @Test
    void invalidOrderDoesNotWriteOrderOrOutbox() {
        assertThatThrownBy(() -> orderPlacement.place("isbn-4", 0))
                .isInstanceOf(IllegalArgumentException.class);

        assertThat(orders.count()).isZero();
        assertThat(outbox.count()).isZero();
    }
}
