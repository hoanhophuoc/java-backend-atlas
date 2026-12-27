package bible.springai.rag;

import java.util.List;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.api.Advisor;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.document.Document;
import org.springframework.ai.rag.advisor.RetrievalAugmentationAdvisor;
import org.springframework.ai.rag.generation.augmentation.ContextualQueryAugmenter;
import org.springframework.ai.rag.retrieval.search.VectorStoreDocumentRetriever;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.ai.vectorstore.filter.FilterExpressionBuilder;

public class RagService {

    private final ChatClient chatClient;
    private final VectorStore vectorStore;
    private final PromptInjectionFilter injectionFilter;

    public RagService(ChatClient chatClient, VectorStore vectorStore) {
        this(chatClient, vectorStore, new PromptInjectionFilter());
    }

    public RagService(ChatClient chatClient, VectorStore vectorStore, PromptInjectionFilter injectionFilter) {
        this.chatClient = chatClient;
        this.vectorStore = vectorStore;
        this.injectionFilter = injectionFilter;
    }

    public RagAnswer answer(String question, String tenantId) {
        VectorStoreDocumentRetriever retriever = VectorStoreDocumentRetriever.builder()
                .vectorStore(vectorStore)
                .similarityThreshold(0.0)
                .topK(3)
                .filterExpression(new FilterExpressionBuilder().eq("tenant", tenantId).build())
                .build();
        Advisor ragAdvisor = RetrievalAugmentationAdvisor.builder()
                .documentRetriever(retriever)
                .documentPostProcessors(injectionFilter)
                .queryAugmenter(ContextualQueryAugmenter.builder().allowEmptyContext(false).build())
                .build();
        ChatResponse response = chatClient.prompt()
                .user(question)
                .advisors(ragAdvisor)
                .call()
                .chatResponse();
        List<Document> documents = response.getMetadata().get(RetrievalAugmentationAdvisor.DOCUMENT_CONTEXT);
        if (documents == null) {
            documents = List.of();
        }
        String answer = response.getResult().getOutput().getText();
        List<String> sources = documents.stream()
                .map(document -> String.valueOf(document.getMetadata().getOrDefault("source", document.getId())))
                .distinct()
                .toList();
        return new RagAnswer(answer, sources, documents);
    }

    public record RagAnswer(String answer, List<String> sources, List<Document> documents) {
    }
}
