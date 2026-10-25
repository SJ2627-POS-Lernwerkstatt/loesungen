package ormapping.grading;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import ormapping.model.*;
import ormapping.persistence.*;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;
import static org.assertj.core.api.Assertions.tuple;
import static ormapping.grading.Fixtures.*;
import static ormapping.grading.GradingSupport.assertRejected;

// Every save runs in its own transaction, so a rejected save does not affect the next check.
@DataJpaTest
@Transactional(propagation = Propagation.NOT_SUPPORTED)
class PersonGradingTest {

    @Autowired
    private PersonRepository personRepository;

    @Autowired
    private PersonRoleRepository personRoleRepository;

    @Autowired
    private SpeakerRepository speakerRepository;

    @Autowired
    private AttendeeRepository attendeeRepository;

    @Autowired
    private TimeSlotRepository timeSlotRepository;

    @Autowired
    private ConferenceEventRepository eventRepository;

    @BeforeEach
    void clean() {
        timeSlotRepository.deleteAll();
        eventRepository.deleteAll();
        personRoleRepository.deleteAll();
        personRepository.deleteAll();
    }

    @Test
    @DisplayName("Person: speichern und lesen")
    void person_save_and_read() {
        Person saved = personRepository.saveAndFlush(new Person("Maria", "Schmidt", LocalDate.of(1990, 1, 2)));

        assertThat(personRepository.findById(saved.getId())).hasValueSatisfying(p -> {
            assertThat(p.getFirstName()).isEqualTo("Maria");
            assertThat(p.getLastName()).isEqualTo("Schmidt");
            assertThat(p.getDateOfBirth()).isEqualTo(LocalDate.of(1990, 1, 2));
        });
    }

    @Test
    @DisplayName("Person: firstName, lastName und dateOfBirth sind Pflicht")
    void person_required() {
        assertRejected(() -> personRepository.saveAndFlush(new Person(null, "Schmidt", LocalDate.of(1990, 1, 2))), "Person ohne firstName");
        assertRejected(() -> personRepository.saveAndFlush(new Person("Maria", null, LocalDate.of(1990, 1, 2))), "Person ohne lastName");
        assertRejected(() -> personRepository.saveAndFlush(new Person("Maria", "Schmidt", null)), "Person ohne dateOfBirth");
    }

    @Test
    @DisplayName("Speaker: speichern und lesen mit Person")
    void speaker_save_and_read() {
        Speaker saved = speakerRepository.saveAndFlush(speaker("Freimüller", "FRM"));

        assertThat(personRepository.count()).as("Anzahl Personen nach speakerRepository.save(speaker)").isEqualTo(1);
        assertThat(speakerRepository.findById(saved.getId())).hasValueSatisfying(s -> {
            assertThat(s.getSpeakerCode()).as("speakerCode").isEqualTo(new SpeakerCode("FRM"));
            assertThat(s.getPerson().getLastName()).as("getPerson().getLastName()").isEqualTo("Freimüller");
        });
    }

    @Test
    @DisplayName("Attendee: speichern und lesen mit Person")
    void attendee_save_and_read() {
        Attendee saved = attendeeRepository.saveAndFlush(attendee("Berger", "VIE000123"));

        assertThat(attendeeRepository.findById(saved.getId())).hasValueSatisfying(a -> {
            assertThat(a.getTicketNumber()).as("ticketNumber").isEqualTo(new TicketNumber("VIE000123"));
            assertThat(a.getPerson().getLastName()).as("getPerson().getLastName()").isEqualTo("Berger");
        });
    }

    @Test
    @DisplayName("PersonRoleRepository liefert Speaker und Attendee")
    void polymorphic_roles() {
        speakerRepository.saveAndFlush(speaker("Huber", "HUB"));
        attendeeRepository.saveAndFlush(attendee("Berger", "VIE000124"));

        assertThat(personRoleRepository.findAll()).as("personRoleRepository.findAll()")
                .extracting(r -> r.getClass().getSimpleName(), r -> r.getPerson().getLastName())
                .containsExactlyInAnyOrder(tuple("Speaker", "Huber"), tuple("Attendee", "Berger"));
    }

    @Test
    @DisplayName("PersonRole: person ist Pflicht")
    void role_needs_person() {
        assertRejected(() -> speakerRepository.saveAndFlush(new Speaker(null, new SpeakerCode("FRM"))), "Speaker ohne Person");
    }

    @Test
    @DisplayName("Speaker: speakerCode ist eindeutig")
    void speaker_code_unique() {
        speakerRepository.saveAndFlush(speaker("Freimüller", "FRM"));

        assertRejected(() -> speakerRepository.saveAndFlush(speaker("Remsing", "FRM")), "zweiter Speaker mit demselben speakerCode");
        assertRejected(() -> speakerRepository.saveAndFlush(new Speaker(person("Ana", "Ott"), null)), "Speaker ohne speakerCode");
    }

    @Test
    @DisplayName("Attendee: ticketNumber ist eindeutig")
    void ticket_number_unique() {
        attendeeRepository.saveAndFlush(attendee("Berger", "VIE000123"));

        assertRejected(() -> attendeeRepository.saveAndFlush(attendee("Gruber", "VIE000123")), "zweiter Attendee mit derselben ticketNumber");
        assertRejected(() -> attendeeRepository.saveAndFlush(new Attendee(person("Ana", "Ott"), null)), "Attendee ohne ticketNumber");
    }

    @Test
    @DisplayName("SpeakerCode und TicketNumber: gültige Werte")
    void rich_types_valid() {
        for (String value : new String[]{"FR", "FRM", "ABCD"}) {
            assertThat(new SpeakerCode(value).value()).as("new SpeakerCode(\"%s\").value()", value).isEqualTo(value);
        }
        for (String value : new String[]{"VIE000123", "GRZ999999"}) {
            assertThat(new TicketNumber(value).value()).as("new TicketNumber(\"%s\").value()", value).isEqualTo(value);
        }
    }

    @Test
    @DisplayName("SpeakerCode und TicketNumber: ungültige Werte werden abgelehnt")
    void rich_types_invalid() {
        for (String value : new String[]{"", "F", "ABCDE", "frm", "F1M"}) {
            assertThat(catchThrowable(() -> new SpeakerCode(value))).as("new SpeakerCode(\"%s\")", value)
                    .isInstanceOf(IllegalArgumentException.class);
        }
        for (String value : new String[]{"", "VIE00012", "VIE0001234", "vie000123", "VI1000123", "VIE00012X"}) {
            assertThat(catchThrowable(() -> new TicketNumber(value))).as("new TicketNumber(\"%s\")", value)
                    .isInstanceOf(IllegalArgumentException.class);
        }
    }
}
