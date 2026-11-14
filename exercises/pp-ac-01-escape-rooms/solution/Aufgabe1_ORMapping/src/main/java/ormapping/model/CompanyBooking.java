package ormapping.model;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.time.LocalTime;

@Entity
@DiscriminatorValue("COMPANY")
public class CompanyBooking extends Booking {

    @NotNull
    @Size(max = 80)
    @Column(length = 80)
    private String companyName;

    /** Optional: not every company uses cost centres. */
    @Size(max = 20)
    @Column(length = 20)
    private String costCenter;

    protected CompanyBooking() {
    }

    public CompanyBooking(BookingCode code, LocalDate day, LocalTime startTime, Integer players, Room room,
                          String companyName, String costCenter) {
        super(code, day, startTime, players, room);
        this.companyName = companyName;
        this.costCenter = costCenter;
    }

    public String getCompanyName() {
        return companyName;
    }

    public String getCostCenter() {
        return costCenter;
    }
}
