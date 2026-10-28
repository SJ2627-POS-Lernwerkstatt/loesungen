package restfulapi.presentation;

import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.data.web.PagedResourcesAssembler;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.PagedModel;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import restfulapi.service.CatalogService;
import restfulapi.service.CategoryView;
import restfulapi.service.ProductCreateCmd;
import restfulapi.service.ProductView;

import java.util.List;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

@RestController
@RequestMapping("/api/categories")
public class CategoryController {

    private final CatalogService catalogService;

    public CategoryController(CatalogService catalogService) {
        this.catalogService = catalogService;
    }

    /** Links of one category: self and its products. */
    private static EntityModel<CategoryView> toModel(CategoryView category) {
        return EntityModel.of(category,
                linkTo(methodOn(CategoryController.class).findCategory(category.slug())).withSelfRel(),
                linkTo(methodOn(CategoryController.class).products(category.slug(), null, null)).withRel("products"));
    }

    @GetMapping
    public CollectionModel<EntityModel<CategoryView>> findCategories() {
        List<EntityModel<CategoryView>> categories =
                catalogService.findCategories().stream().map(CategoryController::toModel).toList();
        return CollectionModel.of(categories, linkTo(methodOn(CategoryController.class).findCategories()).withSelfRel());
    }

    @GetMapping("/{slug}")
    public ResponseEntity<EntityModel<CategoryView>> findCategory(@PathVariable String slug) {
        return ResponseEntity.ok(toModel(catalogService.findCategory(slug)));
    }

    @GetMapping("/{slug}/products")
    public PagedModel<EntityModel<ProductView>> products(@PathVariable String slug,
            @PageableDefault(size = 20, sort = "name", direction = Sort.Direction.ASC) Pageable pageable,
            PagedResourcesAssembler<ProductView> assembler) {
        return assembler.toModel(catalogService.productsIn(slug, pageable), ProductController::toModel);
    }

    @PostMapping("/{slug}/products")
    public ResponseEntity<EntityModel<ProductView>> addProduct(@PathVariable String slug,
                                                               @Valid @RequestBody ProductCreateCmd product) {
        ProductView created = catalogService.addProduct(slug, product);
        return ResponseEntity
                .created(linkTo(methodOn(ProductController.class).findProduct(created.sku())).toUri())
                .body(ProductController.toModel(created));
    }
}
