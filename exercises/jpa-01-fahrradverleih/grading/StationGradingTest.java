package ormapping.grading;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import ormapping.model.Station;
import ormapping.persistence.StationRepository;

import static org.assertj.core.api.Assertions.assertThat;
import static ormapping.grading.GradingSupport.assertProtectedNoArgsConstructor;
import static ormapping.grading.GradingSupport.assertRejected;

// Every save runs in its own transaction, so a rejected save does not affect the next check.
@DataJpaTest
@Transactional(propagation = Propagation.NOT_SUPPORTED)
class StationGradingTest {

    @Autowired
    private StationRepository repository;

    @BeforeEach
    void clean() {
        repository.deleteAll();
    }

    @Test
    @DisplayName("Station: speichern und lesen")
    void save_and_read() {
        Station saved = repository.saveAndFlush(new Station("Westbahnhof", "Europaplatz 2", 24));

        assertThat(saved.getId()).as("Id nach dem Speichern").isNotNull();
        assertThat(repository.findById(saved.getId())).hasValueSatisfying(found -> {
            assertThat(found.getName()).isEqualTo("Westbahnhof");
            assertThat(found.getAddress()).isEqualTo("Europaplatz 2");
            assertThat(found.getCapacity()).isEqualTo(24);
        });
    }

    @Test
    @DisplayName("Station: protected Konstruktor ohne Parameter")
    void protected_constructor() throws Exception {
        assertProtectedNoArgsConstructor(Station.class);
    }

    @Test
    @DisplayName("Station: name ist eindeutig")
    void name_unique() {
        repository.saveAndFlush(new Station("Westbahnhof", "Europaplatz 2", 24));

        assertRejected(() -> repository.saveAndFlush(new Station("Westbahnhof", "Felberstraße 1", 10)),
                "zweite Station mit demselben name");
    }

    @Test
    @DisplayName("Station: name höchstens 40 Zeichen")
    void name_length() {
        repository.saveAndFlush(new Station("a".repeat(40), "Europaplatz 2", 24));

        assertRejected(() -> repository.saveAndFlush(new Station("b".repeat(41), "Europaplatz 2", 24)),
                "name mit 41 Zeichen");
    }

    @Test
    @DisplayName("Station: address höchstens 120 Zeichen")
    void address_length() {
        repository.saveAndFlush(new Station("Westbahnhof", "a".repeat(120), 24));

        assertRejected(() -> repository.saveAndFlush(new Station("Praterstern", "b".repeat(121), 24)),
                "address mit 121 Zeichen");
    }

    @Test
    @DisplayName("Station: Pflichtfelder sind nicht null")
    void not_null() {
        assertRejected(() -> repository.saveAndFlush(new Station(null, "Europaplatz 2", 24)), "name ist null");
        assertRejected(() -> repository.saveAndFlush(new Station("Westbahnhof", null, 24)), "address ist null");
        assertRejected(() -> repository.saveAndFlush(new Station("Westbahnhof", "Europaplatz 2", null)),
                "capacity ist null");
    }
}
