package atlas.distributed.caching;

import java.util.Optional;

public interface CatalogSource {

    Optional<ProductView> find(String id);

    ProductView update(String id, String name);
}
