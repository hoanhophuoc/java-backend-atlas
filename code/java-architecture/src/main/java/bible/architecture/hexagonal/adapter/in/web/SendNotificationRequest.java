package bible.architecture.hexagonal.adapter.in.web;

public record SendNotificationRequest(String recipient, String message) {
}
