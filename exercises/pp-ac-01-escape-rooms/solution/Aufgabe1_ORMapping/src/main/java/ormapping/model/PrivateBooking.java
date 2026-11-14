package ormapping.model;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.time.LocalTime;

@Entity
@DiscriminatorValue("PRIVATE")
public class PrivateBooking extends Booking {

    // SINGLE_TABLE: company bookings have no contact name, so the column allows null; the rule is @NotNull only.
    @NotNull
    @Size(max = 80)
    @Column(length = 80)
    private String contactName;

    @NotNull
    @Size(max = 20)
    @Column(length = 20)
    private String phone;

    protected PrivateBooking() {
    }

    public PrivateBooking(BookingCode code, LocalDate day, LocalTime startTime, Integer players, Room room,
                          String contactName, String phone) {
        super(code, day, startTime, players, room);
        this.contactName = contactName;
        this.phone = phone;
    }

    public String getContactName() {
        return contactName;
    }

    public String getPhone() {
        return phone;
    }
}
