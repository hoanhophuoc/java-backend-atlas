package atlas.architecture.hexagonal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import atlas.architecture.hexagonal.application.NotificationSender;
import atlas.architecture.hexagonal.application.SendNotificationUseCase;
import atlas.architecture.hexagonal.domain.NotificationReceipt;
import atlas.architecture.hexagonal.domain.NotificationRequest;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class SendNotificationUseCaseTest {

    @Test
    void sendsNotificationThroughOutboundPortAndReturnsReceipt() {
        List<NotificationRequest> sent = new ArrayList<>();
        NotificationSender sender = request -> {
            sent.add(request);
            return "message-1";
        };
        SendNotificationUseCase useCase = new SendNotificationUseCase(sender);

        NotificationReceipt receipt = useCase.send(new NotificationRequest("reader@example.test", "Due tomorrow"));

        assertThat(receipt).isEqualTo(new NotificationReceipt("message-1", "reader@example.test", "SENT"));
        assertThat(sent).containsExactly(new NotificationRequest("reader@example.test", "Due tomorrow"));
    }

    @Test
    void generatesIdWhenAdapterReturnsBlankId() {
        SendNotificationUseCase useCase = new SendNotificationUseCase(request -> " ");

        NotificationReceipt receipt = useCase.send(new NotificationRequest("reader@example.test", "Hello"));

        assertThat(receipt.id()).isNotBlank();
        assertThat(receipt.status()).isEqualTo("SENT");
    }

    @Test
    void domainRejectsInvalidNotificationRequests() {
        assertThatThrownBy(() -> new NotificationRequest("not-an-email", "Hello"))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new NotificationRequest("reader@example.test", " "))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
