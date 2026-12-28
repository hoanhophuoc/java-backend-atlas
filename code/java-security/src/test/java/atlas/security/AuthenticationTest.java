package atlas.security;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

@SpringBootTest
@AutoConfigureMockMvc
class AuthenticationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void validJwtMapsRolesAndScopes() throws Exception {
        String token = TestTokens.token("alice", "acme", List.of("USER"), "books.read");
        mockMvc.perform(get("/api/tenant/me").header("Authorization", TestTokens.bearer(token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.subject").value("alice"))
                .andExpect(jsonPath("$.tenant").value("acme"))
                .andExpect(content().string(containsString("ROLE_USER")))
                .andExpect(content().string(containsString("SCOPE_books.read")));
    }

    @Test
    void expiredTokenIsRejected() throws Exception {
        String token = TestTokens.expiredToken("alice", "acme");
        mockMvc.perform(get("/api/books").header("Authorization", TestTokens.bearer(token)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void wrongIssuerAndAudienceAreRejected() throws Exception {
        String wrongIssuer = TestTokens.wrongIssuerToken("alice", "acme");
        mockMvc.perform(get("/api/books").header("Authorization", TestTokens.bearer(wrongIssuer)))
                .andExpect(status().isUnauthorized());

        String wrongAudience = TestTokens.wrongAudienceToken("alice", "acme");
        mockMvc.perform(get("/api/books").header("Authorization", TestTokens.bearer(wrongAudience)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void tokenWithWrongSignatureIsRejected() throws Exception {
        String wrongKey = TestTokens.wrongKeyToken("alice", "acme");
        mockMvc.perform(get("/api/books").header("Authorization", TestTokens.bearer(wrongKey)))
                .andExpect(status().isUnauthorized());

        String valid = TestTokens.token("alice", "acme", List.of("USER"), "books.read");
        String tampered = valid.substring(0, valid.length() - 2) + "xx";
        mockMvc.perform(get("/api/books").header("Authorization", TestTokens.bearer(tampered)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void formLoginFailureRedirectsToLoginError() throws Exception {
        mockMvc.perform(post("/login")
                        .param("username", "alice")
                        .param("password", "wrong-password")
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?error"));
    }

    @Test
    void successfulFormLoginCreatesSessionAndLogoutInvalidatesIt() throws Exception {
        MvcResult login = mockMvc.perform(post("/login")
                        .param("username", "admin")
                        .param("password", "password")
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andReturn();
        MockHttpSession session = (MockHttpSession) login.getRequest().getSession(false);
        assertThat(session).isNotNull();

        mockMvc.perform(get("/app/admin").session(session))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("\"area\":\"admin\"")));

        mockMvc.perform(post("/logout").session(session).with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/public/info"));

        mockMvc.perform(get("/app/home").session(new MockHttpSession()))
                .andExpect(status().is3xxRedirection());
    }

    @Test
    void statelessApiDoesNotCreateHttpSession() throws Exception {
        String token = TestTokens.token("alice", "acme", List.of("USER"), "books.read");
        MvcResult result = mockMvc.perform(get("/api/books")
                        .header("Authorization", TestTokens.bearer(token)))
                .andExpect(status().isOk())
                .andReturn();
        assertThat(result.getRequest().getSession(false)).isNull();
    }

    @Test
    void missingTokenReturns401AndInsufficientRoleReturns403() throws Exception {
        mockMvc.perform(get("/api/tenant/me"))
                .andExpect(status().isUnauthorized());
        String token = TestTokens.token("alice", "acme", List.of("USER"), "books.read");
        mockMvc.perform(get("/api/admin/reports").header("Authorization", TestTokens.bearer(token)))
                .andExpect(status().isForbidden());
    }
}
