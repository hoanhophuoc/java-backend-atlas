package atlas.springai.support;

import java.util.ArrayList;
import java.util.List;

import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.metadata.ChatGenerationMetadata;
import org.springframework.ai.chat.metadata.ChatResponseMetadata;
import org.springframework.ai.chat.metadata.DefaultUsage;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.model.Generation;
import org.springframework.ai.chat.prompt.ChatOptions;
import org.springframework.ai.model.tool.ToolCallingChatOptions;
import org.springframework.ai.chat.prompt.Prompt;

import reactor.core.publisher.Flux;

/**
 * Offline, deterministic chat model used by the sample application.
 * It is not a provider adapter: it makes the lab runnable without API keys and
 * keeps the application free of network calls in tests.
 */
public class LocalChatModel implements ChatModel {

    @Override
    public ChatResponse call(Prompt prompt) {
        String text = answer(prompt);
        return response(text, estimateTokens(prompt.getContents()), estimateTokens(text), "STOP");
    }

    @Override
    public Flux<ChatResponse> stream(Prompt prompt) {
        String text = answer(prompt);
        String[] words = text.split("(?<=\\s)");
        List<ChatResponse> chunks = new ArrayList<>();
        StringBuilder emitted = new StringBuilder();
        for (int i = 0; i < words.length; i++) {
            String chunk = words[i];
            emitted.append(chunk);
            String finishReason = i == words.length - 1 ? "STOP" : "";
            ChatResponse response = response(chunk, estimateTokens(prompt.getContents()),
                    estimateTokens(chunk), finishReason);
            chunks.add(response);
        }
        if (chunks.isEmpty()) {
            chunks.add(response("", estimateTokens(prompt.getContents()), 0, "STOP"));
        }
        return Flux.fromIterable(chunks);
    }

    @Override
    public ChatOptions getOptions() {
        return ToolCallingChatOptions.builder().model("local-balanced").temperature(0.2).maxTokens(600).build();
    }

    private String answer(Prompt prompt) {
        String contents = prompt.getContents();
        String lower = contents.toLowerCase();
        if ((contents.contains("BookRecommendation") && contents.contains("title") && contents.contains("author"))
                || (lower.contains("recommend") && lower.contains("book"))) {
            return """
                    {"title":"Spring AI in Action","author":"Craig Walls","year":2026,"reason":"Covers ChatClient, RAG, tools, and evaluation with Spring Boot."}
                    """.strip();
        }
        Message last = prompt.getLastUserOrToolResponseMessage();
        String input = last == null ? contents : last.getText();
        return "Offline assistant answer for: " + input.strip();
    }

    private ChatResponse response(String text, int promptTokens, int completionTokens, String finishReason) {
        ChatResponseMetadata metadata = ChatResponseMetadata.builder()
                .id("local-" + Math.abs(text.hashCode()))
                .model("local-balanced")
                .usage(new DefaultUsage(promptTokens, completionTokens))
                .build();
        ChatGenerationMetadata generationMetadata = ChatGenerationMetadata.builder()
                .finishReason(finishReason)
                .build();
        return new ChatResponse(List.of(new Generation(new AssistantMessage(text), generationMetadata)), metadata);
    }

    private int estimateTokens(String text) {
        if (text == null || text.isBlank()) {
            return 0;
        }
        return Math.max(1, text.split("\\s+").length);
    }
}
