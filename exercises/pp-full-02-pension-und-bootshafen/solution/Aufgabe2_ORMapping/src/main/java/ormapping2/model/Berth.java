package ormapping2.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.data.jpa.domain.AbstractPersistable;

import java.math.BigDecimal;

/** A mooring place. It does not know its boat: the boat owns the one-to-one relation. */
@Entity
public class Berth extends AbstractPersistable<Long> {

    @NotNull
    @Size(max = 10)
    @Column(length = 10, nullable = false, unique = true)
    private String label;

    @NotNull
    @Column(precision = 4, scale = 2, nullable = false)
    private BigDecimal maxLengthMeters;

    protected Berth() {
    }

    public Berth(String label, BigDecimal maxLengthMeters) {
        this.label = label;
        this.maxLengthMeters = maxLengthMeters;
    }

    public String getLabel() {
        return label;
    }

    public BigDecimal getMaxLengthMeters() {
        return maxLengthMeters;
    }
}
