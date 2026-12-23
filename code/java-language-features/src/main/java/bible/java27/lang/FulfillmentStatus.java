package bible.java25.lang;

/** Sealed hierarchy: only the nested records below may implement it. */
public sealed interface FulfillmentStatus
        permits FulfillmentStatus.Pending,
                FulfillmentStatus.Paid,
                FulfillmentStatus.Shipped,
                FulfillmentStatus.Cancelled {

    record Pending() implements FulfillmentStatus {
    }

    record Paid(String transactionId) implements FulfillmentStatus {
    }

    record Shipped(String trackingNumber, String carrier) implements FulfillmentStatus {
    }

    record Cancelled(String reason) implements FulfillmentStatus {
    }
}
