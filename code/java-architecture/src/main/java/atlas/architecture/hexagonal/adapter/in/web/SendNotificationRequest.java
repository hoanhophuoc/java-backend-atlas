package atlas.architecture.hexagonal.adapter.in.web;

public record SendNotificationRequest(String recipient, String message) {
}
