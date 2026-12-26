package bible.distributed.caching;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.Test;

class CatalogCacheUnitTest {

    @Test
    void singleFlightCollapsesConcurrentMissesIntoOneLoad() throws Exception {
        AtomicInteger loads = new AtomicInteger();
        CatalogSource source = new CatalogSource() {
            @Override
            public Optional<ProductView> find(String id) {
                loads.incrementAndGet();
                try {
                    Thread.sleep(120);
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                }
                return Optional.of(new ProductView(id, "Hot Product", 0));
            }

            @Override
            public ProductView update(String id, String name) {
                return new ProductView(id, name, 1);
            }
        };
        InMemoryStore store = new InMemoryStore();
        CatalogCacheService service = new CatalogCacheService(source, store, 1000, 200, 100);
        int concurrency = 8;
        ExecutorService executor = Executors.newFixedThreadPool(concurrency);
        CountDownLatch ready = new CountDownLatch(concurrency);
        CountDownLatch start = new CountDownLatch(1);
        try {
            List<Future<Optional<ProductView>>> futures = new ArrayList<>();
            for (int i = 0; i < concurrency; i++) {
                futures.add(executor.submit(() -> {
                    ready.countDown();
                    start.await(5, TimeUnit.SECONDS);
                    return service.find("hot");
                }));
            }
            assertThat(ready.await(5, TimeUnit.SECONDS)).isTrue();
            start.countDown();
            for (Future<Optional<ProductView>> future : futures) {
                assertThat(future.get(5, TimeUnit.SECONDS)).isPresent();
            }
        } finally {
            executor.shutdownNow();
        }

        assertThat(loads).hasValue(1);
        assertThat(store.putCount()).isEqualTo(1);
    }

    @Test
    void negativeCacheUsesShortTtlAndAvoidsRepeatedMissingLoads() {
        AtomicInteger loads = new AtomicInteger();
        CatalogSource source = new CatalogSource() {
            @Override
            public Optional<ProductView> find(String id) {
                loads.incrementAndGet();
                return Optional.empty();
            }

            @Override
            public ProductView update(String id, String name) {
                throw new UnsupportedOperationException();
            }
        };
        InMemoryStore store = new InMemoryStore();
        CatalogCacheService service = new CatalogCacheService(source, store, 1000, 100, 100);

        assertThat(service.find("missing")).isEmpty();
        assertThat(service.find("missing")).isEmpty();

        assertThat(loads).hasValue(1);
        assertThat(store.lastTtl()).isEqualTo(Duration.ofMillis(100));
        assertThat(store.get("catalog:missing")).contains(CatalogCacheService.MISSING);
    }

    @Test
    void redisFailureFallsBackToSourceAndLocalCache() {
        AtomicReference<ProductView> state = new AtomicReference<>(new ProductView("p1", "Original", 0));
        AtomicInteger loads = new AtomicInteger();
        CatalogSource source = new CatalogSource() {
            @Override
            public Optional<ProductView> find(String id) {
                loads.incrementAndGet();
                return Optional.of(state.get());
            }

            @Override
            public ProductView update(String id, String name) {
                ProductView next = new ProductView(id, name, state.get().version() + 1);
                state.set(next);
                return next;
            }
        };
        CatalogCacheStore failingStore = new CatalogCacheStore() {
            @Override
            public Optional<String> get(String key) {
                throw new IllegalStateException("redis unavailable");
            }

            @Override
            public void put(String key, String value, Duration ttl) {
                throw new IllegalStateException("redis unavailable");
            }

            @Override
            public void evict(String key) {
                throw new IllegalStateException("redis unavailable");
            }
        };
        CatalogCacheService service = new CatalogCacheService(source, failingStore, 1000, 200, 100);

        assertThat(service.find("p1")).isPresent();
        assertThat(service.find("p1")).isPresent();
        assertThat(loads).hasValue(1);

        ProductView updated = service.update("p1", "Renamed");
        assertThat(updated.name()).isEqualTo("Renamed");
        assertThat(service.find("p1")).isPresent();
        assertThat(loads).hasValue(2);
    }

    @Test
    void failedLoadIsNotKeptInFlightForNextCaller() {
        AtomicInteger loads = new AtomicInteger();
        CatalogSource source = new CatalogSource() {
            @Override
            public Optional<ProductView> find(String id) {
                if (loads.incrementAndGet() == 1) {
                    throw new IllegalStateException("database timeout");
                }
                return Optional.of(new ProductView(id, "Recovered", 0));
            }

            @Override
            public ProductView update(String id, String name) {
                throw new UnsupportedOperationException();
            }
        };
        CatalogCacheService service = new CatalogCacheService(
                source, new InMemoryStore(), 1000, 200, 100);

        assertThatThrownBy(() -> service.find("retry-me")).isInstanceOf(IllegalStateException.class);
        assertThat(service.find("retry-me")).isPresent();
        assertThat(loads).hasValue(2);
    }

    private static final class InMemoryStore implements CatalogCacheStore {

        private record Entry(String value, Duration ttl) {
        }

        private final ConcurrentHashMap<String, Entry> entries = new ConcurrentHashMap<>();
        private final AtomicInteger puts = new AtomicInteger();
        private volatile Duration lastTtl;

        @Override
        public Optional<String> get(String key) {
            return Optional.ofNullable(entries.get(key)).map(Entry::value);
        }

        @Override
        public void put(String key, String value, Duration ttl) {
            entries.put(key, new Entry(value, ttl));
            puts.incrementAndGet();
            lastTtl = ttl;
        }

        @Override
        public void evict(String key) {
            entries.remove(key);
        }

        int putCount() {
            return puts.get();
        }

        Duration lastTtl() {
            return lastTtl;
        }
    }
}
