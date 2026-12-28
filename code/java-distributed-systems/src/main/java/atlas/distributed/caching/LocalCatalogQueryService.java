package atlas.distributed.caching;

import java.util.Optional;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

@Service
public class LocalCatalogQueryService {

    private final ProductRepository products;

    public LocalCatalogQueryService(ProductRepository products) {
        this.products = products;
    }

    @Cacheable(cacheNames = "catalogLocal", key = "#id")
    public Optional<ProductView> find(String id) {
        return products.findById(id)
                .map(product -> new ProductView(product.getId(), product.getName(), product.getVersion()));
    }
}
