package ormapping.grading;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import ormapping.model.Bike;
import ormapping.persistence.BikeRepository;

import javax.sql.DataSource;
import java.math.BigDecimal;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static ormapping.grading.GradingSupport.assertProtectedNoArgsConstructor;
import static ormapping.grading.GradingSupport.assertRejected;
import static ormapping.grading.GradingSupport.column;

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

    private static Bike bike(String inventoryNumber, String model) {
        return new Bike(inventoryNumber, model, 2024, PRICE, LocalDate.of(2024, 3, 1), false);
    }

    @Test
    @DisplayName("Bike: speichern und lesen")
    void save_and_read() {
        Bike saved = repository.saveAndFlush(new Bike("EBIKE007", "E-Bike 7", 2025, new BigDecimal("2499.50"), null, true));

        assertThat(saved.getId()).as("Id nach dem Speichern").isNotNull();
        assertThat(repository.findById(saved.getId())).hasValueSatisfying(found -> {
            assertThat(found.getInventoryNumber()).isEqualTo("EBIKE007");
            assertThat(found.getModel()).isEqualTo("E-Bike 7");
            assertThat(found.getYear()).isEqualTo(2025);
            assertThat(found.getPurchasePrice()).isEqualByComparingTo("2499.50");
            assertThat(found.getPurchasedAt()).as("purchasedAt darf null sein").isNull();
            assertThat(found.isElectric()).isTrue();
        });
    }

    @Test
    @DisplayName("Bike: protected Konstruktor ohne Parameter")
    void protected_constructor() throws Exception {
        assertProtectedNoArgsConstructor(Bike.class);
    }

    @Test
    @DisplayName("Bike: inventoryNumber ist eindeutig")
    void inventory_number_unique() {
        repository.saveAndFlush(bike("CITY0001", "Citybike 3"));

        assertRejected(() -> repository.saveAndFlush(bike("CITY0001", "Citybike 4")),
                "zweites Bike mit derselben inventoryNumber");
    }

    @Test
    @DisplayName("Bike: inventoryNumber hat genau 8 Zeichen")
    void inventory_number_length() {
        repository.saveAndFlush(bike("CITY0001", "Citybike 3"));

        assertRejected(() -> repository.saveAndFlush(bike("CITY002", "Citybike 3")), "inventoryNumber mit 7 Zeichen");
        assertRejected(() -> repository.saveAndFlush(bike("CITY00003", "Citybike 3")), "inventoryNumber mit 9 Zeichen");
    }

    @Test
    @DisplayName("Bike: model höchstens 64 Zeichen")
    void model_length() {
        repository.saveAndFlush(bike("CITY0001", "a".repeat(64)));

        assertRejected(() -> repository.saveAndFlush(bike("CITY0002", "b".repeat(65))), "model mit 65 Zeichen");
    }

    @Test
    @DisplayName("Bike: Pflichtfelder sind nicht null")
    void not_null() {
        assertRejected(() -> repository.saveAndFlush(new Bike(null, "Citybike 3", 2024, PRICE, null, false)),
                "inventoryNumber ist null");
        assertRejected(() -> repository.saveAndFlush(new Bike("CITY0001", null, 2024, PRICE, null, false)),
                "model ist null");
        assertRejected(() -> repository.saveAndFlush(new Bike("CITY0001", "Citybike 3", null, PRICE, null, false)),
                "year ist null");
        assertRejected(() -> repository.saveAndFlush(new Bike("CITY0001", "Citybike 3", 2024, null, null, false)),
                "purchasePrice ist null");
    }

    @Test
    @DisplayName("Bike: Spalte build_year")
    void build_year_column() throws Exception {
        assertThat(column(dataSource, "BIKE", "BUILD_YEAR")).as("Spalte BUILD_YEAR in Tabelle BIKE").isPresent();
    }

    @Test
    @DisplayName("Bike: purchasePrice mit Precision 7 und Scale 2")
    void purchase_price_precision() throws Exception {
        assertThat(column(dataSource, "BIKE", "PURCHASE_PRICE")).hasValueSatisfying(c -> {
            assertThat(c.precision()).as("Precision").isEqualTo(7);
            assertThat(c.scale()).as("Scale").isEqualTo(2);
        });
    }
}
