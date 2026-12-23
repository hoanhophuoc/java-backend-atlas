package bible.config;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;

class ProfileSelectionTest {

    private final ApplicationContextRunner runner = new ApplicationContextRunner()
            .withUserConfiguration(AuditConfiguration.class);

    @Test
    void defaultProfileSelectsConsoleAuditSink() {
        runner.run(context -> {
            assertThat(context).hasSingleBean(AuditSink.class);
            assertThat(context.getBean(AuditSink.class).name()).isEqualTo("console");
        });
    }

    @Test
    void devProfileSelectsConsoleAuditSink() {
        runner.withInitializer(context -> context.getEnvironment().setActiveProfiles("dev"))
                .run(context -> {
                    assertThat(context).hasSingleBean(AuditSink.class);
                    assertThat(context.getBean(AuditSink.class).name()).isEqualTo("console");
                });
    }

    @Test
    void prodProfileSelectsDurableAuditSink() {
        runner.withInitializer(context -> context.getEnvironment().setActiveProfiles("prod"))
                .run(context -> {
                    assertThat(context).hasSingleBean(AuditSink.class);
                    assertThat(context.getBean(AuditSink.class).name()).isEqualTo("durable");
                });
    }

    @Test
    void stagingProfileDisablesDurableAuditSink() {
        runner.withInitializer(context -> context.getEnvironment().setActiveProfiles("prod", "staging"))
                .run(context -> assertThat(context).doesNotHaveBean(AuditSink.class));
    }
}
