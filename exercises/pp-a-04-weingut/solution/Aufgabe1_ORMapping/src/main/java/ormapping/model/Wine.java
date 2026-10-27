package ormapping.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.data.jpa.domain.AbstractPersistable;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
public class Wine extends AbstractPersistable<Long> {

    @NotNull
    @Size(max = 80)
    @Column(length = 80, nullable = false)
    private String name;

    @NotNull
    @Column(nullable = false)
    private Integer vintage;

    @NotNull
    @Column(precision = 6, scale = 2, nullable = false)
    private BigDecimal pricePerBottle;

    @NotNull
    @Column(nullable = false)
    private Integer quantity;

    protected Wine() {
    }

    public Wine(String name, Integer vintage, BigDecimal pricePerBottle, Integer quantity) {
        this.name = name;
        this.vintage = vintage;
        this.pricePerBottle = pricePerBottle;
        this.quantity = quantity;
    }

    public String getName() {
        return name;
    }

    public Integer getVintage() {
        return vintage;
    }

    public BigDecimal getPricePerBottle() {
        return pricePerBottle;
    }

    public Integer getQuantity() {
        return quantity;
    }
}
