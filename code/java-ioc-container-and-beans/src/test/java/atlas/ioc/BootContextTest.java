package atlas.ioc;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import atlas.ioc.app.GreetingService;

@SpringBootTest(classes = IocDemoApplication.class)
class BootContextTest {

    @Autowired
    GreetingService greetingService;

    @Test
    void bootApplicationContextScansComponentsAndInjectsClock() {
        assertThat(greetingService.greet("IoC"))
                .isEqualTo("Hello, IoC (2026-12-22T00:00:00Z)");
    }
}
