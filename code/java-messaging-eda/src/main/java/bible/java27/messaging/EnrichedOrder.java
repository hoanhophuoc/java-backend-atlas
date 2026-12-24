package bible.java27.messaging;

public record EnrichedOrder(String eventId, String orderId, String sku, String productName, int totalPrice) {}
