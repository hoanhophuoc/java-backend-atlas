package atlas.ioc;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.BeanRegistrar;
import org.springframework.beans.factory.BeanRegistry;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.core.env.Environment;
import org.springframework.core.env.MapPropertySource;

class BeanRegistrarTest {

    static class GreetingRegistrar implements BeanRegistrar {

        @Override
        public void register(BeanRegistry registry, Environment env) {
            if (!registry.containsBean("registeredGreeting")) {
                registry.registerBean("registeredGreeting", String.class, spec -> spec
                        .description("Registered programmatically")
                        .supplier(context -> "registered:" + env.getProperty("atlas.ioc.tag", "default")));
            }
            registry.registerBean("counter", AtomicInteger.class, spec -> spec
                    .prototype()
                    .description("New counter per lookup")
                    .supplier(context -> new AtomicInteger()));
        }
    }

    @Configuration(proxyBeanMethods = false)
    @Import(GreetingRegistrar.class)
    static class RegistrarConfiguration {
    }

    @Test
    void beanRegistrarRegistersConditionalAndPrototypeBeans() {
        try (AnnotationConfigApplicationContext ctx = new AnnotationConfigApplicationContext()) {
            Map<String, Object> properties = new HashMap<>();
            properties.put("atlas.ioc.tag", "verified");
            ctx.getEnvironment().getPropertySources()
                    .addFirst(new MapPropertySource("test", properties));
            ctx.register(RegistrarConfiguration.class);
            ctx.refresh();
            assertThat(ctx.getBean("registeredGreeting")).isEqualTo("registered:verified");
            assertThat(ctx.getBean("counter", AtomicInteger.class))
                    .isNotSameAs(ctx.getBean("counter", AtomicInteger.class));
        }
    }
}
