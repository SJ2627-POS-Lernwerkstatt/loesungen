package businessservice.persistence;

import businessservice.model.Reservation;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Repository
public class InMemoryReservationRepository implements ReservationRepository {

    private final Map<Long, Reservation> reservations = new ConcurrentHashMap<>();
    private final AtomicLong nextId = new AtomicLong(1);

    @Override
    public List<Reservation> findByScreeningId(long screeningId) {
        return reservations.values().stream().filter(r -> r.screeningId() == screeningId).toList();
    }

    @Override
    public Optional<Reservation> findById(long id) {
        return Optional.ofNullable(reservations.get(id));
    }

    @Override
    public Reservation save(Reservation reservation) {
        Reservation saved = reservation.id() == null ? reservation.withId(nextId.getAndIncrement()) : reservation;
        reservations.put(saved.id(), saved);
        return saved;
    }

    @Override
    public void delete(Reservation reservation) {
        reservations.remove(reservation.id());
    }
}
