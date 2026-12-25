package bible.architecture.hexagonal.application;

import bible.architecture.hexagonal.domain.NotificationRequest;

public interface NotificationSender {

    String send(NotificationRequest request);
}
