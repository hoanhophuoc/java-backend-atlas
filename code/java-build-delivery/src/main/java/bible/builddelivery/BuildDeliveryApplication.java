package bible.builddelivery;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ImportRuntimeHints;

@SpringBootApplication
@ImportRuntimeHints(DeliveryRuntimeHints.class)
public class BuildDeliveryApplication {

    public static void main(String[] args) {
        SpringApplication.run(BuildDeliveryApplication.class, args);
    }
}
