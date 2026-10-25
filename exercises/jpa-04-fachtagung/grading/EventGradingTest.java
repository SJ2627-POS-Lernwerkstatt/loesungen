package ormapping.grading;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import ormapping.model.*;
import ormapping.persistence.*;

import javax.sql.DataSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;
import static ormapping.grading.Fixtures.*;
import static ormapping.grading.GradingSupport.assertRejected;
import static ormapping.grading.GradingSupport.column;

// Default @DataJpaTest: every test runs in a transaction that is rolled back.
@DataJpaTest
class EventGradingTest {

    @Autowired
    private ConferenceEventRepository eventRepository;

    @Autowired
    private TimeSlotRepository timeSlotRepository;

    @Autowired
    private SpeakerRepository speakerRepository;

    @Autowired
    private AttendeeRepository attendeeRepository;

    @Autowired
    private PersonRoleRepository personRoleRepository;

    @Autowired
    private PersonRepository personRepository;

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private DataSource dataSource;

    // Other grading classes commit their data; start from empty tables (rolled back afterwards).
    @BeforeEach
    void clean() {
        timeSlotRepository.deleteAll();
        eventRepository.deleteAll();
        personRoleRepository.deleteAll();
        personRepository.deleteAll();
        entityManager.flush();
    }

    @Test
    @DisplayName("ConferenceEvent: speichern und lesen mit Room")
    void event_save_and_read() {
        ConferenceEvent saved = eventRepository.save(new ConferenceEvent(EventFormat.WORKSHOP, "Spring Data JPA", "Hands-on", LAB));
        entityManager.flush();
        entityManager.clear();

        assertThat(eventRepository.findById(saved.getId())).hasValueSatisfying(e -> {
            assertThat(e.getFormat()).as("format").isEqualTo(EventFormat.WORKSHOP);
            assertThat(e.getTitle()).isEqualTo("Spring Data JPA");
            assertThat(e.getDescription()).isEqualTo("Hands-on");
            assertThat(e.getRoom()).as("room").isEqualTo(LAB);
        });
    }

    @Test
    @DisplayName("ConferenceEvent: format wird als Code gespeichert")
    void format_stored_as_code() {
        eventRepository.save(event(EventFormat.PANEL, "Podium", AULA));
        entityManager.flush();

        Object stored = entityManager.getEntityManager()
                .createNativeQuery("select format from conference_event").getSingleResult();
        assertThat(stored).as("Wert der Spalte FORMAT für PANEL").hasToString("P");
    }

    @Test
    @DisplayName("EventFormat: Codes und null-sicherer Converter")
    void format_codes_and_converter() {
        assertThat(EventFormat.TALK.getCode()).isEqualTo("T");
        assertThat(EventFormat.WORKSHOP.getCode()).isEqualTo("W");
        assertThat(EventFormat.PANEL.getCode()).isEqualTo("P");
        EventFormatConverter converter = new EventFormatConverter();
        assertThat(catchThrowable(() -> converter.convertToDatabaseColumn(null))).as("convertToDatabaseColumn(null)").isNull();
        assertThat(catchThrowable(() -> converter.convertToEntityAttribute(null))).as("convertToEntityAttribute(null)").isNull();
        assertThat(converter.convertToEntityAttribute("W")).isEqualTo(EventFormat.WORKSHOP);
    }

    @Test
    @DisplayName("Room: Spalten building, floor, room_no und seats")
    void room_columns() throws Exception {
        for (String name : new String[]{"BUILDING", "FLOOR", "ROOM_NO", "SEATS"}) {
            assertThat(column(dataSource, "CONFERENCE_EVENT", name)).as("Spalte " + name + " in CONFERENCE_EVENT").isPresent();
        }
    }

    @Test
    @DisplayName("Speakers: Event mit zwei Speakern speichern und lesen")
    void event_with_speakers() throws Exception {
        Speaker frm = speakerRepository.save(speaker("Freimüller", "FRM"));
        Speaker hub = speakerRepository.save(speaker("Huber", "HUB"));
        ConferenceEvent event = event(EventFormat.PANEL, "Podium", AULA);
        event.addSpeaker(frm);
        event.addSpeaker(hub);
        eventRepository.save(event);
        entityManager.flush();
        entityManager.clear();

        assertThat(eventRepository.findById(event.getId()).orElseThrow().getSpeakers()).as("getSpeakers() nach dem Lesen")
                .extracting(s -> s.getSpeakerCode().value()).containsExactlyInAnyOrder("FRM", "HUB");
        assertThat(column(dataSource, "EVENT_SPEAKERS", "EVENT_ID")).as("Spalte EVENT_ID in EVENT_SPEAKERS").isPresent();
        assertThat(column(dataSource, "EVENT_SPEAKERS", "SPEAKER_ID")).as("Spalte SPEAKER_ID in EVENT_SPEAKERS").isPresent();
    }

    @Test
    @DisplayName("TimeSlot: speichern über das Event, mit Attendees")
    void slots_with_attendees() throws Exception {
        Attendee berger = attendeeRepository.save(attendee("Berger", "VIE000123"));
        Attendee gruber = attendeeRepository.save(attendee("Gruber", "VIE000124"));
        ConferenceEvent event = event(EventFormat.WORKSHOP, "Spring Data JPA", LAB);
        TimeSlot morning = slot(9);
        morning.addAttendee(berger);
        morning.addAttendee(gruber);
        event.addTimeSlot(morning);
        event.addTimeSlot(slot(14));
        eventRepository.save(event);
        entityManager.flush();
        entityManager.clear();

        assertThat(timeSlotRepository.count()).as("Anzahl TimeSlots nach eventRepository.save(event)").isEqualTo(2);
        ConferenceEvent found = eventRepository.findById(event.getId()).orElseThrow();
        assertThat(found.getTimeSlots()).as("getTimeSlots() nach dem Lesen").hasSize(2)
                .allSatisfy(s -> assertThat(s.getEvent()).as("getEvent() eines TimeSlots").isEqualTo(found));
        TimeSlot nine = found.getTimeSlots().stream().filter(s -> s.getFrom().getHour() == 9).findFirst().orElseThrow();
        assertThat(nine.getTo()).isEqualTo(java.time.LocalTime.of(10, 30));
        assertThat(nine.getAttendees()).as("Attendees des 9-Uhr-Slots")
                .extracting(a -> a.getTicketNumber().value()).containsExactlyInAnyOrder("VIE000123", "VIE000124");
        assertThat(column(dataSource, "SLOT_ATTENDEES", "SLOT_ID")).as("Spalte SLOT_ID in SLOT_ATTENDEES").isPresent();
        assertThat(column(dataSource, "SLOT_ATTENDEES", "ATTENDEE_ID")).as("Spalte ATTENDEE_ID in SLOT_ATTENDEES").isPresent();
    }

    @Test
    @DisplayName("TimeSlot: Spalten slot_day, time_from und time_to")
    void slot_columns() throws Exception {
        for (String name : new String[]{"SLOT_DAY", "TIME_FROM", "TIME_TO", "EVENT_ID"}) {
            assertThat(column(dataSource, "TIME_SLOT", name)).as("Spalte " + name + " in TIME_SLOT").isPresent();
        }
    }

    @Test
    @DisplayName("removeTimeSlot löscht den Slot")
    void remove_slot_deletes_it() {
        ConferenceEvent event = event(EventFormat.TALK, "JPQL", AULA);
        TimeSlot first = slot(9);
        event.addTimeSlot(first);
        event.addTimeSlot(slot(11));
        eventRepository.save(event);
        entityManager.flush();
        assertThat(timeSlotRepository.count()).as("TimeSlots vor removeTimeSlot").isEqualTo(2);

        event.removeTimeSlot(first);
        entityManager.flush();
        entityManager.clear();

        assertThat(timeSlotRepository.findAll()).as("TimeSlots nach removeTimeSlot")
                .extracting(s -> s.getFrom().getHour()).containsExactly(11);
    }

    @Test
    @DisplayName("getSpeakers und getTimeSlots lassen sich von außen nicht ändern")
    void collections_encapsulated() {
        ConferenceEvent event = event(EventFormat.TALK, "JPQL", AULA);

        catchThrowable(() -> event.getSpeakers().add(speaker("Huber", "HUB")));
        catchThrowable(() -> event.getTimeSlots().add(slot(9)));

        assertThat(event.getSpeakers()).as("getSpeakers().add(...) darf das Event nicht ändern").isEmpty();
        assertThat(event.getTimeSlots()).as("getTimeSlots().add(...) darf das Event nicht ändern").isEmpty();
    }

    @Test
    @DisplayName("TimeSlot ohne Event wird abgelehnt")
    void slot_without_event() {
        assertRejected(() -> timeSlotRepository.saveAndFlush(slot(9)), "TimeSlot ohne Event");
    }
}
