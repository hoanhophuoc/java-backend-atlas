package bible.java27.datastores;

import java.time.Duration;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class CatalogCacheService {

    private final CacheStore cache;
    private final CatalogLoader loader;
    private final Duration ttl;
    private final ConcurrentHashMap<String, CompletableFuture<String>> inFlight = new ConcurrentHashMap<>();

    public CatalogCacheService(
            CacheStore cache,
            CatalogLoader loader,
            @Value("${catalog.cache.ttl:30s}") Duration ttl) {
        this.cache = cache;
        this.loader = loader;
        this.ttl = ttl;
    }

    public String findBySku(String sku) {
        String key = "catalog:" + sku;
        Optional<String> cached;
        try {
            cached = cache.get(key);
        } catch (RuntimeException cacheFailure) {
            return loader.load(sku);
        }
        if (cached.isPresent()) {
            return cached.get();
        }

        CompletableFuture<String> mine = new CompletableFuture<>();
        CompletableFuture<String> existing = inFlight.putIfAbsent(key, mine);
        if (existing != null) {
            try {
                return existing.join();
            } catch (CompletionException e) {
                return loader.load(sku);
            }
        }
        try {
            String value = loader.load(sku);
            try {
                cache.put(key, value, ttl);
            } catch (RuntimeException ignored) {
                // Cache writes are best-effort; the database result is still returned.
            }
            mine.complete(value);
            return value;
        } catch (RuntimeException e) {
            mine.completeExceptionally(e);
            throw e;
        } finally {
            inFlight.remove(key, mine);
        }
    }

    public void updateSku(String sku, String value) {
        loader.put(sku, value);
        try {
            cache.evict("catalog:" + sku);
        } catch (RuntimeException ignored) {
            // TTL bounds staleness if invalidation cannot reach Redis.
        }
    }
}
