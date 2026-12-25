package bible.architecture;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

import bible.architecture.inventory.InventoryService;
import bible.architecture.order.OrderPlaced;
import bible.architecture.order.OrderService;
import java.time.Duration;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.modulith.events.CompletedEventPublications;
import org.springframework.modulith.events.EventPublication;

@SpringBootTest(properties = "spring.modulith.events.completion-mode=update")
class ModuleEventsRegistryTest {

    @Autowired
    private OrderService orders;

    @Autowired
    private InventoryService inventory;

    @Autowired
    private CompletedEventPublications completedPublications;

    @Test
    void orderEventIsRecordedAndCompletedInPublicationRegistry() {
        String isbn = "9780000000201";
        inventory.receive(isbn, 5);

        orders.place(isbn, 2);

        await().atMost(Duration.ofSeconds(10)).untilAsserted(() -> {
            assertThat(completedPublications.findAll()).anySatisfy(publication -> {
                assertThat(publication.getEvent()).isInstanceOf(OrderPlaced.class);
                assertThat(publication.isCompleted()).isTrue();
                assertThat(publication.getStatus()).isEqualTo(EventPublication.Status.COMPLETED);
                assertThat(publication.getCompletionAttempts()).isGreaterThanOrEqualTo(1);
            });
            assertThat(inventory.stockFor(isbn)).isEqualTo(3);
        });
    }
}
