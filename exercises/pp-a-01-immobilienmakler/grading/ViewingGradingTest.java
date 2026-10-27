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

@DataJpaTest
@Transactional(propagation = Propagation.NOT_SUPPORTED)
class ViewingGradingTest {

    @Autowired
    private PropertyRepository propertyRepository;

    @Autowired
    private BuyerRepository buyerRepository;

    @Autowired
    private ViewingRepository viewingRepository;

    @Autowired
    private DataSource dataSource;

    @BeforeEach
    void clean() {
        viewingRepository.deleteAll();
        propertyRepository.deleteAll();
        buyerRepository.deleteAll();
    }

    @Test
    @DisplayName("Viewing: über die Beziehungen speichern und lesen")
    void save_and_read_through_relations() {
        Property property = property("Dachterrasse", "92.00", "520000.00");
        Buyer buyer = new Buyer("Cem Yilmaz", new EmailAddress("cem@example.com"));
        Viewing viewing = new Viewing(LocalDateTime.of(2027, 3, 1, 10, 0), "Erstbesichtigung");

        property.addViewing(viewing);
        buyer.addViewing(viewing);
        propertyRepository.saveAndFlush(property);

        assertThat(viewing.getId()).as("Id des Viewings nach cascade PERSIST").isNotNull();
        assertThat(viewingRepository.findById(viewing.getId())).hasValueSatisfying(found -> {
            assertThat(found.getScheduledAt()).isEqualTo(LocalDateTime.of(2027, 3, 1, 10, 0));
            assertThat(found.getNote()).isEqualTo("Erstbesichtigung");
            assertThat(found.getProperty().getTitle()).isEqualTo("Dachterrasse");
            assertThat(found.getBuyer().getName()).isEqualTo("Cem Yilmaz");
        });
        assertThat(propertyRepository.findById(property.getId()).orElseThrow().getViewings())
                .as("Viewings auf der Property").hasSize(1);
    }

    @Test
    @DisplayName("Viewing: benannte Fremdschlüssel")
    void named_foreign_keys() throws Exception {
        assertThat(foreignKeyTable(dataSource, "FK_VIEWING_PROPERTY")).as("FK_VIEWING_PROPERTY").hasValue("VIEWING");
        assertThat(foreignKeyTable(dataSource, "FK_VIEWING_BUYER")).as("FK_VIEWING_BUYER").hasValue("VIEWING");
    }
}
