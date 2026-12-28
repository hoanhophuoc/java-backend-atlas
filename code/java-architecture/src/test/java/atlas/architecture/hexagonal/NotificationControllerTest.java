package atlas.architecture.hexagonal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import atlas.architecture.hexagonal.adapter.in.web.NotificationController;
import atlas.architecture.hexagonal.adapter.out.memory.RecordingNotificationSender;
import atlas.architecture.hexagonal.application.SendNotificationUseCase;
import java.lang.reflect.Constructor;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

class NotificationControllerTest {

    private RecordingNotificationSender sender;
    private MockMvc mvc;

    @BeforeEach
    void setUp() throws Exception {
        sender = new RecordingNotificationSender();
        SendNotificationUseCase useCase = new SendNotificationUseCase(sender);
        NotificationController controller = new NotificationController(useCase);
        Object handler = exceptionHandler();
        mvc = MockMvcBuilders.standaloneSetup(controller)
                .setControllerAdvice(handler)
                .build();
    }

    @Test
    void validRequestReturns202AndSendsNotification() throws Exception {
        mvc.perform(post("/api/notifications")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"recipient":"reader@example.test","message":"Book is due"}
                                """))
                .andExpect(status().isAccepted())
                .andExpect(jsonPath("$.id").value("notification-1"))
                .andExpect(jsonPath("$.recipient").value("reader@example.test"))
                .andExpect(jsonPath("$.status").value("SENT"));

        assertThat(sender.sent()).hasSize(1);
        assertThat(sender.sent().getFirst().message()).isEqualTo("Book is due");
    }

    @Test
    void invalidRequestReturns400ProblemDetail() throws Exception {
        mvc.perform(post("/api/notifications")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"recipient":"invalid","message":"Book is due"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.title").value("Invalid notification request"))
                .andExpect(jsonPath("$.status").value(400));

        assertThat(sender.sent()).isEmpty();
    }

    private static Object exceptionHandler() throws Exception {
        Class<?> handlerType = Class.forName(
                "atlas.architecture.hexagonal.adapter.in.web.NotificationExceptionHandler");
        Constructor<?> constructor = handlerType.getDeclaredConstructor();
        constructor.setAccessible(true);
        return constructor.newInstance();
    }
}
