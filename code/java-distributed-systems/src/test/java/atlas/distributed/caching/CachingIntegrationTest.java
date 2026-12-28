package atlas.distributed.caching;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Optional;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.CacheManager;
import org.springframework.data.redis.core.StringRedisTemplate;
import atlas.distributed.DistributedSystemsIntegrationTest;

class CachingIntegrationTest extends DistributedSystemsIntegrationTest {

    @Autowired
    private CatalogCacheService cache;

    @Autowired
    private ProductRepository products;

    @Autowired
    private StringRedisTemplate redis;

    @Autowired
    private RedisCatalogCacheStore redisStore;

    @Autowired
    private JpaCatalogSource jpaSource;

    @Autowired
    private LocalCatalogQueryService localQuery;

    @Autowired
    private CacheManager cacheManager;

    @BeforeEach
    void cleanState() {
        products.deleteAll();
        var localCache = cacheManager.getCache("catalogLocal");
        if (localCache != null) {
            localCache.clear();
        }
    }

    @Test
    void localHitServesReadEvenWhenRedisEntryDisappears() {
        products.saveAndFlush(new ProductEntity("p-local", "Clean Code"));

        assertThat(cache.find("p-local")).isPresent();
        redis.delete("catalog:p-local");

        Optional<ProductView> second = cache.find("p-local");

        assertThat(second).isPresent();
        assertThat(second.get().name()).isEqualTo("Clean Code");
        assertThat(cache.localStats().hitCount()).isPositive();
    }

    @Test
    void missLoadsSourceAndPopulatesRedisWithJitteredTtl() {
        products.saveAndFlush(new ProductEntity("p-redis", "Distributed Systems"));

        Optional<ProductView> found = cache.find("p-redis");

        assertThat(found).isPresent();
        assertThat(found.get().version()).isZero();
        String stored = redis.opsForValue().get("catalog:p-redis");
        assertThat(stored).isEqualTo("0|Distributed Systems");
        Long ttlMillis = redis.getExpire("catalog:p-redis", TimeUnit.MILLISECONDS);
        assertThat(ttlMillis).isNotNull().isBetween(1500L, 2600L);
    }

    @Test
    void redisEntryServesFreshInstanceWithEmptyLocalCache() {
        products.saveAndFlush(new ProductEntity("p-remote", "Remote Hit"));
        cache.find("p-remote");
        CatalogCacheService fresh = new CatalogCacheService(jpaSource, redisStore, 2000, 300, 100);

        Optional<ProductView> found = fresh.find("p-remote");

        assertThat(found).isPresent();
        assertThat(found.get().name()).isEqualTo("Remote Hit");
        assertThat(fresh.localStats().hitCount()).isZero();
    }

    @Test
    void updateInvalidatesLocalAndRedisThenReloadsNewVersion() {
        products.saveAndFlush(new ProductEntity("p-update", "Old Name"));
        cache.find("p-update");
        assertThat(redis.hasKey("catalog:p-update")).isTrue();

        ProductView updated = cache.update("p-update", "New Name");

        assertThat(updated.name()).isEqualTo("New Name");
        assertThat(updated.version()).isEqualTo(1);
        assertThat(redis.hasKey("catalog:p-update")).isFalse();

        Optional<ProductView> reloaded = cache.find("p-update");
        assertThat(reloaded).isPresent();
        assertThat(reloaded.get().name()).isEqualTo("New Name");
        assertThat(reloaded.get().version()).isEqualTo(1);
        assertThat(redis.opsForValue().get("catalog:p-update")).isEqualTo("1|New Name");
    }

    @Test
    void cacheableAnnotationServesRepeatedReadFromCaffeine() {
        products.saveAndFlush(new ProductEntity("p-anno", "Annotated Cache"));
        assertThat(localQuery.find("p-anno")).isPresent();

        products.deleteById("p-anno");

        Optional<ProductView> cached = localQuery.find("p-anno");
        assertThat(cached).isPresent();
        assertThat(cached.get().name()).isEqualTo("Annotated Cache");
    }
}
