package ormapping.model;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorColumn;
import jakarta.persistence.Entity;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import org.springframework.data.jpa.domain.AbstractPersistable;

import java.time.LocalDate;
import java.time.LocalTime;

/** All bookings in one table "booking"; the column booking_type says which subclass a row is. */
@Entity
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "booking_type", length = 10)
@Table(uniqueConstraints = @UniqueConstraint(name = "uk_booking_code", columnNames = "code"))
public abstract class Booking extends AbstractPersistable<Long> {

    @NotNull
    @Column(length = 9, nullable = false)
    private BookingCode code;

    // "day" is a reserved word in H2: the column needs its own name.
    @NotNull
    @Column(name = "booking_day", nullable = false)
    private LocalDate day;

    @NotNull
    @Column(nullable = false)
    private LocalTime startTime;

    @NotNull
    @Positive
    @Column(nullable = false)
    private Integer players;

    @NotNull
    @ManyToOne
    @JoinColumn(name = "room_id", nullable = false, foreignKey = @ForeignKey(name = "fk_booking_room"))
    private Room room;

    protected Booking() {
    }

    protected Booking(BookingCode code, LocalDate day, LocalTime startTime, Integer players, Room room) {
        this.code = code;
        this.day = day;
        this.startTime = startTime;
        this.players = players;
        this.room = room;
    }

    public BookingCode getCode() {
        return code;
    }

    public LocalDate getDay() {
        return day;
    }

    public LocalTime getStartTime() {
        return startTime;
    }

    public Integer getPlayers() {
        return players;
    }

    public Room getRoom() {
        return room;
    }
}
