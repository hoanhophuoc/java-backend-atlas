package bible.config;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;
import org.junit.jupiter.api.Test;
import org.springframework.boot.WebApplicationType;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.ConfigurableApplicationContext;

class ConfigDataAndPrecedenceTest {

    @Test
    void profileGroupLoadsProfileFilesAndCommandLineOverridesThem() {
        try (ConfigurableApplicationContext context = new SpringApplicationBuilder(ConfigLabApplication.class)
                .web(WebApplicationType.NONE)
                .properties(
                        "spring.main.banner-mode=off",
                        "logging.level.root=WARN",
                        "app.notification.welcome-message=Hello from default properties")
                .run("--spring.profiles.active=production", "--app.notification.max-retries=9")) {
            assertThat(context.getEnvironment().getActiveProfiles())
                    .containsExactlyInAnyOrder("production", "prod", "metrics");

            NotificationProperties properties = context.getBean(NotificationProperties.class);
            assertThat(properties.welcomeMessage()).isEqualTo("Hello from prod");
            assertThat(properties.maxRetries()).isEqualTo(9);
            assertThat(properties.timeout()).isEqualTo(Duration.ofSeconds(2));
            assertThat(properties.channels()).containsExactly("email", "webhook");
            assertThat(properties.headers())
                    .containsEntry("team", "core")
                    .containsEntry("metrics-enabled", "true");
            assertThat(context.getBean(AuditSink.class).name()).isEqualTo("durable");
        }
    }
}
