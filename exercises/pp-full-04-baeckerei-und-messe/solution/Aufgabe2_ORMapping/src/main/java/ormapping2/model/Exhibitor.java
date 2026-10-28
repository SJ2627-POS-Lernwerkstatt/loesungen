package ormapping2.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.data.jpa.domain.AbstractPersistable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Entity
public class Exhibitor extends AbstractPersistable<Long> {

    @NotNull
    @Size(max = 80)
    @Column(length = 80, nullable = false)
    private String company;

    @NotNull
    @Column(length = 120, nullable = false)
    private EmailAddress email;

    @NotNull
    @ManyToOne
    @JoinColumn(name = "hall_id", nullable = false, foreignKey = @ForeignKey(name = "fk_exhibitor_hall"))
    private Hall hall;

    /** Owning side of the m:n relation; products do not know their exhibitors. */
    @ManyToMany
    @JoinTable(name = "exhibitor_products",
            joinColumns = @JoinColumn(name = "exhibitor_id", foreignKey = @ForeignKey(name = "fk_exhibitor_products_exhibitor")),
            inverseJoinColumns = @JoinColumn(name = "product_id", foreignKey = @ForeignKey(name = "fk_exhibitor_products_product")))
    private List<Product> products = new ArrayList<>();

    protected Exhibitor() {
    }

    public Exhibitor(String company, EmailAddress email, Hall hall) {
        this.company = company;
        this.email = email;
        this.hall = hall;
    }

    public void addProduct(Product product) {
        if (!products.contains(product)) {
            products.add(product);
        }
    }

    public void removeProduct(Product product) {
        products.remove(product);
    }

    public String getCompany() {
        return company;
    }

    public EmailAddress getEmail() {
        return email;
    }

    public Hall getHall() {
        return hall;
    }

    public List<Product> getProducts() {
        return Collections.unmodifiableList(products);
    }
}
