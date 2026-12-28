package atlas.architecture.hexagonal.domain;

public record NotificationRequest(String recipient, String message) {

    public NotificationRequest {
        if (recipient == null || recipient.isBlank() || !recipient.contains("@")) {
            throw new IllegalArgumentException("Recipient must be an email address");
        }
        if (message == null || message.isBlank() || message.length() > 500) {
            throw new IllegalArgumentException("Message must be 1-500 characters");
        }
    }
}
