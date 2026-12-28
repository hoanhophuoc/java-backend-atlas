package atlas.config;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.context.properties.bind.validation.BindValidationException;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.StandardEnvironment;
import org.springframework.core.env.SystemEnvironmentPropertySource;

class NotificationPropertiesBindingTest {

    private final ApplicationContextRunner runner = new ApplicationContextRunner()
            .withUserConfiguration(PropertiesTestConfiguration.class);

    @Test
    void bindsDefaultsAndRelaxedNames() {
        runner.withPropertyValues(
                        "app.notification.welcome_message=Hello from relaxed names",
                        "app.notification.max_retries=5",
                        "app.notification.channels=email,webhook",
                        "app.notification.headers.team=core",
                        "app.notification.retry.backoff-ms=750",
                        "app.notification.retry.multiplier=2.0")
                .run(context -> {
                    assertThat(context).hasNotFailed();
                    NotificationProperties properties = context.getBean(NotificationProperties.class);
                    assertThat(properties.enabled()).isTrue();
                    assertThat(properties.welcomeMessage()).isEqualTo("Hello from relaxed names");
                    assertThat(properties.maxRetries()).isEqualTo(5);
                    assertThat(properties.timeout()).isEqualTo(Duration.ofSeconds(2));
                    assertThat(properties.channels()).containsExactly("email", "webhook");
                    assertThat(properties.headers()).containsExactlyEntriesOf(Map.of("team", "core"));
                    assertThat(properties.retry().backoffMs()).isEqualTo(750);
                    assertThat(properties.retry().multiplier()).isEqualTo(2.0);
                });
    }

    @Test
    void bindsEnvironmentStyleNamesAndTestPropertiesOverrideThem() {
        runner.withInitializer(context -> context.getEnvironment().getPropertySources().replace(
                        StandardEnvironment.SYSTEM_ENVIRONMENT_PROPERTY_SOURCE_NAME,
                        new SystemEnvironmentPropertySource(
                                StandardEnvironment.SYSTEM_ENVIRONMENT_PROPERTY_SOURCE_NAME,
                                Map.of(
                                        "APP_NOTIFICATION_WELCOME_MESSAGE", "Hello from env",
                                        "APP_NOTIFICATION_MAX_RETRIES", "6",
                                        "APP_NOTIFICATION_HEADERS_TEAM", "env-team"))))
                .withPropertyValues("app.notification.welcome-message=Hello from test source")
                .run(context -> {
                    assertThat(context).hasNotFailed();
                    NotificationProperties properties = context.getBean(NotificationProperties.class);
                    assertThat(properties.welcomeMessage()).isEqualTo("Hello from test source");
                    assertThat(properties.maxRetries()).isEqualTo(6);
                    assertThat(properties.headers()).containsEntry("team", "env-team");
                });
    }

    @Test
    void failsStartupWhenValidationFails() {
        runner.withPropertyValues(
                        "app.notification.welcome-message=",
                        "app.notification.max-retries=20",
                        "app.notification.retry.backoff-ms=50")
                .run(context -> {
                    assertThat(context).hasFailed();
                    assertThat(context.getStartupFailure())
                            .hasRootCauseInstanceOf(BindValidationException.class)
                            .rootCause()
                            .hasMessageContaining("Binding validation errors on app.notification")
                            .hasMessageContaining("welcomeMessage")
                            .hasMessageContaining("maxRetries")
                            .hasMessageContaining("backoffMs");
                });
    }

    @Configuration(proxyBeanMethods = false)
    @EnableConfigurationProperties(NotificationProperties.class)
    static class PropertiesTestConfiguration {
    }
}
