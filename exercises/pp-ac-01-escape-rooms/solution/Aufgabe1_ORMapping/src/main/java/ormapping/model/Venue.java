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
public class Venue extends AbstractPersistable<Long> {

    @NotNull
    @Size(max = 60)
    @Column(length = 60, nullable = false, unique = true)
    private String name;

    @NotNull
    @Valid
    @Embedded
    private Address address;

    @OneToMany(mappedBy = "venue", cascade = CascadeType.PERSIST)
    private List<Room> rooms = new ArrayList<>();

    protected Venue() {
    }

    public Venue(String name, Address address) {
        this.name = name;
        this.address = address;
    }

    public void addRoom(Room room) {
        room.setVenue(this);
        rooms.add(room);
    }

    public void removeRoom(Room room) {
        rooms.remove(room);
        room.setVenue(null);
    }

    public String getName() {
        return name;
    }

    public Address getAddress() {
        return address;
    }

    public List<Room> getRooms() {
        return Collections.unmodifiableList(rooms);
    }
}
