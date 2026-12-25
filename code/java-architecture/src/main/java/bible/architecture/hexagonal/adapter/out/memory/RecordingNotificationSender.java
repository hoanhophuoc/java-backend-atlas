package bible.architecture.hexagonal.adapter.out.memory;

import bible.architecture.hexagonal.application.NotificationSender;
import bible.architecture.hexagonal.domain.NotificationRequest;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicInteger;

public class RecordingNotificationSender implements NotificationSender {

    private final AtomicInteger sequence = new AtomicInteger();
    private final List<NotificationRequest> sent = new CopyOnWriteArrayList<>();

    @Override
    public String send(NotificationRequest request) {
        sent.add(request);
        return "notification-" + sequence.incrementAndGet();
    }

    public List<NotificationRequest> sent() {
        return List.copyOf(sent);
    }
}
