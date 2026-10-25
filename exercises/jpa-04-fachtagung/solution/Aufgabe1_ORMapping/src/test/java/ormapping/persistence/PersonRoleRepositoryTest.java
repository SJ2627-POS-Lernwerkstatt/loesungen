package ormapping.persistence;

import jakarta.validation.ConstraintViolationException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.dao.DataIntegrityViolationException;
import ormapping.model.*;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static ormapping.persistence.TestData.attendee;
import static ormapping.persistence.TestData.speaker;

@DataJpaTest
class PersonRoleRepositoryTest {

    @Autowired
    private PersonRepository personRepository;

    @Autowired
    private PersonRoleRepository personRoleRepository;

    @Autowired
    private SpeakerRepository speakerRepository;

    @Autowired
    private TestEntityManager entityManager;

    @Test
    void verify_person_save_and_read() {
        Person saved = personRepository.save(new Person("Maria", "Schmidt", LocalDate.of(1990, 1, 2)));
        entityManager.flush();
        entityManager.clear();

        Person found = personRepository.findById(saved.getId()).orElseThrow();
        assertThat(found.getFirstName()).isEqualTo("Maria");
        assertThat(found.getDateOfBirth()).isEqualTo(LocalDate.of(1990, 1, 2));
    }

    @Test
    void verify_person_without_last_name_is_rejected() {
        assertThatThrownBy(() -> personRepository.saveAndFlush(new Person("Maria", null, LocalDate.of(1990, 1, 2))))
                .isInstanceOf(ConstraintViolationException.class);
    }

    @Test
    void verify_roles_keep_their_type_and_person() {
        speakerRepository.save(speaker("Michael", "Freimüller", "FRM"));
        personRoleRepository.save(attendee("Lena", "Huber", "VIE000123"));
        entityManager.flush();
        entityManager.clear();

        assertThat(personRepository.count()).isEqualTo(2);
        assertThat(personRoleRepository.findAll())
                .extracting(r -> r.getClass().getSimpleName(), r -> r.getPerson().getLastName())
                .containsExactlyInAnyOrder(
                        org.assertj.core.groups.Tuple.tuple("Speaker", "Freimüller"),
                        org.assertj.core.groups.Tuple.tuple("Attendee", "Huber"));
        Speaker speaker = speakerRepository.findAll().getFirst();
        assertThat(speaker.getSpeakerCode()).isEqualTo(new SpeakerCode("FRM"));
    }

    @Test
    void verify_speaker_code_is_unique() {
        speakerRepository.saveAndFlush(speaker("Michael", "Freimüller", "FRM"));

        assertThatThrownBy(() -> speakerRepository.saveAndFlush(speaker("Franz", "Remsing", "FRM")))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void verify_find_by_last_name_ignore_case() {
        personRepository.save(new Person("Maria", "Schmidt", LocalDate.of(1990, 1, 2)));
        personRepository.save(new Person("Paul", "SCHMIDT", LocalDate.of(1991, 1, 2)));
        personRepository.save(new Person("Eva", "Schmidtbauer", LocalDate.of(1992, 1, 2)));

        assertThat(personRepository.findByLastNameIgnoreCase("schmidt"))
                .extracting(Person::getFirstName).containsExactlyInAnyOrder("Maria", "Paul");
    }
}
