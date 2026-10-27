package ormapping.grading;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import ormapping.model.Buyer;
import ormapping.model.EmailAddress;
import ormapping.model.Property;
import ormapping.model.Viewing;
import ormapping.persistence.BuyerRepository;
import ormapping.persistence.PropertyRepository;
import ormapping.persistence.ViewingRepository;

import javax.sql.DataSource;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static ormapping.grading.GradingSupport.foreignKeyTable;
import static ormapping.grading.PropertyGradingTest.property;

// Default @DataJpaTest: every test runs in a transaction that is rolled back.
// There are no rejected saves here, so the shared session (and lazy loading) stays alive.
@DataJpaTest
@Transactional
class ViewingGradingTest {

    @Autowired
    private PropertyRepository propertyRepository;

    @Autowired
    private BuyerRepository buyerRepository;

    @Autowired
    private ViewingRepository viewingRepository;

    @Autowired
    private DataSource dataSource;

    @Autowired
    private jakarta.persistence.EntityManager entityManager;

    @BeforeEach
    void clean() {
        viewingRepository.deleteAll();
        buyerRepository.deleteAll();
        propertyRepository.deleteAll();
    }

    @Test
    @DisplayName("Viewing: über die Beziehung speichern und lesen")
    void save_and_read_through_relation() {
        Buyer buyer = new Buyer("Cem Yilmaz", new EmailAddress("cem@example.com"));
        buyerRepository.saveAndFlush(buyer);

        Property property = property("Dachterrasse", "92.00", "520000.00");
        Viewing viewing = new Viewing(LocalDateTime.of(2027, 3, 1, 10, 0), "Erstbesichtigung");
        property.addViewing(viewing);
        buyer.addViewing(viewing);
        propertyRepository.saveAndFlush(property);

        assertThat(viewing.getId()).as("Id des Viewings durch die Kaskade der Property").isNotNull();

        entityManager.clear();
        assertThat(viewingRepository.findById(viewing.getId())).hasValueSatisfying(found -> {
            assertThat(found.getScheduledAt()).isEqualTo(LocalDateTime.of(2027, 3, 1, 10, 0));
            assertThat(found.getNote()).isEqualTo("Erstbesichtigung");
            assertThat(found.getProperty().getTitle()).as("Property über die Beziehung").isEqualTo("Dachterrasse");
            assertThat(found.getBuyer().getName()).as("Buyer über die Beziehung").isEqualTo("Cem Yilmaz");
        });
    }

    @Test
    @DisplayName("Viewing: benannte Fremdschlüssel")
    void named_foreign_keys() throws Exception {
        assertThat(foreignKeyTable(dataSource, "FK_VIEWING_PROPERTY")).as("FK_VIEWING_PROPERTY").hasValue("VIEWING");
        assertThat(foreignKeyTable(dataSource, "FK_VIEWING_BUYER")).as("FK_VIEWING_BUYER").hasValue("VIEWING");
    }
}
