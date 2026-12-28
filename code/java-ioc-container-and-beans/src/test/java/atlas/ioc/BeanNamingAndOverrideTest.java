package atlas.ioc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.support.BeanDefinitionOverrideException;
import org.springframework.boot.WebApplicationType;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

class BeanNamingAndOverrideTest {

    @Configuration(proxyBeanMethods = false)
    static class NamingConfiguration {

        @Bean
        CharSequence defaultName() {
            return "default";
        }

        @Bean(name = "explicit")
        CharSequence custom() {
            return "custom";
        }
    }

    @Configuration(proxyBeanMethods = false)
    static class DuplicateConfigA {

        @Bean(name = "duplicate")
        String first() {
            return "first";
        }
    }

    @Configuration(proxyBeanMethods = false)
    static class DuplicateConfigB {

        @Bean(name = "duplicate")
        String second() {
            return "second";
        }
    }

    @Test
    void beanNamesComeFromMethodOrExplicitNameAndDecapitalizedClass() {
        try (AnnotationConfigApplicationContext ctx =
                new AnnotationConfigApplicationContext(NamingConfiguration.class)) {
            assertThat(ctx.containsBean("defaultName")).isTrue();
            assertThat(ctx.containsBean("custom")).isFalse();
            assertThat(ctx.getBean("explicit")).isEqualTo("custom");
        }
        try (AnnotationConfigApplicationContext ctx =
                new AnnotationConfigApplicationContext(InventoryService.class, URLMapping.class)) {
            assertThat(ctx.containsBean("inventoryService")).isTrue();
            assertThat(ctx.containsBean("URLMapping")).isTrue();
        }
    }

    @Test
    void frameworkContextThrowsWhenOverridingIsDisabled() {
        try (AnnotationConfigApplicationContext ctx = new AnnotationConfigApplicationContext()) {
            ctx.setAllowBeanDefinitionOverriding(false);
            ctx.register(DuplicateConfigA.class, DuplicateConfigB.class);
            assertThatThrownBy(ctx::refresh).isInstanceOf(BeanDefinitionOverrideException.class);
        }
    }

    @Test
    void bootDisablesBeanDefinitionOverridingByDefault() {
        assertThatThrownBy(() -> {
            try (ConfigurableApplicationContext ctx =
                    new SpringApplicationBuilder(DuplicateConfigA.class, DuplicateConfigB.class)
                            .web(WebApplicationType.NONE)
                            .logStartupInfo(false)
                            .properties("spring.main.banner-mode=off", "logging.level.root=OFF")
                            .run()) {
                // Context startup should fail before this block is reached.
            }
        }).isInstanceOf(BeanDefinitionOverrideException.class);
    }
}
