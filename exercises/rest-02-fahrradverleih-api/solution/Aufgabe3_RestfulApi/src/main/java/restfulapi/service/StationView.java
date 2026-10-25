package restfulapi.service;

import org.springframework.hateoas.server.core.Relation;

@Relation(collectionRelation = "stations")
public record StationView(long id, String name, int capacity, int available) {
}
