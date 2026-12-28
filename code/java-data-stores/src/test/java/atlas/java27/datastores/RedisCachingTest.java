package atlas.java27.datastores;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;

class RedisCachingTest extends DataStoresIntegrationTest {

    @Autowired
    private CatalogCacheService cacheService;

    @Autowired
    private CatalogLoader loader;

    @Autowired
    private StringRedisTemplate redis;

    @BeforeEach
    void cleanCacheAndLoader() {
        loader.reset();
        redis.delete(List.of("catalog:sku-1", "catalog:sku-2", "catalog:hot", "catalog:fallback"));
    }

    @Test
    void cacheAsideLoadsOnceAndServesSecondReadFromRedis() {
        loader.put("sku-1", "value-1");

        String first = cacheService.findBySku("sku-1");
        String second = cacheService.findBySku("sku-1");

        assertThat(first).isEqualTo("value-1");
        assertThat(second).isEqualTo("value-1");
        assertThat(loader.loadCount()).isEqualTo(1);
        assertThat(redis.opsForValue().get("catalog:sku-1")).isEqualTo("value-1");
        assertThat(redis.getExpire("catalog:sku-1")).isPositive();
    }

    @Test
    void ttlExpiresEntryAndNextReadReloadsFromSource() throws InterruptedException {
        loader.put("sku-2", "value-2");
        assertThat(cacheService.findBySku("sku-2")).isEqualTo("value-2");
        assertThat(redis.hasKey("catalog:sku-2")).isTrue();

        Thread.sleep(1200);

        assertThat(redis.hasKey("catalog:sku-2")).isFalse();
        assertThat(cacheService.findBySku("sku-2")).isEqualTo("value-2");
        assertThat(loader.loadCount()).isEqualTo(2);
    }

    @Test
    void updateInvalidatesCacheAndNextReadLoadsNewValue() {
        loader.put("sku-1", "old-value");
        assertThat(cacheService.findBySku("sku-1")).isEqualTo("old-value");

        cacheService.updateSku("sku-1", "new-value");

        assertThat(redis.hasKey("catalog:sku-1")).isFalse();
        assertThat(cacheService.findBySku("sku-1")).isEqualTo("new-value");
        assertThat(loader.loadCount()).isEqualTo(2);
    }

    @Test
    void singleFlightCollapsesConcurrentMissesForHotKey() throws Exception {
        loader.put("hot", "hot-value");
        loader.setDelayMillis(150);
        int concurrency = 8;
        ExecutorService pool = Executors.newFixedThreadPool(concurrency);
        CountDownLatch ready = new CountDownLatch(concurrency);
        CountDownLatch start = new CountDownLatch(1);
        List<Future<String>> futures = new ArrayList<>();
        try {
            for (int i = 0; i < concurrency; i++) {
                futures.add(pool.submit(() -> {
                    ready.countDown();
                    start.await(5, TimeUnit.SECONDS);
                    return cacheService.findBySku("hot");
                }));
            }
            assertThat(ready.await(5, TimeUnit.SECONDS)).isTrue();
            start.countDown();
            for (Future<String> future : futures) {
                assertThat(future.get(5, TimeUnit.SECONDS)).isEqualTo("hot-value");
            }
        } finally {
            pool.shutdownNow();
        }
        assertThat(loader.loadCount()).isEqualTo(1);
        assertThat(redis.opsForValue().get("catalog:hot")).isEqualTo("hot-value");
    }

    @Test
    void fallsBackToSourceWhenRedisReadFails() {
        loader.put("fallback", "from-database");
        CacheStore failingStore = new CacheStore() {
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
        CatalogCacheService resilient = new CatalogCacheService(failingStore, loader, Duration.ofSeconds(30));

        assertThat(resilient.findBySku("fallback")).isEqualTo("from-database");
        assertThat(loader.loadCount()).isEqualTo(1);
    }
}
