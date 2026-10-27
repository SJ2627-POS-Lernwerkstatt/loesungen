package ormapping.model;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.OneToMany;
import jakarta.persistence.PreRemove;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.data.jpa.domain.AbstractPersistable;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Entity
public class Property extends AbstractPersistable<Long> {

    @NotNull
    @Size(max = 80)
    @Column(length = 80, nullable = false)
    private String title;

    @NotNull
    @Column(precision = 6, scale = 2, nullable = false)
    private BigDecimal areaSqm;

    @NotNull
    @Column(precision = 10, scale = 2, nullable = false)
    private BigDecimal price;

    @NotNull
    @Valid
    @Embedded
    private Address location;

    @OneToMany(mappedBy = "property", cascade = CascadeType.PERSIST)
    private List<Viewing> viewings = new ArrayList<>();

    protected Property() {
    }

    public Property(String title, BigDecimal areaSqm, BigDecimal price, Address location) {
        this.title = title;
        this.areaSqm = areaSqm;
        this.price = price;
        this.location = location;
    }

    public void addViewing(Viewing viewing) {
        viewing.setProperty(this);
        viewings.add(viewing);
    }

    public void removeViewing(Viewing viewing) {
        viewings.remove(viewing);
        viewing.setProperty(null);
    }

    @PreRemove
    void detachViewings() {
        viewings.forEach(v -> v.setProperty(null));
    }

    public String getTitle() {
        return title;
    }

    public BigDecimal getAreaSqm() {
        return areaSqm;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public Address getLocation() {
        return location;
    }

    public List<Viewing> getViewings() {
        return Collections.unmodifiableList(viewings);
    }
}
