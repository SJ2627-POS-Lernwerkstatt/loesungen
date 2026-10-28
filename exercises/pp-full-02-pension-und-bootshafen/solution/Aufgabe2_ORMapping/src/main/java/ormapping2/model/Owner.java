package ormapping2.model;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.OneToMany;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.data.jpa.domain.AbstractPersistable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Entity
public class Owner extends AbstractPersistable<Long> {

    @NotNull
    @Size(max = 80)
    @Column(length = 80, nullable = false)
    private String name;

    @NotNull
    @Valid
    @Embedded
    private Address address;

    @OneToMany(mappedBy = "owner", cascade = CascadeType.PERSIST)
    private List<Boat> boats = new ArrayList<>();

    protected Owner() {
    }

    public Owner(String name, Address address) {
        this.name = name;
        this.address = address;
    }

    public void addBoat(Boat boat) {
        boat.setOwner(this);
        boats.add(boat);
    }

    public String getName() {
        return name;
    }

    public Address getAddress() {
        return address;
    }

    public List<Boat> getBoats() {
        return Collections.unmodifiableList(boats);
    }
}
