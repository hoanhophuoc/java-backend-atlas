package atlas.springai.support;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Deque;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Supplier;

import org.springframework.ai.chat.messages.AssistantMessage;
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

public class ScriptedChatModel implements ChatModel {

    private final Deque<Supplier<ChatResponse>> responses = new ArrayDeque<>();
    private final Deque<Supplier<Flux<ChatResponse>>> streamResponses = new ArrayDeque<>();
    private final List<Prompt> prompts = new CopyOnWriteArrayList<>();
    private final AtomicInteger calls = new AtomicInteger();
    private final AtomicBoolean cancelled = new AtomicBoolean();

    public ScriptedChatModel thenRespond(String text) {
        return thenRespond(text, 5, 3);
    }

    public ScriptedChatModel thenRespond(String text, int promptTokens, int completionTokens) {
        responses.add(() -> new ChatResponse(
                List.of(new Generation(new AssistantMessage(text),
                        ChatGenerationMetadata.builder().finishReason("STOP").build())),
                metadata(promptTokens, completionTokens)));
        return this;
    }

    public ScriptedChatModel thenToolCall(String id, String name, String arguments) {
        return thenToolCall(id, name, arguments, 6, 2);
    }

    public ScriptedChatModel thenToolCall(String id, String name, String arguments,
            int promptTokens, int completionTokens) {
        responses.add(() -> new ChatResponse(
                List.of(new Generation(AssistantMessage.builder()
                        .content("")
                        .toolCalls(List.of(new AssistantMessage.ToolCall(id, "function", name, arguments)))
                        .build(),
                        ChatGenerationMetadata.builder().finishReason("TOOL_CALL").build())),
                metadata(promptTokens, completionTokens)));
        return this;
    }

    public ScriptedChatModel thenThrow(RuntimeException failure) {
        responses.add(() -> {
            throw failure;
        });
        return this;
    }

    public ScriptedChatModel thenStream(String... chunks) {
        streamResponses.add(() -> Flux.fromIterable(Arrays.stream(chunks)
                .map(chunk -> new ChatResponse(
                        List.of(new Generation(new AssistantMessage(chunk),
                                ChatGenerationMetadata.builder().finishReason("STOP").build())),
                        metadata(5, 2)))
                .toList()).doOnCancel(() -> cancelled.set(true)));
        return this;
    }

    @Override
    public ChatResponse call(Prompt prompt) {
        prompts.add(prompt);
        calls.incrementAndGet();
        if (responses.isEmpty()) {
            throw new IllegalStateException("No scripted response for prompt: " + prompt.getContents());
        }
        return responses.removeFirst().get();
    }

    @Override
    public Flux<ChatResponse> stream(Prompt prompt) {
        prompts.add(prompt);
        calls.incrementAndGet();
        if (!streamResponses.isEmpty()) {
            return streamResponses.removeFirst().get();
        }
        if (!responses.isEmpty()) {
            ChatResponse response = responses.removeFirst().get();
            String text = response.getResult().getOutput().getText();
            List<ChatResponse> chunks = new ArrayList<>();
            for (String word : text.split("(?<=\\s)")) {
                chunks.add(new ChatResponse(
                        List.of(new Generation(new AssistantMessage(word))),
                        metadata(5, 1)));
            }
            return Flux.fromIterable(chunks).doOnCancel(() -> cancelled.set(true));
        }
        return Flux.error(new IllegalStateException("No scripted stream response"));
    }

    @Override
    public ChatOptions getOptions() {
        return ToolCallingChatOptions.builder().model("scripted").temperature(0.0).build();
    }

    private ChatResponseMetadata metadata(int promptTokens, int completionTokens) {
        return ChatResponseMetadata.builder()
                .id("scripted-" + calls.get())
                .model("scripted")
                .usage(new DefaultUsage(promptTokens, completionTokens))
                .build();
    }

    public List<Prompt> prompts() {
        return List.copyOf(prompts);
    }

    public int callCount() {
        return calls.get();
    }

    public boolean cancelled() {
        return cancelled.get();
    }
}
