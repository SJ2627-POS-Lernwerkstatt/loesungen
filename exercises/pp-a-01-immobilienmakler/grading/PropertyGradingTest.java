package ormapping.grading;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import ormapping.model.Address;
import ormapping.model.Property;
import ormapping.model.Viewing;
import ormapping.persistence.PropertyRepository;
import ormapping.persistence.ViewingRepository;

import javax.sql.DataSource;
import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static ormapping.grading.GradingSupport.assertProtectedNoArgsConstructor;
import static ormapping.grading.GradingSupport.assertRejected;
import static ormapping.grading.GradingSupport.column;

// Every save runs in its own transaction, so a rejected save does not affect the next check.
@DataJpaTest
@Transactional(propagation = Propagation.NOT_SUPPORTED)
class PropertyGradingTest {

    static final Address VIENNA = new Address("Lindengasse 8", "1050", "Wien");

    @Autowired
    private PropertyRepository repository;

    @Autowired
    private ViewingRepository viewingRepository;

    @Autowired
    private DataSource dataSource;

    @BeforeEach
    void clean() {
        viewingRepository.deleteAll();
        repository.deleteAll();
    }

    static Property property(String title, String areaSqm, String price) {
        return new Property(title, new BigDecimal(areaSqm), new BigDecimal(price), VIENNA);
    }

    @Test
    @DisplayName("Property: speichern und lesen")
    void save_and_read() {
        Property saved = repository.saveAndFlush(property("Altbau mit Parkett", "84.50", "650000.00"));

        assertThat(saved.getId()).as("Id nach dem Speichern").isNotNull();
        assertThat(repository.findById(saved.getId())).hasValueSatisfying(found -> {
            assertThat(found.getTitle()).isEqualTo("Altbau mit Parkett");
            assertThat(found.getAreaSqm()).isEqualByComparingTo("84.50");
            assertThat(found.getPrice()).isEqualByComparingTo("650000.00");
            assertThat(found.getLocation().street()).isEqualTo("Lindengasse 8");
            assertThat(found.getLocation().zip()).isEqualTo("1050");
            assertThat(found.getLocation().city()).isEqualTo("Wien");
        });
    }

    @Test
    @DisplayName("Property: protected Konstruktor ohne Parameter")
    void protected_constructor() throws Exception {
        assertProtectedNoArgsConstructor(Property.class);
    }

    @Test
    @DisplayName("Property: areaSqm mit Precision 6 und Scale 2")
    void area_precision() throws Exception {
        assertThat(column(dataSource, "PROPERTY", "AREA_SQM")).hasValueSatisfying(c -> {
            assertThat(c.precision()).as("Precision").isEqualTo(6);
            assertThat(c.scale()).as("Scale").isEqualTo(2);
        });
    }

    @Test
    @DisplayName("Property: price mit Precision 10 und Scale 2")
    void price_precision() throws Exception {
        assertThat(column(dataSource, "PROPERTY", "PRICE")).hasValueSatisfying(c -> {
            assertThat(c.precision()).as("Precision").isEqualTo(10);
            assertThat(c.scale()).as("Scale").isEqualTo(2);
        });
    }

    @Test
    @DisplayName("Property: eingebettete Adresse ist Pflicht")
    void address_required() {
        assertRejected(() -> repository.saveAndFlush(
                        new Property("Ohne Lage", new BigDecimal("50.00"), new BigDecimal("1000.00"), null)),
                "Property ohne location");
        assertRejected(() -> repository.saveAndFlush(
                        new Property("Ohne Ort", new BigDecimal("50.00"), new BigDecimal("1000.00"),
                                new Address("Ohne Ort", "1050", null))),
                "Address ohne city");
    }

    @Test
    @DisplayName("Property: Pflichtfelder sind nicht null")
    void not_null() {
        assertRejected(() -> repository.saveAndFlush(
                        new Property(null, new BigDecimal("50.00"), new BigDecimal("1000.00"), VIENNA)),
                "title ist null");
        assertRejected(() -> repository.saveAndFlush(
                        new Property("Gartenwohnung", null, new BigDecimal("1000.00"), VIENNA)),
                "areaSqm ist null");
        assertRejected(() -> repository.saveAndFlush(
                        new Property("Gartenwohnung", new BigDecimal("50.00"), null, VIENNA)),
                "price ist null");
    }

    @Test
    @DisplayName("PropertyRepository: findByAreaSqmGreaterThan")
    void derived_query() {
        repository.saveAndFlush(property("Kleine Wohnung", "50.00", "300000.00"));
        repository.saveAndFlush(property("Großes Penthouse", "120.00", "900000.00"));

        assertThat(repository.findByAreaSqmGreaterThan(new BigDecimal("100")))
                .extracting(Property::getTitle).containsExactly("Großes Penthouse");
    }
}
