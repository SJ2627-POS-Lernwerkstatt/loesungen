package ormapping.model;

import jakarta.persistence.Embeddable;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

/** A single vaccination entry in the animal's shot record. */
@Embeddable
public record Vaccination(
        @NotNull LocalDate date,
        @NotNull @Size(max = 60) String product) {
}
