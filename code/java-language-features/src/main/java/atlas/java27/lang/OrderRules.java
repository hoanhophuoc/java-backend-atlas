package atlas.java27.lang;

/** Pattern matching, record patterns, guards and null handling on Java 27. */
public final class OrderRules {

    private OrderRules() {
    }

    /** Exhaustive switch over a sealed hierarchy; null is handled explicitly. */
    public static String describeStatus(FulfillmentStatus status) {
        return switch (status) {
            case null -> "missing";
            case FulfillmentStatus.Pending _ -> "waiting for payment";
            case FulfillmentStatus.Paid(var transactionId) -> "paid by " + transactionId;
            case FulfillmentStatus.Shipped(var tracking, var carrier) ->
                    "shipped by " + carrier + " (" + tracking + ")";
            case FulfillmentStatus.Cancelled(var reason) -> "cancelled: " + reason;
        };
    }

    /** Nested record pattern plus unnamed pattern for the items list. */
    public static String shippingLabel(Order order) {
        return switch (order) {
            case Order(var id,
                      Customer(var name, Address(var city, var country)),
                      _,
                      FulfillmentStatus.Shipped(var tracking, var carrier)) ->
                    id + " | " + name + " | " + city + ", " + country
                            + " | " + carrier + " " + tracking;
            case Order(var id, _, _, _) -> id + " | not shipped yet";
        };
    }

    /** Guarded patterns with `when`; order matters because guards are tested top-down. */
    public static String riskLevel(Order order) {
        return switch (order) {
            case Order(_, _, var items, _) when items.stream()
                    .anyMatch(item -> item.quantity() >= 100) -> "bulk";
            case Order(_, _, _, FulfillmentStatus.Paid _) when order.totalCents() > 100_000 ->
                    "high-value";
            case Order(_, _, _, FulfillmentStatus.Cancelled _) -> "cancelled";
            case Order(_, _, _, _) -> "normal";
        };
    }

    /** Pattern matching for instanceof with flow scoping. */
    public static String normalize(Object value) {
        if (value instanceof String s && !s.isBlank()) {
            return s.trim().toLowerCase();
        }
        return "unknown";
    }

    public static String label(Object value) {
        return switch (value) {
            case null -> "null";
            case LineItem(var sku, var quantity, var price) when quantity > 1 ->
                    sku + " x" + quantity + " @" + price;
            case LineItem(var sku, _, var price) -> sku + " @" + price;
            case Customer(String name, Address(String city, _)) -> name + " (" + city + ")";
            case String s when s.isBlank() -> "blank";
            case String s -> "text:" + s;
            default -> value.toString();
        };
    }
}
