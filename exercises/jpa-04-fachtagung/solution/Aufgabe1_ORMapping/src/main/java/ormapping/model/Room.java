package ormapping.model;

import jakarta.persistence.Embeddable;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Embeddable
public record Room(
        @NotNull @Size(max = 10) String building,
        @NotNull @Size(max = 10) String floor,
        @NotNull @Size(max = 10) String roomNo,
        @NotNull Integer seats) {
}
