package atlas.java27.lang;

import java.util.List;
import java.util.Objects;

public record Order(
        String id,
        Customer customer,
        List<LineItem> items,
        FulfillmentStatus status) {

    public Order {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(customer, "customer");
        items = List.copyOf(Objects.requireNonNull(items, "items"));
        if (items.isEmpty()) {
            throw new IllegalArgumentException("order must have at least one item");
        }
        Objects.requireNonNull(status, "status");
    }

    public int totalCents() {
        return items.stream().mapToInt(LineItem::totalCents).sum();
    }
}
