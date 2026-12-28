package atlas.java27.datastores;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import org.springframework.stereotype.Component;

@Component
public class CatalogLoader {

    private final ConcurrentHashMap<String, String> database = new ConcurrentHashMap<>();
    private final AtomicInteger loads = new AtomicInteger();
    private volatile long delayMillis;

    public String load(String sku) {
        loads.incrementAndGet();
        if (delayMillis > 0) {
            try {
                Thread.sleep(delayMillis);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new IllegalStateException("interrupted while loading " + sku, e);
            }
        }
        return database.getOrDefault(sku, "missing:" + sku);
    }

    public void put(String sku, String value) {
        database.put(sku, value);
    }

    public int loadCount() {
        return loads.get();
    }

    public void setDelayMillis(long delayMillis) {
        this.delayMillis = delayMillis;
    }

    public void reset() {
        database.clear();
        loads.set(0);
        delayMillis = 0;
    }
}
