package bible.autoconfig.demo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ConfigurableApplicationContext;

import bible.autoconfig.api.GreetingService;

@SpringBootApplication
public class AutoConfigurationDemoApplication {

    public static void main(String[] args) {
        try (ConfigurableApplicationContext context =
                SpringApplication.run(AutoConfigurationDemoApplication.class, args)) {
            System.out.println(context.getBean(GreetingService.class).greet("Spring"));
        }
    }
}
