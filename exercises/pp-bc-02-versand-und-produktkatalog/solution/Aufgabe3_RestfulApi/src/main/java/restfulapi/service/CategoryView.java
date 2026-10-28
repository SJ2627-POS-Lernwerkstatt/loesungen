package restfulapi.service;

import com.fasterxml.jackson.annotation.JsonProperty;
import org.springframework.hateoas.server.core.Relation;

@Relation(collectionRelation = "categories")
public record CategoryView(String slug, String name, @JsonProperty("product-count") int productCount) {
}
