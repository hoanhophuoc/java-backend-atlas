package bible.java27.messaging;

public record OrderEvent(String eventId, String orderId, String sku, int quantity) {}
