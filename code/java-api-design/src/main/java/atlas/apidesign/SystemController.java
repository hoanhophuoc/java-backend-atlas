package atlas.apidesign;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class SystemController {

    @GetMapping(value = "/api/system/boom", version = "1.1")
    String boom() {
        throw new IllegalStateException("secret internal detail");
    }
}
