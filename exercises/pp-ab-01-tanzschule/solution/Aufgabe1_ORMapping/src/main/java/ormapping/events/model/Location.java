package ormapping.events.model;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** Value object, embedded in the table event. */
@Embeddable
public record Location(
        @NotNull @Size(max = 60) @Column(name = "location_name", length = 60, nullable = false) String name,
        @NotNull @Size(max = 40) @Column(name = "location_city", length = 40, nullable = false) String city) {
}
