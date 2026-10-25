package ormapping.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.validation.constraints.NotNull;
import org.springframework.data.jpa.domain.AbstractPersistable;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

@Entity
public class TimeSlot extends AbstractPersistable<Long> {

    // day, from and to are reserved words in H2.
    @NotNull
    @Column(name = "slot_day", nullable = false)
    private LocalDate day;

    @NotNull
    @Column(name = "time_from", nullable = false)
    private LocalTime from;

    @NotNull
    @Column(name = "time_to", nullable = false)
    private LocalTime to;

    @NotNull
    @ManyToOne
    @JoinColumn(name = "event_id", nullable = false, foreignKey = @ForeignKey(name = "fk_time_slot_event"))
    private ConferenceEvent event;

    @ManyToMany
    @JoinTable(name = "slot_attendees",
            joinColumns = @JoinColumn(name = "slot_id"),
            inverseJoinColumns = @JoinColumn(name = "attendee_id"))
    private Set<Attendee> attendees = new HashSet<>();

    protected TimeSlot() {
    }

    public TimeSlot(LocalDate day, LocalTime from, LocalTime to) {
        this.day = day;
        this.from = from;
        this.to = to;
    }

    public LocalDate getDay() {
        return day;
    }

    public LocalTime getFrom() {
        return from;
    }

    public LocalTime getTo() {
        return to;
    }

    public ConferenceEvent getEvent() {
        return event;
    }

    void setEvent(ConferenceEvent event) {
        this.event = event;
    }

    public Set<Attendee> getAttendees() {
        return Collections.unmodifiableSet(attendees);
    }

    public void addAttendee(Attendee attendee) {
        attendees.add(attendee);
    }

    public void removeAttendee(Attendee attendee) {
        attendees.remove(attendee);
    }
}
