package businessservice.service;

import businessservice.model.Reservation;
import businessservice.model.Screening;

import java.time.LocalDateTime;

public record ReservationDto(long id, String movie, String hall, LocalDateTime start, String customer, int seats) {

    static ReservationDto from(Reservation reservation, Screening screening) {
        return new ReservationDto(reservation.id(), screening.movie(), screening.hall(), screening.start(),
                reservation.customer(), reservation.seats());
    }
}
