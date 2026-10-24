package ormapping.grading;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import ormapping.model.Address;
import ormapping.model.Station;
import ormapping.persistence.BikeRepository;
import ormapping.persistence.StationRepository;

import javax.sql.DataSource;

import static org.assertj.core.api.Assertions.assertThat;
import static ormapping.grading.GradingSupport.assertRejected;
import static ormapping.grading.GradingSupport.column;

// Every save runs in its own transaction, so a rejected save does not affect the next check.
@DataJpaTest
@Transactional(propagation = Propagation.NOT_SUPPORTED)
class StationGradingTest {

    private static final Address ADDRESS = new Address("Europaplatz 2", "1150", "Wien");

    @Autowired
    private StationRepository repository;

    @Autowired
    private BikeRepository bikeRepository;

    @Autowired
    private DataSource dataSource;

    @BeforeEach
    void clean() {
        bikeRepository.deleteAll();
        repository.deleteAll();
    }

    @Test
    @DisplayName("Station: speichern und lesen mit Address")
    void save_and_read() {
        Station saved = repository.saveAndFlush(new Station("Westbahnhof", ADDRESS, 24));

        assertThat(repository.findById(saved.getId())).hasValueSatisfying(found -> {
            assertThat(found.getName()).isEqualTo("Westbahnhof");
            assertThat(found.getAddress()).as("address").isEqualTo(ADDRESS);
            assertThat(found.getCapacity()).isEqualTo(24);
        });
    }

    @Test
    @DisplayName("Station: address ist Pflicht")
    void address_required() {
        assertRejected(() -> repository.saveAndFlush(new Station("Westbahnhof", null, 24)), "Station ohne address");
    }

    @Test
    @DisplayName("Address: zip hat 4 bis 5 Zeichen")
    void zip_length() {
        repository.saveAndFlush(new Station("Westbahnhof", new Address("Europaplatz 2", "1150", "Wien"), 24));
        repository.saveAndFlush(new Station("Hauptbahnhof", new Address("Am Hauptbahnhof 1", "10100", "Wien"), 30));

        assertRejected(() -> repository.saveAndFlush(new Station("Praterstern", new Address("Praterstern 1", "102", "Wien"), 10)),
                "zip mit 3 Zeichen");
        assertRejected(() -> repository.saveAndFlush(new Station("Meidling", new Address("Meidlinger Hauptstraße 1", "112000", "Wien"), 10)),
                "zip mit 6 Zeichen");
    }

    @Test
    @DisplayName("Address: Spalten street, zip und city in der Tabelle STATION")
    void address_columns() throws Exception {
        for (String name : new String[] {"STREET", "ZIP", "CITY"}) {
            assertThat(column(dataSource, "STATION", name)).as("Spalte %s in Tabelle STATION", name).isPresent();
        }
    }
}
