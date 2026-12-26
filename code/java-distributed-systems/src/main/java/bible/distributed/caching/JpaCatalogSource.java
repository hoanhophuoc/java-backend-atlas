package bible.distributed.caching;

import java.util.Optional;
import org.springframework.stereotype.Component;

@Component
public class JpaCatalogSource implements CatalogSource {

    private final ProductRepository products;

    public JpaCatalogSource(ProductRepository products) {
        this.products = products;
    }

    @Override
    public Optional<ProductView> find(String id) {
        return products.findById(id).map(this::view);
    }

    @Override
    public ProductView update(String id, String name) {
        ProductEntity product = products.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("unknown product: " + id));
        product.setName(name);
        return view(products.saveAndFlush(product));
    }

    private ProductView view(ProductEntity product) {
        return new ProductView(product.getId(), product.getName(), product.getVersion());
    }
}
