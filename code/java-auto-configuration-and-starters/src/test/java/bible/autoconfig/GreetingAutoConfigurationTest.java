package bible.autoconfig;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.test.context.FilteredClassLoader;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import bible.autoconfig.api.GreetingBanner;
import bible.autoconfig.api.GreetingService;
import bible.autoconfig.autoconfigure.GreetingAutoConfiguration;

class GreetingAutoConfigurationTest {

    private final ApplicationContextRunner contextRunner = new ApplicationContextRunner()
            .withConfiguration(AutoConfigurations.of(GreetingAutoConfiguration.class));

    @Test
    void createsDefaultServiceAndBanner() {
        contextRunner.run((context) -> {
            assertThat(context).hasNotFailed();
            assertThat(context).hasSingleBean(GreetingService.class);
            assertThat(context.getBean(GreetingService.class).greet("Ada")).isEqualTo("Hello, Ada");
            assertThat(context).hasSingleBean(GreetingBanner.class);
        });
    }

    @Test
    void bindsMessageProperty() {
        contextRunner.withPropertyValues("bible.greeting.message=Hola").run((context) -> {
            assertThat(context.getBean(GreetingService.class).greet("Ada")).isEqualTo("Hola, Ada");
            assertThat(context.getBean(GreetingBanner.class).text()).isEqualTo("[Hola]");
        });
    }

    @Test
    void backsOffWhenUserDefinesGreetingService() {
        contextRunner.withUserConfiguration(UserGreetingConfiguration.class).run((context) -> {
            assertThat(context).hasSingleBean(GreetingService.class);
            assertThat(context.getBean(GreetingService.class).greet("Ada")).isEqualTo("Custom, Ada");
        });
    }

    @Test
    void disablesBannerWhenBooleanPropertyIsFalse() {
        contextRunner.withPropertyValues("bible.greeting.banner-enabled=false").run((context) -> {
            assertThat(context).hasSingleBean(GreetingService.class);
            assertThat(context).doesNotHaveBean(GreetingBanner.class);
        });
    }

    @Test
    void backsOffWhenGreetingServiceClassIsMissing() {
        contextRunner.withClassLoader(new FilteredClassLoader(GreetingService.class)).run((context) -> {
            assertThat(context).hasNotFailed();
            assertThat(context).doesNotHaveBean(GreetingService.class);
            assertThat(context).hasSingleBean(GreetingBanner.class);
        });
    }

    @Test
    void isDiscoveredThroughImportsFileWithEnableAutoConfiguration() {
        new ApplicationContextRunner()
                .withUserConfiguration(EnableAutoConfigurationConfiguration.class)
                .run((context) -> {
                    assertThat(context).hasNotFailed();
                    assertThat(context).hasSingleBean(GreetingService.class);
                    assertThat(context.getBean(GreetingService.class).greet("Ada"))
                            .isEqualTo("Hello, Ada");
                });
    }

    @Test
    void exclusionPropertyDisablesAutoConfiguration() {
        new ApplicationContextRunner()
                .withUserConfiguration(EnableAutoConfigurationConfiguration.class)
                .withPropertyValues(
                        "spring.autoconfigure.exclude="
                                + "bible.autoconfig.autoconfigure.GreetingAutoConfiguration")
                .run((context) -> {
                    assertThat(context).hasNotFailed();
                    assertThat(context).doesNotHaveBean(GreetingService.class);
                    assertThat(context).doesNotHaveBean(GreetingBanner.class);
                });
    }

    @Test
    void annotationExclusionDisablesAutoConfiguration() {
        new ApplicationContextRunner()
                .withUserConfiguration(ExcludingConfiguration.class)
                .run((context) -> {
                    assertThat(context).hasNotFailed();
                    assertThat(context).doesNotHaveBean(GreetingService.class);
                    assertThat(context).doesNotHaveBean(GreetingBanner.class);
                });
    }

    @Test
    void importsAndAutoconfigureMetadataResourcesAreGenerated() throws IOException {
        assertThat(resource("META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports"))
                .contains("bible.autoconfig.autoconfigure.GreetingAutoConfiguration");
        assertThat(resource("META-INF/spring-autoconfigure-metadata.properties"))
                .contains("bible.autoconfig.autoconfigure.GreetingAutoConfiguration");
    }

    private static String resource(String name) throws IOException {
        try (InputStream stream = GreetingAutoConfigurationTest.class.getClassLoader()
                .getResourceAsStream(name)) {
            assertThat(stream).as("classpath resource %s", name).isNotNull();
            return new String(stream.readAllBytes(), StandardCharsets.UTF_8);
        }
    }

    @Configuration(proxyBeanMethods = false)
    static class UserGreetingConfiguration {

        @Bean
        GreetingService userGreetingService() {
            return new GreetingService("Custom");
        }
    }

    @EnableAutoConfiguration
    static class EnableAutoConfigurationConfiguration {
    }

    @EnableAutoConfiguration(exclude = GreetingAutoConfiguration.class)
    static class ExcludingConfiguration {
    }
}
