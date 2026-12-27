package bible.springai.chat;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.ChatClientResponse;
import org.springframework.ai.chat.client.GuardrailRefusalException;
import org.springframework.ai.chat.client.ResponseEntity;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.model.GuardrailRefusal;
import org.springframework.ai.chat.metadata.Usage;
import org.springframework.ai.session.advisor.SessionAdvisors;

import java.util.Map;
import java.util.UUID;

import bible.springai.eval.AiUsageLedger;

import reactor.core.publisher.Flux;

public class AiChatService {

    private final ChatClient chatClient;
    private final AiUsageLedger usageLedger;
    private final StructuredOutputValidator outputValidator;

    public AiChatService(ChatClient chatClient, AiUsageLedger usageLedger,
            StructuredOutputValidator outputValidator) {
        this.chatClient = chatClient;
        this.usageLedger = usageLedger;
        this.outputValidator = outputValidator;
    }

    public String chat(String tenantId, String sessionId, String message) {
        ChatResponse response = chatClient.prompt()
                .advisors(SessionAdvisors.session(sessionId))
                .user(message)
                .call()
                .chatResponse();
        recordUsage(tenantId, "chat", response);
        return response.getResult().getOutput().getText();
    }

    public BookRecommendation structured(String tenantId, String message) {
        ResponseEntity<ChatResponse, BookRecommendation> result = chatClient.prompt()
                .advisors(SessionAdvisors.session("structured-" + UUID.randomUUID()))
                .user(message)
                .call()
                .responseEntity(BookRecommendation.class, spec -> spec.validateSchema());
        recordUsage(tenantId, "structured", result.response());
        if (GuardrailRefusal.isRefusal(result.response())) {
            throw new GuardrailRefusalException(new ChatClientResponse(result.response(), Map.of()));
        }
        return outputValidator.validate(result.entity());
    }

    public Flux<String> stream(String sessionId, String message) {
        return chatClient.prompt()
                .advisors(SessionAdvisors.session(sessionId))
                .user(message)
                .stream()
                .content();
    }

    private void recordUsage(String tenantId, String feature, ChatResponse response) {
        if (response == null || response.getMetadata() == null) {
            return;
        }
        Usage usage = response.getMetadata().getUsage();
        String model = response.getMetadata().getModel();
        usageLedger.record(tenantId, feature, model, usage);
    }
}
