package restfulapi.service;

import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/** Stub: the controller tests replace it with a mock. */
@Service
public class ConcertService {

    public List<ConcertView> findAll(String artist) {
        return List.of();
    }

    public Optional<ConcertView> findByReference(UUID reference) {
        return Optional.empty();
    }

    public ConcertView create(ConcertCreateCmd concert) {
        throw new UnsupportedOperationException("stub");
    }

    public ConcertView replace(UUID reference, ConcertCreateCmd concert) {
        throw new ConcertNotFoundException(reference);
    }

    public void delete(UUID reference) {
        throw new ConcertNotFoundException(reference);
    }

    public List<TicketView> tickets(UUID reference) {
        throw new ConcertNotFoundException(reference);
    }

    public List<TicketView> order(UUID reference, TicketOrderCmd order) {
        throw new ConcertNotFoundException(reference);
    }

    public void cancelTicket(UUID reference, String ticketNumber) {
        throw new ConcertNotFoundException(reference);
    }
}
