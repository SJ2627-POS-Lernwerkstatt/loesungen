package ormapping.grading;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import ormapping.model.Sale;
import ormapping.model.StockRow;
import ormapping.model.Wine;
import ormapping.persistence.SaleRepository;
import ormapping.persistence.WineRepository;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static ormapping.grading.WineGradingTest.wine;

// The JPQL queries read committed rows; every save runs in its own transaction.
@DataJpaTest
@Transactional(propagation = Propagation.NOT_SUPPORTED)
class QueryGradingTest {

    @Autowired
    private WineRepository wineRepository;

    @Autowired
    private SaleRepository saleRepository;

    @BeforeEach
    void clean() {
        saleRepository.deleteAll();
        wineRepository.deleteAll();
    }

    private void standardData() {
        Wine grüner = wineRepository.saveAndFlush(wine("Grüner Veltliner", 2023, "12.50", 100));
        Wine riesling = wineRepository.saveAndFlush(wine("Riesling", 2022, "18.00", 40));

        saleRepository.saveAndFlush(new Sale(LocalDate.of(2027, 3, 1), 6, new BigDecimal("18.00"), riesling));
        saleRepository.saveAndFlush(new Sale(LocalDate.of(2027, 3, 2), 12, new BigDecimal("22.00"), riesling));
        saleRepository.saveAndFlush(new Sale(LocalDate.of(2027, 3, 3), 4, new BigDecimal("12.50"), grüner));
    }

    @Test
    @DisplayName("SaleRepository: totalBottles ohne Zeilen")
    void total_bottles_empty() {
        assertThat(saleRepository.totalBottles()).as("sum über keine Zeilen").isNull();
    }

    @Test
    @DisplayName("SaleRepository: totalBottles zählt alle Flaschen")
    void total_bottles_sum() {
        standardData();

        assertThat(saleRepository.totalBottles()).as("6 + 12 + 4 Flaschen").isEqualTo(22L);
    }

    @Test
    @DisplayName("WineRepository: stockRows als Projektion")
    void stock_projection() {
        standardData();

        assertThat(wineRepository.stockRows()).hasSize(2)
                .anySatisfy(row -> {
                    assertThat(row.name()).isEqualTo("Grüner Veltliner");
                    assertThat(row.totalValue()).isEqualByComparingTo("1250.00");
                })
                .anySatisfy(row -> {
                    assertThat(row.name()).isEqualTo("Riesling");
                    assertThat(row.totalValue()).isEqualByComparingTo("720.00");
                });
    }

    @Test
    @DisplayName("SaleRepository: averagePriceByVintage nur ein Jahrgang")
    void average_price_by_vintage() {
        standardData();

        assertThat(saleRepository.averagePriceByVintage(2022)).as("Durchschnitt 2022: (18 + 22) / 2").isEqualTo(20.0);
        assertThat(saleRepository.averagePriceByVintage(2023)).as("Durchschnitt 2023").isEqualTo(12.5);
        assertThat(saleRepository.averagePriceByVintage(2021)).as("Jahrgang ohne Verkäufe").isNull();
    }
}
