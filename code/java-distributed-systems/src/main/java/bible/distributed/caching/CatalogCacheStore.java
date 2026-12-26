package bible.distributed.caching;

import java.time.Duration;
import java.util.Optional;

public interface CatalogCacheStore {

    Optional<String> get(String key);

    void put(String key, String value, Duration ttl);

    void evict(String key);
}
