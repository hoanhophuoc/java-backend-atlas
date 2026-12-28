package atlas.java27.lang;

import java.util.Objects;

public record LineItem(String sku, int quantity, int unitPriceCents) {
    public LineItem {
        Objects.requireNonNull(sku, "sku");
        if (quantity <= 0) {
            throw new IllegalArgumentException("quantity must be positive");
        }
        if (unitPriceCents < 0) {
            throw new IllegalArgumentException("unitPriceCents must be >= 0");
        }
    }

    public int totalCents() {
        return quantity * unitPriceCents;
    }
}
