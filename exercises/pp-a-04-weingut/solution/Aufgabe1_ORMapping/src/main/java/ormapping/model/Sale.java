package ormapping.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.validation.constraints.NotNull;
import org.springframework.data.jpa.domain.AbstractPersistable;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
public class Sale extends AbstractPersistable<Long> {

    @NotNull
    @Column(nullable = false)
    private LocalDate soldAt;

    @NotNull
    @Column(nullable = false)
    private Integer bottles;

    @NotNull
    @Column(precision = 6, scale = 2, nullable = false)
    private BigDecimal pricePerBottle;

    @NotNull
    @ManyToOne
    @JoinColumn(name = "wine_id", foreignKey = @ForeignKey(name = "fk_sale_wine"), nullable = false)
    private Wine wine;

    protected Sale() {
    }

    public Sale(LocalDate soldAt, Integer bottles, BigDecimal pricePerBottle, Wine wine) {
        this.soldAt = soldAt;
        this.bottles = bottles;
        this.pricePerBottle = pricePerBottle;
        this.wine = wine;
    }

    public LocalDate getSoldAt() {
        return soldAt;
    }

    public Integer getBottles() {
        return bottles;
    }

    public BigDecimal getPricePerBottle() {
        return pricePerBottle;
    }

    public Wine getWine() {
        return wine;
    }
}
