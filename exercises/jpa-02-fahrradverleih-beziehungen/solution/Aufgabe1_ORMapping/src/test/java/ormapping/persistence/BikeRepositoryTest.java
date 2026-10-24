package ormapping.persistence;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;
import ormapping.model.Bike;
import ormapping.model.BikeType;
import ormapping.model.InventoryNumber;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DataJpaTest
class BikeRepositoryTest {

    @Autowired
    private BikeRepository repository;

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private static Bike bike(String inventoryNumber, BikeType type) {
        return new Bike(InventoryNumber.of(inventoryNumber), "Citybike 3", type, 2024,
                new BigDecimal("649.90"), LocalDate.of(2024, 3, 1), false);
    }

    @Test
    void verify_bike_is_saved_and_read() {
        Bike saved = repository.save(bike("CITY0001", BikeType.CITY));
        entityManager.flush();
        entityManager.clear();

        assertThat(repository.findById(saved.getId())).hasValueSatisfying(found -> {
            assertThat(found.getInventoryNumber()).isEqualTo(new InventoryNumber("CITY", "0001"));
            assertThat(found.getModel()).isEqualTo("Citybike 3");
            assertThat(found.getType()).isEqualTo(BikeType.CITY);
            assertThat(found.getYear()).isEqualTo(2024);
            assertThat(found.getPurchasePrice()).isEqualByComparingTo("649.90");
            assertThat(found.getPurchasedAt()).isEqualTo(LocalDate.of(2024, 3, 1));
            assertThat(found.isElectric()).isFalse();
            assertThat(found.getStation()).isNull();
        });
    }

    @Test
    void verify_type_and_inventory_number_are_stored_as_codes() {
        repository.saveAndFlush(bike("LAST0007", BikeType.CARGO));

        assertThat(jdbcTemplate.queryForObject("select type from bike", String.class)).isEqualTo("L");
        assertThat(jdbcTemplate.queryForObject("select inventory_number from bike", String.class)).isEqualTo("LAST0007");
    }

    @Test
    void verify_inventory_number_is_unique() {
        repository.saveAndFlush(bike("CITY0001", BikeType.CITY));

        assertThatThrownBy(() -> repository.saveAndFlush(bike("CITY0001", BikeType.TREKKING)))
                .isInstanceOf(DataIntegrityViolationException.class);
    }
}
