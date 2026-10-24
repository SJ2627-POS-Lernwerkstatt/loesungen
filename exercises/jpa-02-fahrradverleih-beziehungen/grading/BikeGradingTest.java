package ormapping.grading;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import ormapping.model.Bike;
import ormapping.model.BikeType;
import ormapping.model.BikeTypeConverter;
import ormapping.model.InventoryNumber;
import ormapping.persistence.BikeRepository;

import javax.sql.DataSource;
import java.math.BigDecimal;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;
import static ormapping.grading.GradingSupport.assertRejected;
import static ormapping.grading.GradingSupport.firstValue;

// Every save runs in its own transaction, so a rejected save does not affect the next check.
@DataJpaTest
@Transactional(propagation = Propagation.NOT_SUPPORTED)
class BikeGradingTest {

    private static final BigDecimal PRICE = new BigDecimal("649.90");

    @Autowired
    private BikeRepository repository;

    @Autowired
    private DataSource dataSource;

    @BeforeEach
    void clean() {
        repository.deleteAll();
    }

    private static Bike bike(String inventoryNumber, BikeType type) {
        return new Bike(InventoryNumber.of(inventoryNumber), "Citybike 3", type, 2024, PRICE, LocalDate.of(2024, 3, 1), false);
    }

    @Test
    @DisplayName("Bike: speichern und lesen")
    void save_and_read() {
        Bike saved = repository.saveAndFlush(new Bike(InventoryNumber.of("EBIK0007"), "E-Bike 7", BikeType.TREKKING,
                2025, new BigDecimal("2499.50"), null, true));

        assertThat(repository.findById(saved.getId())).hasValueSatisfying(found -> {
            assertThat(found.getInventoryNumber()).as("inventoryNumber").isEqualTo(new InventoryNumber("EBIK", "0007"));
            assertThat(found.getModel()).isEqualTo("E-Bike 7");
            assertThat(found.getType()).as("type").isEqualTo(BikeType.TREKKING);
            assertThat(found.getYear()).isEqualTo(2025);
            assertThat(found.getPurchasePrice()).isEqualByComparingTo("2499.50");
            assertThat(found.getPurchasedAt()).isNull();
            assertThat(found.isElectric()).isTrue();
        });
    }

    @Test
    @DisplayName("Bike: type wird als Code gespeichert")
    void type_stored_as_code() throws Exception {
        repository.saveAndFlush(bike("LAST0001", BikeType.CARGO));

        assertThat(firstValue(dataSource, "BIKE", "TYPE")).as("Wert der Spalte TYPE für CARGO").hasValue("L");
    }

    @Test
    @DisplayName("Bike: type ist Pflicht")
    void type_required() {
        assertRejected(() -> repository.saveAndFlush(bike("CITY0001", null)), "Bike ohne type");
    }

    @Test
    @DisplayName("BikeTypeConverter: null-sicher")
    void converter_null_safe() {
        BikeTypeConverter converter = new BikeTypeConverter();

        assertThat(catchThrowable(() -> assertThat(converter.convertToDatabaseColumn(null)).isNull()))
                .as("convertToDatabaseColumn(null) muss null liefern").isNull();
        assertThat(catchThrowable(() -> assertThat(converter.convertToEntityAttribute(null)).isNull()))
                .as("convertToEntityAttribute(null) muss null liefern").isNull();
        assertThat(converter.convertToDatabaseColumn(BikeType.MOUNTAIN)).as("Code für MOUNTAIN").isEqualTo("M");
        assertThat(converter.convertToEntityAttribute("T")).as("BikeType für T").isEqualTo(BikeType.TREKKING);
    }

    @Test
    @DisplayName("Bike: inventoryNumber in einer Spalte")
    void inventory_number_one_column() throws Exception {
        repository.saveAndFlush(bike("CITY0042", BikeType.CITY));

        assertThat(firstValue(dataSource, "BIKE", "INVENTORY_NUMBER")).as("Wert der Spalte INVENTORY_NUMBER").hasValue("CITY0042");
    }
}
