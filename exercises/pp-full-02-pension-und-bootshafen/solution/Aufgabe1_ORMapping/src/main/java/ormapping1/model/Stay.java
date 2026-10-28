package ormapping1.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import org.springframework.data.jpa.domain.AbstractPersistable;

import java.time.LocalDate;

/** One booking of a room. "from"/"to" are reserved words in H2, hence arrival/departure. */
@Entity
public class Stay extends AbstractPersistable<Long> {

    @NotNull
    @Column(nullable = false)
    private LocalDate arrival;

    @NotNull
    @Column(nullable = false)
    private LocalDate departure;

    @NotNull
    @Min(1)
    @Column(nullable = false)
    private Integer persons;

    @NotNull
    @ManyToOne
    @JoinColumn(name = "guest_id", nullable = false, foreignKey = @ForeignKey(name = "fk_stay_guest"))
    private Guest guest;

    @NotNull
    @ManyToOne
    @JoinColumn(name = "room_id", nullable = false, foreignKey = @ForeignKey(name = "fk_stay_room"))
    private Room room;

    protected Stay() {
    }

    public Stay(LocalDate arrival, LocalDate departure, Integer persons, Guest guest) {
        if (arrival != null && departure != null && !departure.isAfter(arrival)) {
            throw new IllegalArgumentException("departure " + departure + " must be after arrival " + arrival);
        }
        this.arrival = arrival;
        this.departure = departure;
        this.persons = persons;
        this.guest = guest;
    }

    /** Only via {@link Room#addStay}, which keeps both sides in sync. */
    void setRoom(Room room) {
        this.room = room;
    }

    public LocalDate getArrival() {
        return arrival;
    }

    public LocalDate getDeparture() {
        return departure;
    }

    public Integer getPersons() {
        return persons;
    }

    public Guest getGuest() {
        return guest;
    }

    public Room getRoom() {
        return room;
    }
}
