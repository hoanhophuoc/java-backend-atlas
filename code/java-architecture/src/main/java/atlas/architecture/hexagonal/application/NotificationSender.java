package atlas.architecture.hexagonal.application;

import atlas.architecture.hexagonal.domain.NotificationRequest;

public interface NotificationSender {

    String send(NotificationRequest request);
}
