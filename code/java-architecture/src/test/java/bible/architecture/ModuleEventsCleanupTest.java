package bible.architecture;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

import bible.architecture.inventory.InventoryService;
import bible.architecture.order.OrderService;
import java.time.Duration;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.modulith.events.CompletedEventPublications;

@SpringBootTest
class ModuleEventsCleanupTest {

    @Autowired
    private OrderService orders;

    @Autowired
    private InventoryService inventory;

    @Autowired
    private CompletedEventPublications completedPublications;

    @Test
    void deleteCompletionModeRemovesCompletedPublications() {
        String isbn = "9780000000202";
        inventory.receive(isbn, 4);

        orders.place(isbn, 1);

        await().atMost(Duration.ofSeconds(10))
                .untilAsserted(() -> assertThat(inventory.stockFor(isbn)).isEqualTo(3));
        assertThat(completedPublications.findAll()).isEmpty();
    }
}
