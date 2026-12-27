package bible.springai.web;

import java.util.UUID;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;

import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import bible.springai.chat.AiChatService;
import bible.springai.chat.BookRecommendation;

import reactor.core.publisher.Flux;

@RestController
@RequestMapping("/api/ai")
public class AiController {

    private final AiChatService aiChatService;

    public AiController(AiChatService aiChatService) {
        this.aiChatService = aiChatService;
    }

    public record ChatRequest(@NotBlank String message, String sessionId, String tenantId) {
    }

    public record ChatReply(String answer, String sessionId) {
    }

    public record StructuredRequest(@NotBlank String message) {
    }

    @PostMapping("/chat")
    public ChatReply chat(@Valid @RequestBody ChatRequest request) {
        String sessionId = request.sessionId() == null || request.sessionId().isBlank()
                ? UUID.randomUUID().toString()
                : request.sessionId();
        String tenantId = request.tenantId() == null || request.tenantId().isBlank()
                ? "acme"
                : request.tenantId();
        return new ChatReply(aiChatService.chat(tenantId, sessionId, request.message()), sessionId);
    }

    @PostMapping("/structured")
    public BookRecommendation structured(@Valid @RequestBody StructuredRequest request) {
        return aiChatService.structured("acme", request.message());
    }

    @GetMapping(value = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<String> stream(@RequestParam String message,
            @RequestParam(required = false) String sessionId) {
        String id = sessionId == null || sessionId.isBlank() ? UUID.randomUUID().toString() : sessionId;
        return aiChatService.stream(id, message);
    }
}
