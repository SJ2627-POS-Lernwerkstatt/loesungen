package restfulapi.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;

/** Stub: the controller tests replace it with a mock. */
@Service
public class CatalogService {

    public Page<ProductView> findProducts(Pageable pageable) {
        return Page.empty(pageable);
    }

    public ProductView findProduct(String sku) {
        throw new ProductNotFoundException(sku);
    }

    public List<CategoryView> findCategories() {
        return List.of();
    }

    public CategoryView findCategory(String slug) {
        throw new CategoryNotFoundException(slug);
    }

    public Page<ProductView> productsIn(String slug, Pageable pageable) {
        throw new CategoryNotFoundException(slug);
    }

    public ProductView addProduct(String slug, ProductCreateCmd product) {
        throw new CategoryNotFoundException(slug);
    }
}
