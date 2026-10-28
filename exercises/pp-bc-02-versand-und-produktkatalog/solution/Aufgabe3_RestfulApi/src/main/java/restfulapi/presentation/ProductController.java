package restfulapi.presentation;

import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.data.web.PagedResourcesAssembler;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.PagedModel;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import restfulapi.service.CatalogService;
import restfulapi.service.ProductView;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

@RestController
@RequestMapping("/api/products")
public class ProductController {

    private final CatalogService catalogService;

    public ProductController(CatalogService catalogService) {
        this.catalogService = catalogService;
    }

    /** Links of one product: self and its category. */
    static EntityModel<ProductView> toModel(ProductView product) {
        return EntityModel.of(product,
                linkTo(methodOn(ProductController.class).findProduct(product.sku())).withSelfRel(),
                linkTo(methodOn(CategoryController.class).findCategory(product.category())).withRel("category"));
    }

    @GetMapping
    public PagedModel<EntityModel<ProductView>> findProducts(
            @PageableDefault(size = 20, sort = "name", direction = Sort.Direction.ASC) Pageable pageable,
            PagedResourcesAssembler<ProductView> assembler) {
        return assembler.toModel(catalogService.findProducts(pageable), ProductController::toModel);
    }

    // ResponseEntity, not the model directly: methodOn(...) proxies the return type for links.
    @GetMapping("/{sku}")
    public ResponseEntity<EntityModel<ProductView>> findProduct(@PathVariable String sku) {
        return ResponseEntity.ok(toModel(catalogService.findProduct(sku)));
    }
}
