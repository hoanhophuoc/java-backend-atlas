package bible.security;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

@SpringBootTest
@AutoConfigureMockMvc
class SecurityArchitectureTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void publicEndpointIsOpenAndProtectedEndpointRequiresJwt() throws Exception {
        mockMvc.perform(get("/api/public/ping"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("\"status\":\"ok\"")));
        mockMvc.perform(get("/api/books"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void validJwtCanReadBooksButUserCannotCallAdminEndpoint() throws Exception {
        String token = TestTokens.token("alice", "acme", List.of("USER"), "books.read");
        mockMvc.perform(get("/api/books").header("Authorization", TestTokens.bearer(token)))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Effective Java")));
        mockMvc.perform(post("/api/admin/reports")
                        .header("Authorization", TestTokens.bearer(token)))
                .andExpect(status().isForbidden());

        String admin = TestTokens.token("root", "acme", List.of("ADMIN"), "books.read");
        mockMvc.perform(get("/api/admin/reports").header("Authorization", TestTokens.bearer(admin)))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("monthly")));
    }

    @Test
    void browserChainUsesFormLoginSessionAndCsrf() throws Exception {
        mockMvc.perform(get("/app/home"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));

        MvcResult login = mockMvc.perform(post("/login")
                        .param("username", "alice")
                        .param("password", "password")
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andReturn();
        MockHttpSession session = (MockHttpSession) login.getRequest().getSession(false);
        assertThat(session).isNotNull();

        mockMvc.perform(get("/app/home").session(session))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("\"user\":\"alice\"")));
    }

    @Test
    void csrfRejectsUnsafeBrowserRequestWithoutTokenAndAcceptsWithToken() throws Exception {
        mockMvc.perform(post("/app/notes")
                        .param("text", "hello")
                        .with(user("alice").roles("USER")))
                .andExpect(status().isForbidden());

        mockMvc.perform(post("/app/notes")
                        .param("text", "hello")
                        .with(user("alice").roles("USER"))
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("\"note\":\"hello\"")));
    }

    @Test
    void unmappedPathIsDeniedForAuthenticatedBrowserUser() throws Exception {
        mockMvc.perform(get("/internal/unmapped")
                        .with(user("alice").roles("USER")))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "admin", roles = "ADMIN")
    void methodSecurityProtectsAdminWebEndpoint() throws Exception {
        mockMvc.perform(get("/app/admin"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("\"area\":\"admin\"")));
    }
}
