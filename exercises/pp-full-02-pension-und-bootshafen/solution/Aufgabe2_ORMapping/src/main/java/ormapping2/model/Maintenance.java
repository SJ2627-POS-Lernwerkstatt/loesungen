package ormapping2.model;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Value object: one entry of a boat's maintenance history. No entity, no repository. */
@Embeddable
public record Maintenance(
        @NotNull @Column(nullable = false) LocalDate date,
        @NotNull @Column(precision = 8, scale = 2, nullable = false) BigDecimal costs,
        @NotNull @Size(max = 200) @Column(length = 200, nullable = false) String description) {
}
