package bible.springboot;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

class GreetingControllerTest {

    @Test
    void helloEndpointReturnsJson() throws Exception {
        MockMvc mvc = MockMvcBuilders.standaloneSetup(new GreetingController()).build();
        mvc.perform(get("/api/hello/Backend"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Hello, Backend"))
                .andExpect(jsonPath("$.framework").value("Spring Boot 4.2.0"));
    }
}
