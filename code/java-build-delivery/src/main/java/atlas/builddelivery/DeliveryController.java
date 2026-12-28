package atlas.builddelivery;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/delivery")
public class DeliveryController {

    private final String version;

    public DeliveryController(@Value("${delivery.version:0.1.0}") String version) {
        this.version = version;
    }

    @GetMapping("/status")
    public DeliveryStatus status() {
        return new DeliveryStatus("catalog-api", version, "ready");
    }
}
