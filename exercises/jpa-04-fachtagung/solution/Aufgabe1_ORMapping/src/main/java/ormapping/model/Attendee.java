package ormapping.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.validation.constraints.NotNull;

@Entity
public class Attendee extends PersonRole {

    @NotNull
    @Column(length = 9, unique = true)
    private TicketNumber ticketNumber;

    protected Attendee() {
    }

    public Attendee(Person person, TicketNumber ticketNumber) {
        super(person);
        this.ticketNumber = ticketNumber;
    }

    public TicketNumber getTicketNumber() {
        return ticketNumber;
    }
}
