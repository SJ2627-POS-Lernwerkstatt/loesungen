package restfulapi.service;

import com.fasterxml.jackson.annotation.JsonProperty;
import org.springframework.hateoas.server.core.Relation;

@Relation(collectionRelation = "bikes")
public record BikeView(
        @JsonProperty("inventory-number") String inventoryNumber,
        String model,
        String type,
        boolean electric,
        @JsonProperty("station-id") Long stationId) {
}
