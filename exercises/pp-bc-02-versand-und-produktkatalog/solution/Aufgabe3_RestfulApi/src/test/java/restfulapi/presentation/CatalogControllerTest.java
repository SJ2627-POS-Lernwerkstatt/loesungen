package restfulapi.presentation;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import restfulapi.service.*;

import java.util.List;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.endsWith;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.notNullValue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest({ProductController.class, CategoryController.class})
class CatalogControllerTest {

    private static final ProductView KEYBOARD = new ProductView("KB-1001", "Funk-Tastatur", 3990, "peripherals", true);
    private static final ProductView MOUSE = new ProductView("MS-2002", "Maus", 1490, "peripherals", false);
    private static final CategoryView PERIPHERALS = new CategoryView("peripherals", "Peripheriegeräte", 12);
    private static final Pageable DEFAULT = PageRequest.of(0, 20, Sort.by("name"));

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CatalogService catalogService;

    private static PageImpl<ProductView> page(Pageable pageable, long total, ProductView... products) {
        return new PageImpl<>(List.of(products), pageable, total);
    }

    @Nested
    class Products {

        @Test
        void verify_page_with_links() throws Exception {
            when(catalogService.findProducts(any(Pageable.class))).thenAnswer(call -> page(call.getArgument(0), 7, KEYBOARD, MOUSE));

            mockMvc.perform(get("/api/products").param("page", "1").param("size", "2"))
                    .andExpect(status().isOk())
                    .andExpect(content().contentType("application/hal+json"))
                    .andExpect(jsonPath("$._embedded.products", hasSize(2)))
                    .andExpect(jsonPath("$._embedded.products[0].price-cents").value(3990))
                    .andExpect(jsonPath("$._embedded.products[0].in-stock").value(true))
                    .andExpect(jsonPath("$._embedded.products[0]._links.self.href", endsWith("/api/products/KB-1001")))
                    .andExpect(jsonPath("$._embedded.products[0]._links.category.href", endsWith("/api/categories/peripherals")))
                    .andExpect(jsonPath("$._links.first.href", containsString("page=0")))
                    .andExpect(jsonPath("$._links.prev.href", containsString("page=0")))
                    .andExpect(jsonPath("$._links.next.href", containsString("page=2")))
                    .andExpect(jsonPath("$._links.last.href", containsString("page=3")))
                    .andExpect(jsonPath("$.page.totalElements").value(7))
                    .andExpect(jsonPath("$.page.totalPages").value(4));
            verify(catalogService).findProducts(PageRequest.of(1, 2, Sort.by("name")));
        }

        @Test
        void verify_defaults_page_20_sorted_by_name() throws Exception {
            when(catalogService.findProducts(any(Pageable.class))).thenAnswer(call -> page(call.getArgument(0), 0));

            mockMvc.perform(get("/api/products"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$._embedded").doesNotExist())
                    .andExpect(jsonPath("$.page.size").value(20))
                    .andExpect(jsonPath("$.page.totalElements").value(0));
            verify(catalogService).findProducts(DEFAULT);
        }

        @Test
        void verify_sorted_by_price_descending() throws Exception {
            when(catalogService.findProducts(any(Pageable.class))).thenAnswer(call -> page(call.getArgument(0), 0));

            mockMvc.perform(get("/api/products").param("sort", "priceCents,desc"))
                    .andExpect(status().isOk());
            verify(catalogService).findProducts(PageRequest.of(0, 20, Sort.by(Sort.Direction.DESC, "priceCents")));
        }

        @Test
        void verify_last_page_has_no_next() throws Exception {
            when(catalogService.findProducts(any(Pageable.class))).thenAnswer(call -> page(call.getArgument(0), 5, MOUSE));

            mockMvc.perform(get("/api/products").param("page", "2").param("size", "2"))
                    .andExpect(jsonPath("$._links.next").doesNotExist())
                    .andExpect(jsonPath("$._links.prev.href", containsString("page=1")));
        }

        @Test
        void verify_page_beyond_the_end_is_empty() throws Exception {
            when(catalogService.findProducts(any(Pageable.class))).thenAnswer(call -> page(call.getArgument(0), 5));

            mockMvc.perform(get("/api/products").param("page", "9").param("size", "2"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$._embedded").doesNotExist())
                    .andExpect(jsonPath("$.page.number").value(9));
        }

        @Test
        void verify_product() throws Exception {
            when(catalogService.findProduct("KB-1001")).thenReturn(KEYBOARD);

            mockMvc.perform(get("/api/products/KB-1001"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.name").value("Funk-Tastatur"))
                    .andExpect(jsonPath("$._links.self.href").value("http://localhost/api/products/KB-1001"))
                    .andExpect(jsonPath("$._links.category.href").value("http://localhost/api/categories/peripherals"));
        }

        @Test
        void verify_product_not_found() throws Exception {
            when(catalogService.findProduct("XX-0000")).thenThrow(new ProductNotFoundException("XX-0000"));

            mockMvc.perform(get("/api/products/XX-0000"))
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.detail").value("no product XX-0000"))
                    .andExpect(jsonPath("$.reference", notNullValue()));
        }
    }

    @Nested
    class Categories {

        @Test
        void verify_categories() throws Exception {
            when(catalogService.findCategories()).thenReturn(List.of(PERIPHERALS));

            mockMvc.perform(get("/api/categories"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$._embedded.categories[0].product-count").value(12))
                    .andExpect(jsonPath("$._embedded.categories[0]._links.self.href", endsWith("/api/categories/peripherals")))
                    .andExpect(jsonPath("$._embedded.categories[0]._links.products.href",
                            containsString("/api/categories/peripherals/products")))
                    .andExpect(jsonPath("$._links.self.href").value("http://localhost/api/categories"));
        }

        @Test
        void verify_no_categories() throws Exception {
            when(catalogService.findCategories()).thenReturn(List.of());

            mockMvc.perform(get("/api/categories"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$._embedded").doesNotExist())
                    .andExpect(jsonPath("$._links.self.href").value("http://localhost/api/categories"));
        }

        @Test
        void verify_products_of_category() throws Exception {
            when(catalogService.productsIn(eq("peripherals"), any(Pageable.class)))
                    .thenAnswer(call -> page(call.getArgument(1), 1, KEYBOARD));

            mockMvc.perform(get("/api/categories/peripherals/products"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$._embedded.products", hasSize(1)))
                    .andExpect(jsonPath("$._links.next").doesNotExist());
            verify(catalogService).productsIn("peripherals", DEFAULT);
        }

        @Test
        void verify_products_of_unknown_category() throws Exception {
            when(catalogService.productsIn(eq("garden"), any(Pageable.class))).thenThrow(new CategoryNotFoundException("garden"));

            mockMvc.perform(get("/api/categories/garden/products"))
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.detail").value("no category garden"));
        }

        @Test
        void verify_add_product() throws Exception {
            ProductCreateCmd create = new ProductCreateCmd("KB-1001", "Funk-Tastatur", 3990, true);
            when(catalogService.addProduct("peripherals", create)).thenReturn(KEYBOARD);

            mockMvc.perform(post("/api/categories/peripherals/products")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("""
                                    {"sku": "KB-1001", "name": "Funk-Tastatur", "price-cents": 3990, "in-stock": true}"""))
                    .andExpect(status().isCreated())
                    .andExpect(header().string("Location", endsWith("/api/products/KB-1001")))
                    .andExpect(jsonPath("$._links.category.href", endsWith("/api/categories/peripherals")));
        }

        @Test
        void verify_add_product_invalid() throws Exception {
            mockMvc.perform(post("/api/categories/peripherals/products")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("""
                                    {"sku": "kb-1", "name": "", "price-cents": 0}"""))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.detail", containsString("sku")))
                    .andExpect(jsonPath("$.detail", containsString("name")))
                    .andExpect(jsonPath("$.detail", containsString("priceCents")))
                    .andExpect(jsonPath("$.detail", containsString("inStock")));
            verifyNoInteractions(catalogService);
        }

        @Test
        void verify_add_existing_product() throws Exception {
            when(catalogService.addProduct(eq("peripherals"), any())).thenThrow(new ProductExistsException("KB-1001"));

            mockMvc.perform(post("/api/categories/peripherals/products")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("""
                                    {"sku": "KB-1001", "name": "Funk-Tastatur", "price-cents": 3990, "in-stock": true}"""))
                    .andExpect(status().isConflict())
                    .andExpect(jsonPath("$.reference", notNullValue()));
        }
    }
}
