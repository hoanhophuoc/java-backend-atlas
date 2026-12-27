package bible.springai.chat;

import java.util.Objects;
import java.util.function.Predicate;

import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.ChatOptions;
import org.springframework.ai.chat.prompt.Prompt;

import reactor.core.publisher.Flux;

/**
 * Decorates a primary chat model with a fallback model for availability failures.
 */
public class ResilientChatModel implements ChatModel {

    private final ChatModel primary;
    private final ChatModel fallback;
    private final Predicate<RuntimeException> fallbackWhen;

    public ResilientChatModel(ChatModel primary, ChatModel fallback,
            Predicate<RuntimeException> fallbackWhen) {
        this.primary = Objects.requireNonNull(primary, "primary");
        this.fallback = Objects.requireNonNull(fallback, "fallback");
        this.fallbackWhen = Objects.requireNonNull(fallbackWhen, "fallbackWhen");
    }

    @Override
    public ChatResponse call(Prompt prompt) {
        try {
            return primary.call(prompt);
        }
        catch (RuntimeException ex) {
            if (fallbackWhen.test(ex)) {
                return fallback.call(prompt);
            }
            throw ex;
        }
    }

    @Override
    public Flux<ChatResponse> stream(Prompt prompt) {
        return Flux.defer(() -> primary.stream(prompt))
                .onErrorResume(RuntimeException.class, ex -> fallbackWhen.test(ex)
                        ? fallback.stream(prompt)
                        : Flux.error(ex));
    }

    @Override
    public ChatOptions getOptions() {
        return primary.getOptions();
    }

    public enum TaskKind {
        CLASSIFY, SYNTHESIZE
    }

    /**
     * Simple task-aware router: cheap model for classification, stronger model for synthesis.
     */
    public static class ModelRouter {

        private final ChatModel cheapModel;
        private final ChatModel strongModel;

        public ModelRouter(ChatModel cheapModel, ChatModel strongModel) {
            this.cheapModel = cheapModel;
            this.strongModel = strongModel;
        }

        public ChatModel forTask(TaskKind kind) {
            return switch (kind) {
                case CLASSIFY -> cheapModel;
                case SYNTHESIZE -> strongModel;
            };
        }
    }
}
