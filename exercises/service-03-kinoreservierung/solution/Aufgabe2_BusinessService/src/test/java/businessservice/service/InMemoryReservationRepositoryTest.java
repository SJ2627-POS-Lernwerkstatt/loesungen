package businessservice.service;

import businessservice.model.Reservation;
import businessservice.persistence.InMemoryReservationRepository;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

class InMemoryReservationRepositoryTest {

    @Test
    void verify_save_assigns_ids_and_finds_by_screening() {
        InMemoryReservationRepository repository = new InMemoryReservationRepository();
        LocalDateTime now = LocalDateTime.of(2026, 11, 19, 12, 0);

        Reservation a = repository.save(new Reservation(null, 7, "A", 2, now));
        Reservation b = repository.save(new Reservation(null, 7, "B", 1, now));
        repository.save(new Reservation(null, 8, "C", 1, now));

        assertThat(a.id()).isNotEqualTo(b.id());
        assertThat(repository.findByScreeningId(7)).extracting(Reservation::customer).containsExactlyInAnyOrder("A", "B");
        repository.delete(a);
        assertThat(repository.findById(a.id())).isEmpty();
    }
}
