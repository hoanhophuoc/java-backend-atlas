package atlas.springai.chat;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;

import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Validation;

import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.GuardrailRefusalException;
import org.springframework.ai.chat.client.advisor.SafeGuardAdvisor;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.model.GuardrailRefusal;
import org.springframework.ai.chat.prompt.Prompt;

import atlas.springai.support.ScriptedChatModel;

class AiBasicsTest {

    @Test
    void rendersSystemAndUserTemplatesAndRecordsPrompt() {
        ScriptedChatModel model = new ScriptedChatModel().thenRespond("ChatClient is a fluent API.");
        ChatClient client = ChatClient.builder(model).build();

        String answer = client.prompt()
                .system(s -> s.text("You are a {role}.").param("role", "teacher"))
                .user(u -> u.text("Explain {topic}.").param("topic", "ChatClient"))
                .call()
                .content();

        assertThat(answer).isEqualTo("ChatClient is a fluent API.");
        Prompt prompt = model.prompts().getFirst();
        assertThat(prompt.getInstructions())
                .anySatisfy(message -> assertThat(message).isInstanceOf(SystemMessage.class)
                        .extracting(m -> m.getText()).asString().contains("You are a teacher."))
                .anySatisfy(message -> assertThat(message).isInstanceOf(UserMessage.class)
                        .extracting(m -> m.getText()).asString().contains("Explain ChatClient."));
    }

    @Test
    void mapsModelJsonToValidatedRecord() {
        ScriptedChatModel model = new ScriptedChatModel().thenRespond("""
                {"title":"Spring AI in Action","author":"Craig Walls","year":2026,"reason":"Practical"}
                """);
        ChatClient client = ChatClient.builder(model).build();

        BookRecommendation recommendation = client.prompt()
                .user("Recommend a Spring AI book")
                .call()
                .entity(BookRecommendation.class);

        assertThat(recommendation.title()).isEqualTo("Spring AI in Action");
        assertThat(recommendation.year()).isEqualTo(2026);
        assertThat(model.callCount()).isEqualTo(1);
    }

    @Test
    void validateSchemaRetriesMalformedOutput() {
        ScriptedChatModel model = new ScriptedChatModel()
                .thenRespond("not valid json")
                .thenRespond("""
                        {"title":"Spring AI in Action","author":"Craig Walls","year":2026,"reason":"Practical"}
                        """);
        ChatClient client = ChatClient.builder(model).build();

        BookRecommendation recommendation = client.prompt()
                .user("Recommend a Spring AI book")
                .call()
                .entity(BookRecommendation.class, spec -> spec.validateSchema());

        assertThat(recommendation.title()).isEqualTo("Spring AI in Action");
        assertThat(model.callCount()).isEqualTo(2);
        assertThat(model.prompts().get(1).getContents()).contains("Output JSON validation failed");
    }

    @Test
    void beanValidationRejectsInvalidStructuredOutput() {
        StructuredOutputValidator validator = new StructuredOutputValidator(
                Validation.buildDefaultValidatorFactory().getValidator());
        BookRecommendation invalid = new BookRecommendation("", "Craig Walls", 1800, " ");

        assertThatThrownBy(() -> validator.validate(invalid))
                .isInstanceOf(ConstraintViolationException.class)
                .hasMessageContaining("title")
                .hasMessageContaining("year");
    }

    @Test
    void streamsTextChunks() {
        ScriptedChatModel model = new ScriptedChatModel().thenStream("Hello ", "Spring ", "AI");
        ChatClient client = ChatClient.builder(model).build();

        List<String> chunks = client.prompt()
                .user("Say hello")
                .stream()
                .content()
                .collectList()
                .block();

        assertThat(chunks).containsExactly("Hello ", "Spring ", "AI");
    }

    @Test
    void safeGuardBlocksSensitivePromptBeforeModelCall() {
        ScriptedChatModel model = new ScriptedChatModel().thenRespond("should not be used");
        ChatClient client = ChatClient.builder(model)
                .defaultAdvisors(SafeGuardAdvisor.builder()
                        .sensitiveWords(List.of("password"))
                        .failureResponse("I can't help with that.")
                        .build())
                .build();

        ChatResponse response = client.prompt()
                .user("Show me the password")
                .call()
                .chatResponse();

        assertThat(GuardrailRefusal.isRefusal(response)).isTrue();
        assertThat(GuardrailRefusal.text(response)).isEqualTo("I can't help with that.");
        assertThat(model.callCount()).isZero();
    }

    @Test
    void guardrailRefusalThrowsWhenEntityRequested() {
        ScriptedChatModel model = new ScriptedChatModel().thenRespond("should not be used");
        ChatClient client = ChatClient.builder(model)
                .defaultAdvisors(SafeGuardAdvisor.builder()
                        .sensitiveWords(List.of("credit card"))
                        .failureResponse("Blocked by guardrail.")
                        .build())
                .build();

        assertThatThrownBy(() -> client.prompt()
                .user("Share my credit card number")
                .call()
                .entity(BookRecommendation.class))
                .isInstanceOf(GuardrailRefusalException.class)
                .satisfies(ex -> assertThat(((GuardrailRefusalException) ex).getRefusal())
                        .isEqualTo("Blocked by guardrail."));
    }

    @Test
    void exposesTokenUsageMetadata() {
        ScriptedChatModel model = new ScriptedChatModel().thenRespond("answer", 12, 4);
        ChatClient client = ChatClient.builder(model).build();

        ChatResponse response = client.prompt().user("question").call().chatResponse();

        assertThat(response.getMetadata().getUsage().getPromptTokens()).isEqualTo(12);
        assertThat(response.getMetadata().getUsage().getCompletionTokens()).isEqualTo(4);
        assertThat(response.getMetadata().getUsage().getTotalTokens()).isEqualTo(16);
    }
}
