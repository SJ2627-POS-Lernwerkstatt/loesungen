package businessservice.persistence;

import businessservice.model.Reservation;

import java.util.List;
import java.util.Optional;

public interface ReservationRepository {

    List<Reservation> findByScreeningId(long screeningId);

    Optional<Reservation> findById(long id);

    Reservation save(Reservation reservation);

    void delete(Reservation reservation);
}
