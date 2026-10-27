package ormapping.model;

import jakarta.persistence.Embeddable;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** Value object: the location of a property. */
@Embeddable
public record Address(
        @NotNull @Size(max = 60) String street,
        @NotNull @Size(max = 5) String zip,
        @NotNull @Size(max = 40) String city) {
}
