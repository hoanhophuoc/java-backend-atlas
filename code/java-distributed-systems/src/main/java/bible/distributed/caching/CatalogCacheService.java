package bible.distributed.caching;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import com.github.benmanes.caffeine.cache.stats.CacheStats;
import java.time.Duration;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.TimeUnit;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

/**
 * Two-level cache-aside: Caffeine in-process first, Redis second, PostgreSQL
 * source last. Misses for the same key share one in-flight load (single flight),
 * and cache eviction runs after the database transaction commits when one is
 * active.
 */
@Service
public class CatalogCacheService {

    static final String MISSING = "__missing__";
    private static final double MAX_JITTER_RATIO = 0.2;

    private final CatalogSource source;
    private final CatalogCacheStore store;
    private final long ttlMillis;
    private final long negativeTtlMillis;
    private final Cache<String, String> local;
    private final ConcurrentHashMap<String, CompletableFuture<Optional<ProductView>>> inFlight =
            new ConcurrentHashMap<>();

    public CatalogCacheService(
            CatalogSource source,
            CatalogCacheStore store,
            @Value("${catalog.cache.ttl-ms:2000}") long ttlMillis,
            @Value("${catalog.cache.negative-ttl-ms:300}") long negativeTtlMillis,
            @Value("${catalog.cache.max-local-size:100}") long maxLocalSize) {
        if (ttlMillis <= 0 || negativeTtlMillis <= 0 || maxLocalSize <= 0) {
            throw new IllegalArgumentException("cache durations and size must be positive");
        }
        this.source = source;
        this.store = store;
        this.ttlMillis = ttlMillis;
        this.negativeTtlMillis = negativeTtlMillis;
        this.local = Caffeine.newBuilder()
                .maximumSize(maxLocalSize)
                .expireAfterWrite(Duration.ofMillis(ttlMillis))
                .recordStats()
                .build();
    }

    public Optional<ProductView> find(String id) {
        String key = cacheKey(id);
        String localValue = local.getIfPresent(key);
        if (localValue != null) {
            return decode(localValue, id);
        }
        Optional<String> distributed = readDistributed(key);
        if (distributed.isPresent()) {
            String value = distributed.get();
            local.put(key, value);
            return decode(value, id);
        }
        CompletableFuture<Optional<ProductView>> future = inFlight.computeIfAbsent(id, missingId -> {
            CompletableFuture<Optional<ProductView>> created =
                    CompletableFuture.supplyAsync(() -> load(missingId, key));
            created.whenComplete((result, failure) -> inFlight.remove(missingId, created));
            return created;
        });
        try {
            return future.get(5, TimeUnit.SECONDS);
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("interrupted while loading catalog item " + id, ex);
        } catch (ExecutionException ex) {
            if (ex.getCause() instanceof RuntimeException runtime) {
                throw runtime;
            }
            throw new IllegalStateException("catalog load failed for " + id, ex.getCause());
        } catch (java.util.concurrent.TimeoutException ex) {
            throw new IllegalStateException("catalog load timed out for " + id, ex);
        }
    }

    @Transactional
    public ProductView update(String id, String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("name must not be blank");
        }
        ProductView updated = source.update(id, name);
        local.invalidate(cacheKey(id));
        evictAfterCommit(id);
        return updated;
    }

    public void evict(String id) {
        local.invalidate(cacheKey(id));
        evictDistributed(id);
    }

    public CacheStats localStats() {
        return local.stats();
    }

    public String cacheKey(String id) {
        return "catalog:" + id;
    }

    private Optional<ProductView> load(String id, String key) {
        Optional<ProductView> found = source.find(id);
        if (found.isEmpty()) {
            local.put(key, MISSING);
            writeDistributed(key, MISSING, negativeTtlMillis);
            return Optional.empty();
        }
        ProductView view = found.get();
        String encoded = encode(view);
        local.put(key, encoded);
        long jitter = ThreadLocalRandom.current().nextLong(0, (long) (ttlMillis * MAX_JITTER_RATIO) + 1);
        writeDistributed(key, encoded, ttlMillis + jitter);
        return Optional.of(view);
    }

    private void evictAfterCommit(String id) {
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    evictDistributed(id);
                }
            });
        } else {
            evictDistributed(id);
        }
    }

    private Optional<String> readDistributed(String key) {
        try {
            return store.get(key);
        } catch (RuntimeException unavailable) {
            return Optional.empty();
        }
    }

    private void writeDistributed(String key, String value, long ttl) {
        try {
            store.put(key, value, Duration.ofMillis(ttl));
        } catch (RuntimeException unavailable) {
            // Cache writes are best effort; the source still has the truth.
        }
    }

    private void evictDistributed(String id) {
        try {
            store.evict(cacheKey(id));
        } catch (RuntimeException unavailable) {
            // Expiry bounds staleness when Redis is unavailable.
        }
    }

    private static String encode(ProductView view) {
        return view.version() + "|" + view.name();
    }

    private static Optional<ProductView> decode(String encoded, String id) {
        if (MISSING.equals(encoded)) {
            return Optional.empty();
        }
        int separator = encoded.indexOf('|');
        if (separator <= 0) {
            throw new IllegalStateException("corrupt catalog cache value for " + id);
        }
        long version = Long.parseLong(encoded.substring(0, separator));
        String name = encoded.substring(separator + 1);
        return Optional.of(new ProductView(id, name, version));
    }
}
