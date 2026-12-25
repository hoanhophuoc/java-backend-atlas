package bible.security;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class AuthorizationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void listIsScopedToOneTenant() throws Exception {
        String alice = TestTokens.token("alice", "acme", List.of("USER"), "books.read");
        mockMvc.perform(get("/api/books").header("Authorization", TestTokens.bearer(alice)))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Effective Java")))
                .andExpect(content().string(containsString("Clean Code")))
                .andExpect(content().string(not(containsString("Data-Intensive"))));
    }

    @Test
    void crossTenantLookupReturns404InsteadOfLeakingExistence() throws Exception {
        String alice = TestTokens.token("alice", "acme", List.of("USER"), "books.read");
        mockMvc.perform(get("/api/books/b3").header("Authorization", TestTokens.bearer(alice)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.type").value("https://example.com/problems/book-not-found"))
                .andExpect(jsonPath("$.title").value("Book not found"));
    }

    @Test
    void sameTenantOtherUserCanReadButCannotEdit() throws Exception {
        String bob = TestTokens.token("bob", "acme", List.of("USER"), "books.read");
        mockMvc.perform(get("/api/books/b1").header("Authorization", TestTokens.bearer(bob)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Effective Java"));

        mockMvc.perform(put("/api/books/b1")
                        .header("Authorization", TestTokens.bearer(bob))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Hijacked\"}"))
                .andExpect(status().isForbidden());
    }

    @Test
    void ownerAndAdminCanEditOwnedBook() throws Exception {
        String alice = TestTokens.token("alice", "acme", List.of("USER"), "books.read");
        mockMvc.perform(put("/api/books/b1")
                        .header("Authorization", TestTokens.bearer(alice))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Effective Java 4e\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Effective Java 4e"));

        String admin = TestTokens.token("root", "acme", List.of("ADMIN"), "books.read");
        mockMvc.perform(put("/api/books/b1")
                        .header("Authorization", TestTokens.bearer(admin))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Effective Java\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Effective Java"));
    }

    @Test
    void methodSecurityRequiresAdminRoleForDelete() throws Exception {
        String alice = TestTokens.token("alice", "acme", List.of("USER"), "books.read");
        mockMvc.perform(delete("/api/books/b4").header("Authorization", TestTokens.bearer(alice)))
                .andExpect(status().isForbidden());

        String admin = TestTokens.token("root", "acme", List.of("ADMIN"), "books.read");
        mockMvc.perform(delete("/api/books/b4").header("Authorization", TestTokens.bearer(admin)))
                .andExpect(status().isNoContent());
        mockMvc.perform(get("/api/books/b4").header("Authorization", TestTokens.bearer(admin)))
                .andExpect(status().isNotFound());
    }

    @Test
    void exportEndpointRequiresScope() throws Exception {
        String withoutScope = TestTokens.token("alice", "acme", List.of("USER"), "books.read");
        mockMvc.perform(get("/api/export/books").header("Authorization", TestTokens.bearer(withoutScope)))
                .andExpect(status().isForbidden());

        String withScope = TestTokens.token("alice", "acme", List.of("USER"), "books.read books:export");
        mockMvc.perform(get("/api/export/books").header("Authorization", TestTokens.bearer(withScope)))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Effective Java")));
    }

    @Test
    void adminWebEndpointRequiresAdminRole() throws Exception {
        mockMvc.perform(get("/app/admin").with(user("alice").roles("USER")))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/app/admin").with(user("root").roles("ADMIN")))
                .andExpect(status().isOk());
    }
}
