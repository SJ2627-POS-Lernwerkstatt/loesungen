package ormapping.grading;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import ormapping.model.Kennel;
import ormapping.persistence.KennelRepository;

import javax.sql.DataSource;

import static org.assertj.core.api.Assertions.assertThat;
import static ormapping.grading.GradingSupport.assertRejected;
import static ormapping.grading.GradingSupport.foreignKeyTable;

@DataJpaTest
@Transactional(propagation = Propagation.NOT_SUPPORTED)
class KennelGradingTest {

    @Autowired
    private KennelRepository repository;

    @Autowired
    private DataSource dataSource;

    @BeforeEach
    void clean() {
        repository.deleteAll();
    }

    @Test
    @DisplayName("Kennel: speichern und lesen")
    void save_and_read() {
        Kennel saved = repository.saveAndFlush(new Kennel(7, "Quarantäne"));

        assertThat(saved.getId()).as("Id nach dem Speichern").isNotNull();
        assertThat(repository.findById(saved.getId())).hasValueSatisfying(found -> {
            assertThat(found.getNumber()).isEqualTo(7);
            assertThat(found.getDescription()).isEqualTo("Quarantäne");
        });
    }

    @Test
    @DisplayName("Kennel: Nummer ist eindeutig")
    void number_unique() {
        repository.saveAndFlush(new Kennel(7, "Quarantäne"));

        assertRejected(() -> repository.saveAndFlush(new Kennel(7, "Auslauf Ost")),
                "zweiter Kennel mit Nummer 7");
    }

    @Test
    @DisplayName("Animal: benannter Fremdschlüssel fk_animal_kennel")
    void named_foreign_key() throws Exception {
        assertThat(foreignKeyTable(dataSource, "FK_ANIMAL_KENNEL")).as("FK_ANIMAL_KENNEL").hasValue("ANIMAL");
    }
}
