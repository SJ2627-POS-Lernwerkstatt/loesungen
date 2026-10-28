package ormapping1.model;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.data.jpa.domain.AbstractPersistable;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Entity
@Table(uniqueConstraints = @UniqueConstraint(name = "uk_room_number", columnNames = "number"))
public class Room extends AbstractPersistable<Long> {

    @NotNull
    @Column(name = "number", length = 5, nullable = false)
    private RoomNumber number;

    @NotNull
    @Column(nullable = false)
    private Integer floor;

    @NotNull
    @Column(precision = 6, scale = 2, nullable = false)
    private BigDecimal pricePerNight;

    @Size(max = 200)
    @Column(length = 200)
    private String description;

    @OneToMany(mappedBy = "room", cascade = CascadeType.PERSIST)
    private List<Stay> stays = new ArrayList<>();

    protected Room() {
    }

    public Room(RoomNumber number, Integer floor, BigDecimal pricePerNight, String description) {
        this.number = number;
        this.floor = floor;
        this.pricePerNight = pricePerNight;
        this.description = description;
    }

    public void addStay(Stay stay) {
        stay.setRoom(this);
        stays.add(stay);
    }

    public void removeStay(Stay stay) {
        stays.remove(stay);
        stay.setRoom(null);
    }

    public RoomNumber getNumber() {
        return number;
    }

    public Integer getFloor() {
        return floor;
    }

    public BigDecimal getPricePerNight() {
        return pricePerNight;
    }

    public String getDescription() {
        return description;
    }

    public List<Stay> getStays() {
        return Collections.unmodifiableList(stays);
    }
}
