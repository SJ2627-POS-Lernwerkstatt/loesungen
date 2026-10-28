package restfulapi.service;

import com.fasterxml.jackson.annotation.JsonProperty;
import org.springframework.hateoas.server.core.Relation;

@Relation(collectionRelation = "products")
public record ProductView(
        String sku,
        String name,
        @JsonProperty("price-cents") int priceCents,
        String category,
        @JsonProperty("in-stock") boolean inStock) {
}
