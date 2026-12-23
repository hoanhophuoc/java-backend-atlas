package bible.java25.lang;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;
import org.junit.jupiter.api.Test;

class LanguageFeaturesTest {

    private static Order order(FulfillmentStatus status) {
        return new Order(
                "ORD-1",
                new Customer("An", new Address("Da Nang", "VN")),
                List.of(new LineItem("SKU-1", 2, 50_000)),
                status);
    }

    @Test
    void recordGeneratesAccessorsEqualityAndValidation() {
        var item = new LineItem("SKU-1", 2, 1_500);
        assertEquals("SKU-1", item.sku());
        assertEquals(3_000, item.totalCents());
        assertEquals(new LineItem("SKU-1", 2, 1_500), item);
        assertEquals(new LineItem("SKU-1", 2, 1_500).hashCode(), item.hashCode());
        assertNotEquals(item, new LineItem("SKU-1", 3, 1_500));
        assertThrows(IllegalArgumentException.class, () -> new LineItem("SKU-1", 0, 100));
        assertThrows(IllegalArgumentException.class,
                () -> new Order("ORD-1",
                        new Customer("An", new Address("Da Nang", "VN")),
                        List.of(), new FulfillmentStatus.Pending()));
        var items = new java.util.ArrayList<LineItem>();
        items.add(item);
        var order = new Order("ORD-1",
                new Customer("An", new Address("Da Nang", "VN")),
                items, new FulfillmentStatus.Pending());
        items.clear();
        assertEquals(1, order.items().size(), "defensive copy in compact constructor");
    }

    @Test
    void exhaustiveSwitchOverSealedTypeAndNull() {
        assertEquals("missing", OrderRules.describeStatus(null));
        assertEquals("waiting for payment",
                OrderRules.describeStatus(new FulfillmentStatus.Pending()));
        assertEquals("paid by TX-9",
                OrderRules.describeStatus(new FulfillmentStatus.Paid("TX-9")));
        assertEquals("shipped by GHN (TRK-1)",
                OrderRules.describeStatus(new FulfillmentStatus.Shipped("TRK-1", "GHN")));
        assertEquals("cancelled: fraud",
                OrderRules.describeStatus(new FulfillmentStatus.Cancelled("fraud")));
    }

    @Test
    void nestedRecordPatternsAndUnnamedPattern() {
        Order shipped = order(new FulfillmentStatus.Shipped("TRK-1", "GHN"));
        assertEquals("ORD-1 | An | Da Nang, VN | GHN TRK-1",
                OrderRules.shippingLabel(shipped));
        assertEquals("ORD-1 | not shipped yet",
                OrderRules.shippingLabel(order(new FulfillmentStatus.Pending())));
    }

    @Test
    void guardedPatternsUseTopDownOrder() {
        var bulk = new Order("ORD-2",
                new Customer("Binh", new Address("Ha Noi", "VN")),
                List.of(new LineItem("SKU-2", 100, 10)),
                new FulfillmentStatus.Paid("TX-2"));
        assertEquals("bulk", OrderRules.riskLevel(bulk));
        var highValue = new Order("ORD-3",
                new Customer("Chi", new Address("Hue", "VN")),
                List.of(new LineItem("SKU-3", 2, 60_000)),
                new FulfillmentStatus.Paid("TX-3"));
        assertEquals("high-value", OrderRules.riskLevel(highValue));
        assertEquals("normal", OrderRules.riskLevel(order(new FulfillmentStatus.Pending())));
        assertEquals("cancelled",
                OrderRules.riskLevel(order(new FulfillmentStatus.Cancelled("test"))));
    }

    @Test
    void instanceofPatternAndObjectSwitch() {
        assertEquals("abc", OrderRules.normalize("  ABC "));
        assertEquals("unknown", OrderRules.normalize(42));
        assertEquals("unknown", OrderRules.normalize("   "));

        assertEquals("null", OrderRules.label(null));
        assertEquals("SKU-1 x2 @1500",
                OrderRules.label(new LineItem("SKU-1", 2, 1_500)));
        assertEquals("SKU-1 @1500",
                OrderRules.label(new LineItem("SKU-1", 1, 1_500)));
        assertEquals("An (Da Nang)",
                OrderRules.label(new Customer("An", new Address("Da Nang", "VN"))));
        assertEquals("blank", OrderRules.label(" "));
        assertEquals("text:hi", OrderRules.label("hi"));
    }
}
