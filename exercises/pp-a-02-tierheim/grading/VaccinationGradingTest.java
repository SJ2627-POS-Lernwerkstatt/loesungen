package ormapping.grading;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.transaction.annotation.Transactional;
import ormapping.model.Animal;
import ormapping.model.Species;
import ormapping.model.Vaccination;
import ormapping.persistence.AnimalRepository;

import javax.sql.DataSource;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.groups.Tuple.tuple;
import static ormapping.grading.AnimalGradingTest.animal;

// Reading the element collection needs a live session; this class has no rejected saves.
@DataJpaTest
@Transactional
class VaccinationGradingTest {

    @Autowired
    private AnimalRepository repository;

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private DataSource dataSource;

    @BeforeEach
    void clean() {
        repository.deleteAll();
    }

    @Test
    @DisplayName("Animal: Impfungen speichern und lesen")
    void vaccinations_saved_and_read() {
        Animal luna = animal("Luna", Species.KATZE);
        luna.addVaccination(new Vaccination(LocalDate.of(2027, 1, 20), "Staupe"));
        luna.addVaccination(new Vaccination(LocalDate.of(2027, 2, 10), "Tollwut"));
        repository.saveAndFlush(luna);

        entityManager.clear();

        Animal found = repository.findById(luna.getId()).orElseThrow();
        assertThat(found.getVaccinations())
                .extracting(Vaccination::product, Vaccination::date)
                .containsExactlyInAnyOrder(
                        tuple("Staupe", LocalDate.of(2027, 1, 20)),
                        tuple("Tollwut", LocalDate.of(2027, 2, 10)));
    }

    @Test
    @DisplayName("Animal: Impfungen liegen in der Tabelle animal_vaccinations")
    void vaccinations_table_name() throws Exception {
        Animal rex = animal("Rex", Species.HUND);
        rex.addVaccination(new Vaccination(LocalDate.of(2027, 2, 1), "Impfung A"));
        repository.saveAndFlush(rex);

        try (var connection = dataSource.getConnection();
             var statement = connection.createStatement();
             var result = statement.executeQuery(
                     "select table_name from information_schema.tables where table_name = 'ANIMAL_VACCINATIONS'")) {
            assertThat(result.next()).as("Tabelle ANIMAL_VACCINATIONS vorhanden").isTrue();
        }
    }
}
