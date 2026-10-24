package ormapping.grading;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import ormapping.model.Address;
import ormapping.model.Bike;
import ormapping.model.BikeType;
import ormapping.model.InventoryNumber;
import ormapping.model.Station;
import ormapping.persistence.BikeRepository;
import ormapping.persistence.StationRepository;

import javax.sql.DataSource;
import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;
import static ormapping.grading.GradingSupport.foreignKeyTable;

// Default @DataJpaTest: every test runs in a transaction that is rolled back.
@DataJpaTest
class RelationGradingTest {

    private static final Address ADDRESS = new Address("Europaplatz 2", "1150", "Wien");

    @Autowired
    private StationRepository stationRepository;

    @Autowired
    private BikeRepository bikeRepository;

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private DataSource dataSource;

    // Other grading classes commit their data; start from empty tables (rolled back afterwards).
    @BeforeEach
    void clean() {
        bikeRepository.deleteAll();
        stationRepository.deleteAll();
        entityManager.flush();
    }

    private static Bike bike(String inventoryNumber) {
        return new Bike(InventoryNumber.of(inventoryNumber), "Citybike 3", BikeType.CITY, 2024,
                new BigDecimal("649.90"), null, false);
    }

    @Test
    @DisplayName("Station und Bikes gemeinsam speichern")
    void save_station_with_bikes() {
        Station station = new Station("Westbahnhof", ADDRESS, 24);
        station.addBike(bike("CITY0001"));
        station.addBike(bike("CITY0002"));
        stationRepository.save(station);
        entityManager.flush();
        entityManager.clear();

        assertThat(bikeRepository.count()).as("Anzahl gespeicherter Bikes nach stationRepository.save(station)").isEqualTo(2);
        Station found = stationRepository.findById(station.getId()).orElseThrow();
        assertThat(found.getBikes()).as("getBikes() nach dem Lesen").hasSize(2)
                .allSatisfy(b -> assertThat(b.getStation()).as("getStation() eines Bikes").isEqualTo(found));
    }

    @Test
    @DisplayName("addBike setzt beide Seiten")
    void add_bike_sets_both_sides() {
        Station station = new Station("Westbahnhof", ADDRESS, 24);
        Bike bike = bike("CITY0001");

        station.addBike(bike);

        assertThat(station.getBikes()).as("station.getBikes()").containsExactly(bike);
        assertThat(bike.getStation()).as("bike.getStation()").isSameAs(station);
    }

    @Test
    @DisplayName("getBikes lässt sich von außen nicht ändern")
    void bikes_encapsulated() {
        Station station = new Station("Westbahnhof", ADDRESS, 24);

        catchThrowable(() -> station.getBikes().add(bike("CITY0001")));

        assertThat(station.getBikes()).as("getBikes().add(...) darf die Liste der Station nicht ändern").isEmpty();
    }

    @Test
    @DisplayName("removeBike: das Bike bleibt erhalten")
    void remove_bike_keeps_bike() {
        Station station = new Station("Westbahnhof", ADDRESS, 24);
        Bike bike = bike("CITY0001");
        station.addBike(bike);
        stationRepository.save(station);
        bikeRepository.save(bike);
        entityManager.flush();

        station.removeBike(bike);
        entityManager.flush();
        entityManager.clear();

        assertThat(bikeRepository.findById(bike.getId())).as("Bike nach removeBike")
                .hasValueSatisfying(b -> assertThat(b.getStation()).as("getStation() nach removeBike").isNull());
        assertThat(stationRepository.findById(station.getId()).orElseThrow().getBikes()).as("getBikes() nach removeBike").isEmpty();
    }

    @Test
    @DisplayName("Bike ohne Station speichern")
    void bike_without_station() {
        Bike saved = bikeRepository.saveAndFlush(bike("CITY0001"));
        entityManager.clear();

        assertThat(bikeRepository.findById(saved.getId())).as("Bike ohne Station")
                .hasValueSatisfying(b -> assertThat(b.getStation()).isNull());
    }

    @Test
    @DisplayName("Fremdschlüssel fk_bike_station")
    void foreign_key_name() throws Exception {
        assertThat(foreignKeyTable(dataSource, "FK_BIKE_STATION")).as("Fremdschlüssel FK_BIKE_STATION").hasValue("BIKE");
    }
}
