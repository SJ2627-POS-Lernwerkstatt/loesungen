package ormapping1.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.data.jpa.domain.AbstractPersistable;

import java.math.BigDecimal;

@Entity
public class Product extends AbstractPersistable<Long> {

    @NotNull
    @Size(max = 60)
    @Column(length = 60, nullable = false, unique = true)
    private String name;

    @NotNull
    @Column(precision = 6, scale = 2, nullable = false)
    private BigDecimal price;

    @Size(max = 200)
    @Column(length = 200)
    private String description;

    protected Product() {
    }

    public Product(String name, BigDecimal price, String description) {
        this.name = name;
        this.price = price;
        this.description = description;
    }

    public String getName() {
        return name;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public String getDescription() {
        return description;
    }
}
