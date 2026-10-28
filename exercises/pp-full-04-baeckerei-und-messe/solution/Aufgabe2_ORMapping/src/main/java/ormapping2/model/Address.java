package ormapping2.model;

import jakarta.persistence.Embeddable;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** Value object, embedded in the table of its owner. */
@Embeddable
public record Address(
        @NotNull @Size(max = 60) String street,
        @NotNull @Size(max = 5) String zip,
        @NotNull @Size(max = 40) String city) {
}
