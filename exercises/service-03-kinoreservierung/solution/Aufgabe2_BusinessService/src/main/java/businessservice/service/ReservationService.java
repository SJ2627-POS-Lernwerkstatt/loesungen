package businessservice.service;

import businessservice.model.Reservation;
import businessservice.model.Screening;
import businessservice.persistence.ReservationRepository;
import businessservice.persistence.ScreeningRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class ReservationService {

    static final int MAX_SEATS_PER_RESERVATION = 8;
    static final int CLOSES_MINUTES_BEFORE_START = 30;
    static final int CANCEL_UNTIL_HOURS_BEFORE_START = 2;

    private final ScreeningRepository screenings;
    private final ReservationRepository reservations;

    public ReservationService(ScreeningRepository screenings, ReservationRepository reservations) {
        this.screenings = screenings;
        this.reservations = reservations;
    }

    public AvailabilityDto availability(long screeningId) {
        Screening screening = screening(screeningId);
        int reserved = reserved(screeningId);
        return new AvailabilityDto(screeningId, screening.movie(), screening.seats(), reserved, screening.seats() - reserved);
    }

    public ReservationDto reserve(long screeningId, String customer, int seats, LocalDateTime now) {
        if (customer == null || customer.isBlank()) {
            throw new IllegalArgumentException("customer is required");
        }
        if (seats < 1 || seats > MAX_SEATS_PER_RESERVATION) {
            throw new IllegalArgumentException("seats must be between 1 and " + MAX_SEATS_PER_RESERVATION + ": " + seats);
        }
        Screening screening = screening(screeningId);
        if (!now.isBefore(screening.start().minusMinutes(CLOSES_MINUTES_BEFORE_START))) {
            throw new ReservationClosedException(screeningId);
        }
        int free = screening.seats() - reserved(screeningId);
        if (seats > free) {
            throw new NotEnoughSeatsException(seats, free);
        }
        Reservation saved = reservations.save(new Reservation(null, screeningId, customer.strip(), seats, now));
        return ReservationDto.from(saved, screening);
    }

    public void cancel(long reservationId, LocalDateTime now) {
        Reservation reservation = reservations.findById(reservationId)
                .orElseThrow(() -> new ReservationNotFoundException(reservationId));
        Screening screening = screening(reservation.screeningId());
        if (!now.isBefore(screening.start().minusHours(CANCEL_UNTIL_HOURS_BEFORE_START))) {
            throw new ReservationClosedException(screening.id());
        }
        reservations.delete(reservation);
    }

    private Screening screening(long id) {
        return screenings.findById(id).orElseThrow(() -> new ScreeningNotFoundException(id));
    }

    private int reserved(long screeningId) {
        return reservations.findByScreeningId(screeningId).stream().mapToInt(Reservation::seats).sum();
    }
}
