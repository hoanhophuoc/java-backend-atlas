package atlas.config;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class ConfigLabApplication {

    public static void main(String[] args) {
        SpringApplication.run(ConfigLabApplication.class, args);
    }
}
