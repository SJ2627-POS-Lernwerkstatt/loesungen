package ormapping.persistence;

import jakarta.validation.ConstraintViolationException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import ormapping.model.Address;
import ormapping.model.Bike;
import ormapping.model.BikeType;
import ormapping.model.InventoryNumber;
import ormapping.model.Station;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DataJpaTest
class StationRepositoryTest {

    private static final Address ADDRESS = new Address("Spengergasse 20", "1050", "Wien");

    @Autowired
    private StationRepository stationRepository;

    @Autowired
    private BikeRepository bikeRepository;

    @Autowired
    private TestEntityManager entityManager;

    private static Bike bike(String inventoryNumber) {
        return new Bike(InventoryNumber.of(inventoryNumber), "Citybike 3", BikeType.CITY, 2024,
                new BigDecimal("649.90"), null, false);
    }

    @Test
    void verify_station_with_address_is_saved_and_read() {
        Station saved = stationRepository.save(new Station("Westbahnhof", ADDRESS, 20));
        entityManager.flush();
        entityManager.clear();

        assertThat(stationRepository.findById(saved.getId())).hasValueSatisfying(found -> {
            assertThat(found.getName()).isEqualTo("Westbahnhof");
            assertThat(found.getAddress()).isEqualTo(ADDRESS);
            assertThat(found.getCapacity()).isEqualTo(20);
        });
    }

    @Test
    void verify_zip_with_six_characters_is_rejected() {
        Station station = new Station("Westbahnhof", new Address("Spengergasse 20", "105000", "Wien"), 20);

        assertThatThrownBy(() -> stationRepository.saveAndFlush(station))
                .isInstanceOf(ConstraintViolationException.class);
    }

    @Test
    void verify_bikes_are_saved_with_station() {
        Station station = new Station("Westbahnhof", ADDRESS, 20);
        station.addBike(bike("CITY0001"));
        station.addBike(bike("CITY0002"));
        stationRepository.save(station);
        entityManager.flush();
        entityManager.clear();

        Station found = stationRepository.findById(station.getId()).orElseThrow();
        assertThat(found.getBikes())
                .hasSize(2)
                .allSatisfy(b -> assertThat(b.getStation().getId()).isEqualTo(station.getId()));
    }

    @Test
    void verify_removed_bike_is_kept() {
        Station station = new Station("Westbahnhof", ADDRESS, 20);
        Bike bike = bike("CITY0001");
        station.addBike(bike);
        stationRepository.save(station);
        entityManager.flush();

        station.removeBike(bike);
        entityManager.flush();
        entityManager.clear();

        assertThat(bikeRepository.findById(bike.getId()))
                .hasValueSatisfying(b -> assertThat(b.getStation()).isNull());
        assertThat(stationRepository.findById(station.getId()).orElseThrow().getBikes()).isEmpty();
    }
}
