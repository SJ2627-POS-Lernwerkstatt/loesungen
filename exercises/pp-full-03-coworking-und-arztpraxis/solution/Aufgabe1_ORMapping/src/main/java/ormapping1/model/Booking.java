package ormapping1.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.validation.constraints.NotNull;
import org.springframework.data.jpa.domain.AbstractPersistable;

import java.time.LocalDateTime;

/** "end" is a reserved word in H2, hence startsAt/endsAt. */
@Entity
public class Booking extends AbstractPersistable<Long> {

    @NotNull
    @Column(nullable = false)
    private LocalDateTime startsAt;

    @NotNull
    @Column(nullable = false)
    private LocalDateTime endsAt;

    @NotNull
    @ManyToOne
    @JoinColumn(name = "room_id", nullable = false, foreignKey = @ForeignKey(name = "fk_booking_room"))
    private Room room;

    @NotNull
    @ManyToOne
    @JoinColumn(name = "member_id", nullable = false, foreignKey = @ForeignKey(name = "fk_booking_member"))
    private Member member;

    protected Booking() {
    }

    public Booking(LocalDateTime startsAt, LocalDateTime endsAt, Member member) {
        if (startsAt != null && endsAt != null && !endsAt.isAfter(startsAt)) {
            throw new IllegalArgumentException("end " + endsAt + " must be after start " + startsAt);
        }
        this.startsAt = startsAt;
        this.endsAt = endsAt;
        this.member = member;
    }

    /** Only via {@link Room#addBooking}, which keeps both sides in sync. */
    void setRoom(Room room) {
        this.room = room;
    }

    public LocalDateTime getStartsAt() {
        return startsAt;
    }

    public LocalDateTime getEndsAt() {
        return endsAt;
    }

    public Room getRoom() {
        return room;
    }

    public Member getMember() {
        return member;
    }
}
