package ormapping.model;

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
public class Station extends AbstractPersistable<Long> {

    @NotNull
    @Size(max = 40)
    @Column(length = 40, nullable = false, unique = true)
    private String name;

    @NotNull
    @Valid
    @Embedded
    private Address address;

    @NotNull
    @Column(nullable = false)
    private Integer capacity;

    // No orphanRemoval: a bike that leaves the station is rented, not deleted.
    @OneToMany(mappedBy = "station", cascade = CascadeType.PERSIST)
    private List<Bike> bikes = new ArrayList<>();

    protected Station() {
    }

    public Station(String name, Address address, Integer capacity) {
        this.name = name;
        this.address = address;
        this.capacity = capacity;
    }

    public String getName() {
        return name;
    }

    public Address getAddress() {
        return address;
    }

    public Integer getCapacity() {
        return capacity;
    }

    public List<Bike> getBikes() {
        return Collections.unmodifiableList(bikes);
    }

    public void addBike(Bike bike) {
        bikes.add(bike);
        bike.setStation(this);
    }

    public void removeBike(Bike bike) {
        bikes.remove(bike);
        bike.setStation(null);
    }
}
