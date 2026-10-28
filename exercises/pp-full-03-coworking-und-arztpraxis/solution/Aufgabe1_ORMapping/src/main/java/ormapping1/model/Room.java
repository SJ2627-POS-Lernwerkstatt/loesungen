package ormapping1.model;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import org.springframework.data.jpa.domain.AbstractPersistable;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Entity
@Table(uniqueConstraints = @UniqueConstraint(name = "uk_room_name", columnNames = "name"))
public class Room extends AbstractPersistable<Long> {

    @NotNull
    @Size(max = 40)
    @Column(name = "name", length = 40, nullable = false)
    private String name;

    @NotNull
    @Positive
    @Column(nullable = false)
    private Integer capacity;

    @NotNull
    @Column(precision = 6, scale = 2, nullable = false)
    private BigDecimal pricePerHour;

    @OneToMany(mappedBy = "room", cascade = CascadeType.PERSIST)
    private List<Booking> bookings = new ArrayList<>();

    protected Room() {
    }

    public Room(String name, Integer capacity, BigDecimal pricePerHour) {
        this.name = name;
        this.capacity = capacity;
        this.pricePerHour = pricePerHour;
    }

    public void addBooking(Booking booking) {
        booking.setRoom(this);
        bookings.add(booking);
    }

    public void removeBooking(Booking booking) {
        bookings.remove(booking);
        booking.setRoom(null);
    }

    public String getName() {
        return name;
    }

    public Integer getCapacity() {
        return capacity;
    }

    public BigDecimal getPricePerHour() {
        return pricePerHour;
    }

    public List<Booking> getBookings() {
        return Collections.unmodifiableList(bookings);
    }
}
