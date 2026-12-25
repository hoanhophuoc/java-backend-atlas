package bible.security;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.net.URI;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class OwaspChecklistTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UrlSafetyValidator urlValidator;

    @Autowired
    private SqlBookRepository sqlBooks;

    @Test
    void apiResponsesHaveSecureDefaultHeaders() throws Exception {
        mockMvc.perform(get("/api/public/ping"))
                .andExpect(status().isOk())
                .andExpect(header().string("X-Content-Type-Options", "nosniff"))
                .andExpect(header().string("X-Frame-Options", "DENY"))
                .andExpect(header().string("Cache-Control", containsString("no-store")))
                .andExpect(header().string("Pragma", "no-cache"))
                .andExpect(header().string("X-XSS-Protection", "0"));
    }

    @Test
    void browserResponsesAddCspAndReferrerPolicy() throws Exception {
        mockMvc.perform(get("/public/info"))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Security-Policy", "default-src 'self'"))
                .andExpect(header().string("Referrer-Policy", "same-origin"));
    }

    @Test
    void corsAllowsOnlyConfiguredOrigin() throws Exception {
        mockMvc.perform(options("/api/books")
                        .header("Origin", "https://app.example.com")
                        .header("Access-Control-Request-Method", "GET"))
                .andExpect(status().isOk())
                .andExpect(header().string("Access-Control-Allow-Origin", "https://app.example.com"));

        mockMvc.perform(options("/api/books")
                        .header("Origin", "https://evil.example.com")
                        .header("Access-Control-Request-Method", "GET"))
                .andExpect(status().isForbidden());
    }

    @Test
    void ssrfValidatorAllowsOnlyHttpsAllowlistedHosts() {
        assertThat(urlValidator.validate("https://api.example.com/v1/books"))
                .isEqualTo(URI.create("https://api.example.com/v1/books"));
        assertThatThrownBy(() -> urlValidator.validate("http://api.example.com/v1/books"))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> urlValidator.validate("https://169.254.169.254/latest/meta-data"))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> urlValidator.validate("https://api.example.com.evil.test/v1"))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> urlValidator.validate("https://user@api.example.com/v1"))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> urlValidator.validate("file:///etc/passwd"))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void parameterizedQueryDoesNotExecuteInjectedSql() {
        assertThat(sqlBooks.findByTitle("Clean Code")).containsExactly("Clean Code");
        assertThat(sqlBooks.findByTitle("' OR '1'='1")).isEmpty();
        assertThat(sqlBooks.findByTitle("Clean Code'; drop table security_books;--")).isEmpty();
        assertThat(sqlBooks.findByTitle("Effective Java")).containsExactly("Effective Java");
    }

    @Test
    void validationErrorsAreSafeProblemDetails() throws Exception {
        String token = TestTokens.token("alice", "acme", List.of("USER"), "books.read");
        mockMvc.perform(post("/api/books")
                        .header("Authorization", TestTokens.bearer(token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith("application/problem+json"))
                .andExpect(jsonPath("$.type").value("https://example.com/problems/validation-failed"))
                .andExpect(jsonPath("$.errors[0].field").value("title"));
    }

    @Test
    void genericErrorHidesInternalMessageAndUnusedActuatorEndpointsAreNotExposed() throws Exception {
        mockMvc.perform(get("/api/public/boom"))
                .andExpect(status().isInternalServerError())
                .andExpect(content().contentTypeCompatibleWith("application/problem+json"))
                .andExpect(jsonPath("$.type").value("https://example.com/problems/internal-error"))
                .andExpect(content().string(not(containsString("secret internal detail"))));

        mockMvc.perform(get("/actuator/health"))
                .andExpect(status().isOk());
        String token = TestTokens.token("alice", "acme", List.of("USER"), "books.read");
        mockMvc.perform(get("/actuator/env").header("Authorization", TestTokens.bearer(token)))
                .andExpect(status().isNotFound());
    }
}
