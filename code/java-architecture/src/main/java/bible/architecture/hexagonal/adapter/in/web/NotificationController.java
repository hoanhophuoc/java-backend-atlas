package bible.architecture.hexagonal.adapter.in.web;

import bible.architecture.hexagonal.application.SendNotificationUseCase;
import bible.architecture.hexagonal.domain.NotificationReceipt;
import bible.architecture.hexagonal.domain.NotificationRequest;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    private final SendNotificationUseCase useCase;

    public NotificationController(SendNotificationUseCase useCase) {
        this.useCase = useCase;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.ACCEPTED)
    public NotificationReceipt send(@RequestBody SendNotificationRequest request) {
        NotificationReceipt receipt = useCase.send(new NotificationRequest(request.recipient(), request.message()));
        return new NotificationReceipt(receipt.id(), receipt.recipient(), receipt.status());
    }
}
