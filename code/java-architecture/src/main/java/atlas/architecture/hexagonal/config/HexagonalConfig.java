package atlas.architecture.hexagonal.config;

import atlas.architecture.hexagonal.adapter.out.memory.RecordingNotificationSender;
import atlas.architecture.hexagonal.application.SendNotificationUseCase;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class HexagonalConfig {

    @Bean
    RecordingNotificationSender recordingNotificationSender() {
        return new RecordingNotificationSender();
    }

    @Bean
    SendNotificationUseCase sendNotificationUseCase(RecordingNotificationSender sender) {
        return new SendNotificationUseCase(sender);
    }
}
