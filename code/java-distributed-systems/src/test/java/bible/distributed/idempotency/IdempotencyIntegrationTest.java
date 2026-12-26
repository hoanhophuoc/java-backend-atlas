package bible.distributed.idempotency;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;
import bible.distributed.DistributedSystemsIntegrationTest;

class IdempotencyIntegrationTest extends DistributedSystemsIntegrationTest {

    @Autowired
    private IdempotentPaymentGateway gateway;

    @Autowired
    private PaymentRepository payments;

    @Autowired
    private IdempotencyKeyRepository keys;

    @Autowired
    private InboxMessageHandler inboxHandler;

    @Autowired
    private InboxMessageRepository inbox;

    @Autowired
    private WebApplicationContext webContext;

    @BeforeEach
    void cleanDatabase() {
        inbox.deleteAll();
        keys.deleteAll();
        payments.deleteAll();
    }

    @Test
    void chargePersistsPaymentAndIdempotencyRecord() {
        PaymentResult result = gateway.charge("key-1", "hash-a", 1500);

        assertThat(result.replayed()).isFalse();
        assertThat(result.response().paymentId()).isNotNull();
        assertThat(result.response().amount()).isEqualTo(1500);
        assertThat(result.response().status()).isEqualTo("CHARGED");
        assertThat(payments.count()).isEqualTo(1);
        assertThat(keys.findById("key-1")).isPresent();
        assertThat(keys.findById("key-1").orElseThrow().getRequestHash()).isEqualTo("hash-a");
    }

    @Test
    void replayReturnsStoredResponseWithoutSecondCharge() {
        PaymentResult first = gateway.charge("key-replay", "hash-a", 1500);
        PaymentResult second = gateway.charge("key-replay", "hash-a", 1500);

        assertThat(first.replayed()).isFalse();
        assertThat(second.replayed()).isTrue();
        assertThat(second.response()).isEqualTo(first.response());
        assertThat(payments.count()).isEqualTo(1);
    }

    @Test
    void sameKeyWithDifferentRequestFingerprintIsRejected() {
        gateway.charge("key-conflict", "hash-a", 1500);

        assertThatThrownBy(() -> gateway.charge("key-conflict", "hash-b", 999))
                .isInstanceOf(IdempotencyConflictException.class);
        assertThat(payments.count()).isEqualTo(1);
    }

    @Test
    void concurrentSameKeyCreatesOnePaymentAndBothCallersGetIt() throws Exception {
        CountDownLatch start = new CountDownLatch(1);
        ExecutorService executor = Executors.newFixedThreadPool(2);
        try {
            List<Future<PaymentResult>> futures = new ArrayList<>();
            for (int i = 0; i < 2; i++) {
                futures.add(executor.submit(() -> {
                    start.await(5, TimeUnit.SECONDS);
                    return gateway.charge("key-race", "hash-race", 700);
                }));
            }
            start.countDown();
            List<PaymentResult> results = new ArrayList<>();
            for (Future<PaymentResult> future : futures) {
                results.add(future.get(10, TimeUnit.SECONDS));
            }

            assertThat(results).hasSize(2);
            assertThat(results.get(0).response().paymentId())
                    .isEqualTo(results.get(1).response().paymentId());
            assertThat(results.stream().filter(PaymentResult::replayed).count()).isEqualTo(1);
            assertThat(payments.findByIdempotencyKey("key-race")).isPresent();
            assertThat(payments.count()).isEqualTo(1);
        } finally {
            executor.shutdownNow();
        }
    }

    @Test
    void controllerReturns201Then200ForReplayAnd409ForMismatch() throws Exception {
        MockMvc mvc = MockMvcBuilders.webAppContextSetup(webContext).build();
        String firstBody = "{\"amount\":500,\"currency\":\"usd\"}";
        String mismatchedBody = "{\"amount\":600,\"currency\":\"usd\"}";

        mvc.perform(post("/api/payments")
                        .header("Idempotency-Key", "key-http")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(firstBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.amount").value(500))
                .andExpect(jsonPath("$.status").value("CHARGED"));

        mvc.perform(post("/api/payments")
                        .header("Idempotency-Key", "key-http")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(firstBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.amount").value(500));

        mvc.perform(post("/api/payments")
                        .header("Idempotency-Key", "key-http")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(mismatchedBody))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.title").value("Idempotency key conflict"));

        assertThat(payments.count()).isEqualTo(1);
        assertThat(keys.count()).isEqualTo(1);
    }

    @Test
    void inboxIgnoresSequentialAndConcurrentDuplicateDeliveries() throws Exception {
        assertThat(inboxHandler.handle("msg-sequential", 100)).isTrue();
        assertThat(inboxHandler.handle("msg-sequential", 100)).isFalse();

        CountDownLatch start = new CountDownLatch(1);
        ExecutorService executor = Executors.newFixedThreadPool(2);
        try {
            List<Future<Boolean>> futures = new ArrayList<>();
            for (int i = 0; i < 2; i++) {
                futures.add(executor.submit(() -> {
                    start.await(5, TimeUnit.SECONDS);
                    return inboxHandler.handle("msg-concurrent", 250);
                }));
            }
            start.countDown();
            List<Boolean> handled = new ArrayList<>();
            for (Future<Boolean> future : futures) {
                handled.add(future.get(10, TimeUnit.SECONDS));
            }

            assertThat(handled.stream().filter(Boolean::booleanValue).count()).isEqualTo(1);
            assertThat(inbox.existsById("msg-sequential")).isTrue();
            assertThat(inbox.existsById("msg-concurrent")).isTrue();
            assertThat(inbox.count()).isEqualTo(2);
        } finally {
            executor.shutdownNow();
        }
    }
}
