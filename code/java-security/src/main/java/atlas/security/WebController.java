package atlas.security;

import java.util.Map;

import org.springframework.security.core.Authentication;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class WebController {

    @GetMapping("/public/info")
    Map<String, String> info() {
        return Map.of("service", "book-security-lab");
    }

    @GetMapping("/app/home")
    Map<String, String> home(Authentication authentication) {
        return Map.of("user", authentication.getName());
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/app/admin")
    Map<String, String> admin() {
        return Map.of("area", "admin");
    }

    @PostMapping("/app/notes")
    Map<String, String> note(@RequestParam String text) {
        return Map.of("note", text);
    }
}
