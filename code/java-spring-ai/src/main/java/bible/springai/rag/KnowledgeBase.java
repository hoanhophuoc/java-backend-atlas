package bible.springai.rag;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.ai.document.Document;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.ai.vectorstore.filter.Filter;
import org.springframework.ai.vectorstore.filter.FilterExpressionBuilder;

/**
 * Deterministic ingestion and tenant-filtered retrieval over a VectorStore.
 */
public class KnowledgeBase {

    private final VectorStore vectorStore;

    public KnowledgeBase(VectorStore vectorStore) {
        this.vectorStore = vectorStore;
    }

    public List<Document> ingest(String text, Map<String, Object> metadata, int chunkSize, int chunkOverlap) {
        if (chunkOverlap < 0 || chunkOverlap >= chunkSize) {
            throw new IllegalArgumentException("chunkOverlap must be >= 0 and < chunkSize");
        }
        Map<String, Object> copy = new LinkedHashMap<>(metadata);
        Document source = new Document(text, copy);
        TokenTextSplitter splitter = TokenTextSplitter.builder()
                .withChunkSize(chunkSize)
                .withChunkOverlap(chunkOverlap)
                .withMinChunkSizeChars(Math.max(5, chunkSize / 3))
                .withMinChunkLengthToEmbed(1)
                .withMaxNumChunks(1000)
                .withKeepSeparator(true)
                .build();
        List<Document> chunks = splitter.apply(List.of(source));
        vectorStore.add(chunks);
        return chunks;
    }

    public List<Document> search(String query, String tenantId, int topK) {
        Filter.Expression filter = new FilterExpressionBuilder()
                .eq("tenant", tenantId)
                .build();
        SearchRequest request = SearchRequest.builder()
                .query(query)
                .topK(topK)
                .similarityThreshold(0.0)
                .filterExpression(filter)
                .build();
        return vectorStore.similaritySearch(request);
    }
}
