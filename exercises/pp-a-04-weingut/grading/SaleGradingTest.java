package ormapping.grading;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import ormapping.model.Sale;
import ormapping.model.Wine;
import ormapping.persistence.SaleRepository;
import ormapping.persistence.WineRepository;

import javax.sql.DataSource;
import java.math.BigDecimal;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static ormapping.grading.GradingSupport.assertProtectedNoArgsConstructor;
import static ormapping.grading.GradingSupport.assertRejected;
import static ormapping.grading.GradingSupport.foreignKeyTable;
import static ormapping.grading.WineGradingTest.wine;

@DataJpaTest
@Transactional(propagation = Propagation.NOT_SUPPORTED)
class SaleGradingTest {

    @Autowired
    private SaleRepository repository;

    @Autowired
    private WineRepository wineRepository;

    @Autowired
    private DataSource dataSource;

    @BeforeEach
    void clean() {
        repository.deleteAll();
        wineRepository.deleteAll();
    }

    @Test
    @DisplayName("Sale: speichern und lesen")
    void save_and_read() {
        Wine riesling = wineRepository.saveAndFlush(wine("Riesling", 2022, "18.00", 40));
        Sale saved = repository.saveAndFlush(
                new Sale(LocalDate.of(2027, 3, 1), 6, new BigDecimal("18.00"), riesling));

        assertThat(saved.getId()).as("Id nach dem Speichern").isNotNull();
        assertThat(repository.findById(saved.getId())).hasValueSatisfying(found -> {
            assertThat(found.getSoldAt()).isEqualTo(LocalDate.of(2027, 3, 1));
            assertThat(found.getBottles()).isEqualTo(6);
            assertThat(found.getPricePerBottle()).isEqualByComparingTo("18.00");
            assertThat(found.getWine().getName()).as("Wine über die Beziehung").isEqualTo("Riesling");
        });
    }

    @Test
    @DisplayName("Sale: protected Konstruktor ohne Parameter")
    void protected_constructor() throws Exception {
        assertProtectedNoArgsConstructor(Sale.class);
    }

    @Test
    @DisplayName("Sale: bottles sind Pflicht")
    void bottles_required() {
        Wine riesling = wineRepository.saveAndFlush(wine("Riesling", 2022, "18.00", 40));

        assertRejected(() -> repository.saveAndFlush(
                        new Sale(LocalDate.of(2027, 3, 1), null, new BigDecimal("18.00"), riesling)),
                "bottles ist null");
    }

    @Test
    @DisplayName("Sale: benannter Fremdschlüssel fk_sale_wine")
    void named_foreign_key() throws Exception {
        assertThat(foreignKeyTable(dataSource, "FK_SALE_WINE")).as("FK_SALE_WINE").hasValue("SALE");
    }
}
