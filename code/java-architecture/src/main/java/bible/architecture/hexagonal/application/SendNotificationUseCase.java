package bible.architecture.hexagonal.application;

import bible.architecture.hexagonal.domain.NotificationReceipt;
import bible.architecture.hexagonal.domain.NotificationRequest;
import java.util.UUID;

public class SendNotificationUseCase {

    private final NotificationSender sender;

    public SendNotificationUseCase(NotificationSender sender) {
        this.sender = sender;
    }

    public NotificationReceipt send(NotificationRequest request) {
        String id = sender.send(request);
        return new NotificationReceipt(id == null || id.isBlank() ? UUID.randomUUID().toString() : id,
                request.recipient(), "SENT");
    }
}
