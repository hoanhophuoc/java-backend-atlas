package bible.architecture.inventory;

import static org.assertj.core.api.Assertions.assertThat;

import bible.architecture.order.OrderPlaced;
import bible.architecture.order.OrderService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.modulith.test.ApplicationModuleTest;
import org.springframework.modulith.test.Scenario;

@ApplicationModuleTest(mode = ApplicationModuleTest.BootstrapMode.DIRECT_DEPENDENCIES,
        extraIncludes = "order")
class ModuleEventsIntegrationTest {

    @Autowired
    private OrderService orders;

    @Autowired
    private InventoryService inventory;

    @Test
    void orderPlacementReservesStockThroughModuleListener(Scenario scenario) {
        String isbn = "9780000000101";
        inventory.receive(isbn, 10);

        scenario.stimulate(() -> orders.place(isbn, 2))
                .andWaitForStateChange(() -> inventory.stockFor(isbn))
                .andVerify(stock -> assertThat(stock).isEqualTo(8));
    }

    @Test
    void orderPlacementPublishesOrderPlacedEvent(Scenario scenario) {
        String isbn = "9780000000102";
        inventory.receive(isbn, 3);

        scenario.stimulate(() -> orders.place(isbn, 1))
                .andWaitForEventOfType(OrderPlaced.class)
                .matching(event -> event.isbn().equals(isbn))
                .toArrive();
    }
}
