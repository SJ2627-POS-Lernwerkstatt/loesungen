package restfulapi.service;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.LocalDate;
import java.time.LocalTime;

/** {@code bookedBy} is the contact name of a private booking or the company name of a company booking. */
public record BookingView(
        String code,
        LocalDate day,
        LocalTime start,
        int players,
        BookingType type,
        @JsonProperty("booked-by") String bookedBy) {
}
