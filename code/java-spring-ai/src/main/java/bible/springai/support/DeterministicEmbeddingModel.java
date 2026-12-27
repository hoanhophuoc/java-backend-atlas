package bible.springai.support;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import org.springframework.ai.document.Document;
import org.springframework.ai.embedding.Embedding;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.embedding.EmbeddingRequest;
import org.springframework.ai.embedding.EmbeddingResponse;

/**
 * Small, deterministic embedding model for tests and offline demos.
 * It hashes lower-case word tokens into a fixed number of buckets and normalizes
 * the resulting vector, so texts that share words have a positive cosine similarity.
 */
public class DeterministicEmbeddingModel implements EmbeddingModel {

    public static final int DIMENSIONS = 32;

    @Override
    public EmbeddingResponse call(EmbeddingRequest request) {
        List<Embedding> embeddings = new ArrayList<>();
        List<String> inputs = request.getInstructions();
        for (int i = 0; i < inputs.size(); i++) {
            embeddings.add(new Embedding(vector(inputs.get(i)), i));
        }
        return new EmbeddingResponse(embeddings);
    }

    @Override
    public float[] embed(Document document) {
        return vector(document.getText());
    }

    @Override
    public int dimensions() {
        return DIMENSIONS;
    }

    private float[] vector(String text) {
        float[] values = new float[DIMENSIONS];
        String normalized = text == null ? "" : text.toLowerCase(Locale.ROOT);
        for (String token : normalized.split("[^a-z0-9]+")) {
            if (token.isBlank()) {
                continue;
            }
            int bucket = (token.hashCode() & 0x7fffffff) % DIMENSIONS;
            values[bucket] += 1.0f;
        }
        double norm = 0.0;
        for (float value : values) {
            norm += value * value;
        }
        if (norm == 0.0) {
            values[0] = 1.0f;
            return values;
        }
        float length = (float) Math.sqrt(norm);
        for (int i = 0; i < values.length; i++) {
            values[i] /= length;
        }
        return values;
    }
}
