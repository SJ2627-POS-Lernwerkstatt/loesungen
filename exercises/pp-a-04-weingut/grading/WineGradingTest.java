package ormapping.grading;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import ormapping.model.Wine;
import ormapping.persistence.WineRepository;

import javax.sql.DataSource;
import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static ormapping.grading.GradingSupport.assertProtectedNoArgsConstructor;
import static ormapping.grading.GradingSupport.assertRejected;
import static ormapping.grading.GradingSupport.column;

// Every save runs in its own transaction, so a rejected save does not affect the next check.
@DataJpaTest
@Transactional(propagation = Propagation.NOT_SUPPORTED)
class WineGradingTest {

    @Autowired
    private WineRepository repository;

    @Autowired
    private DataSource dataSource;

    @BeforeEach
    void clean() {
        repository.deleteAll();
    }

    static Wine wine(String name, int vintage, String price, int quantity) {
        return new Wine(name, vintage, new BigDecimal(price), quantity);
    }

    @Test
    @DisplayName("Wine: speichern und lesen")
    void save_and_read() {
        Wine saved = repository.saveAndFlush(wine("Riesling", 2022, "18.00", 40));

        assertThat(saved.getId()).as("Id nach dem Speichern").isNotNull();
        assertThat(repository.findById(saved.getId())).hasValueSatisfying(found -> {
            assertThat(found.getName()).isEqualTo("Riesling");
            assertThat(found.getVintage()).isEqualTo(2022);
            assertThat(found.getPricePerBottle()).isEqualByComparingTo("18.00");
            assertThat(found.getQuantity()).isEqualTo(40);
        });
    }

    @Test
    @DisplayName("Wine: protected Konstruktor ohne Parameter")
    void protected_constructor() throws Exception {
        assertProtectedNoArgsConstructor(Wine.class);
    }

    @Test
    @DisplayName("Wine: pricePerBottle mit Precision 6 und Scale 2")
    void price_precision() throws Exception {
        assertThat(column(dataSource, "WINE", "PRICE_PER_BOTTLE")).hasValueSatisfying(c -> {
            assertThat(c.precision()).as("Precision").isEqualTo(6);
            assertThat(c.scale()).as("Scale").isEqualTo(2);
        });
    }

    @Test
    @DisplayName("Wine: vintage und quantity sind Pflicht")
    void not_null() {
        assertRejected(() -> repository.saveAndFlush(
                        new Wine("Riesling", null, new BigDecimal("18.00"), 40)),
                "vintage ist null");
        assertRejected(() -> repository.saveAndFlush(
                        new Wine("Riesling", 2022, new BigDecimal("18.00"), null)),
                "quantity ist null");
    }
}
