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
import ormapping.model.Viewing;
import ormapping.persistence.BuyerRepository;
import ormapping.persistence.ViewingRepository;

import javax.sql.DataSource;

import static org.assertj.core.api.Assertions.assertThat;
import static ormapping.grading.GradingSupport.assertProtectedNoArgsConstructor;
import static ormapping.grading.GradingSupport.assertRejected;
import static ormapping.grading.GradingSupport.firstValue;

@DataJpaTest
@Transactional(propagation = Propagation.NOT_SUPPORTED)
class BuyerGradingTest {

    @Autowired
    private BuyerRepository repository;

    @Autowired
    private ViewingRepository viewingRepository;

    @Autowired
    private DataSource dataSource;

    @BeforeEach
    void clean() {
        viewingRepository.deleteAll();
        repository.deleteAll();
    }

    static Buyer buyer(String name, String email) {
        return new Buyer(name, email == null ? null : new EmailAddress(email));
    }

    @Test
    @DisplayName("Buyer: speichern und lesen")
    void save_and_read() {
        Buyer saved = repository.saveAndFlush(buyer("Anna Berger", "anna@example.com"));

        assertThat(saved.getId()).as("Id nach dem Speichern").isNotNull();
        assertThat(repository.findById(saved.getId())).hasValueSatisfying(found -> {
            assertThat(found.getName()).isEqualTo("Anna Berger");
            assertThat(found.getEmail()).isEqualTo(new EmailAddress("anna@example.com"));
        });
    }

    @Test
    @DisplayName("Buyer: protected Konstruktor ohne Parameter")
    void protected_constructor() throws Exception {
        assertProtectedNoArgsConstructor(Buyer.class);
    }

    @Test
    @DisplayName("Buyer: email wird als String gespeichert")
    void email_stored_as_string() throws Exception {
        repository.saveAndFlush(buyer("Anna Berger", "anna@example.com"));

        assertThat(firstValue(dataSource, "BUYER", "EMAIL"))
                .as("Wert der Spalte EMAIL").hasValue("anna@example.com");
    }

    @Test
    @DisplayName("Buyer: email ist eindeutig")
    void email_unique() {
        repository.saveAndFlush(buyer("Anna Berger", "anna@example.com"));

        assertRejected(() -> repository.saveAndFlush(buyer("Norbert Berger", "anna@example.com")),
                "zweiter Buyer mit derselben email");
    }

    @Test
    @DisplayName("Buyer: name und email sind Pflicht")
    void not_null() {
        assertRejected(() -> repository.saveAndFlush(buyer(null, "a@b.at")), "name ist null");
        assertRejected(() -> repository.saveAndFlush(buyer("Ann", null)), "email ist null");
    }
}
