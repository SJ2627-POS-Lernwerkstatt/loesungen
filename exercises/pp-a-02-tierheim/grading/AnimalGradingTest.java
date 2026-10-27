package ormapping.grading;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import ormapping.model.Animal;
import ormapping.model.Kennel;
import ormapping.model.Species;
import ormapping.model.SpeciesConverter;
import ormapping.persistence.AnimalRepository;
import ormapping.persistence.KennelRepository;

import javax.sql.DataSource;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;
import static ormapping.grading.GradingSupport.assertProtectedNoArgsConstructor;
import static ormapping.grading.GradingSupport.assertRejected;
import static ormapping.grading.GradingSupport.firstValue;

// Every save runs in its own transaction, so a rejected save does not affect the next check.
@DataJpaTest
@Transactional(propagation = Propagation.NOT_SUPPORTED)
class AnimalGradingTest {

    @Autowired
    private AnimalRepository repository;

    @Autowired
    private KennelRepository kennelRepository;

    @Autowired
    private DataSource dataSource;

    @BeforeEach
    void clean() {
        repository.deleteAll();
        kennelRepository.deleteAll();
    }

    static Animal animal(String name, Species species) {
        return new Animal(name, LocalDate.of(2027, 2, 3), species);
    }

    @Test
    @DisplayName("Animal: speichern und lesen")
    void save_and_read() {
        Kennel kennel = kennelRepository.saveAndFlush(new Kennel(12, "Außengehege Süd"));
        Animal animal = animal("Bella", Species.KATZE);
        animal.assignKennel(kennel);
        Animal saved = repository.saveAndFlush(animal);

        assertThat(saved.getId()).as("Id nach dem Speichern").isNotNull();
        assertThat(repository.findById(saved.getId())).hasValueSatisfying(found -> {
            assertThat(found.getName()).isEqualTo("Bella");
            assertThat(found.getArrivalDate()).isEqualTo(LocalDate.of(2027, 2, 3));
            assertThat(found.getSpecies()).isEqualTo(Species.KATZE);
            assertThat(found.getKennel()).as("Kennel über die Beziehung").isNotNull();
            assertThat(found.getKennel().getNumber()).isEqualTo(12);
        });
    }

    @Test
    @DisplayName("Animal: protected Konstruktor ohne Parameter")
    void protected_constructor() throws Exception {
        assertProtectedNoArgsConstructor(Animal.class);
    }

    @Test
    @DisplayName("Animal: species wird als Code gespeichert")
    void species_stored_as_code() throws Exception {
        repository.saveAndFlush(animal("Luna", Species.KATZE));

        assertThat(firstValue(dataSource, "ANIMAL", "SPECIES")).as("Wert der Spalte SPECIES").hasValue("K");
    }

    @Test
    @DisplayName("Animal: name ist Pflicht")
    void name_required() {
        assertRejected(() -> repository.saveAndFlush(animal(null, Species.HUND)), "name ist null");
    }

    @Test
    @DisplayName("Animal: species ist Pflicht")
    void species_required() {
        assertRejected(() -> repository.saveAndFlush(animal("Rex", null)), "species ist null");
    }
}
