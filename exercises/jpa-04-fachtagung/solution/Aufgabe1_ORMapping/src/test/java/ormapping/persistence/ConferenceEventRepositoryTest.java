package ormapping.persistence;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.jdbc.core.JdbcTemplate;
import ormapping.model.*;

import static org.assertj.core.api.Assertions.assertThat;
import static ormapping.persistence.TestData.*;

@DataJpaTest
class ConferenceEventRepositoryTest {

    private static final Room AULA = new Room("C", "E", "01", 300);
    private static final Room LAB = new Room("B", "3", "12", 24);

    @Autowired
    private ConferenceEventRepository eventRepository;

    @Autowired
    private SpeakerRepository speakerRepository;

    @Autowired
    private AttendeeRepository attendeeRepository;

    @Autowired
    private TimeSlotRepository timeSlotRepository;

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    void verify_event_with_room_and_format_code() {
        ConferenceEvent saved = eventRepository.save(new ConferenceEvent(EventFormat.WORKSHOP, "Spring Data JPA", "Hands-on", LAB));
        entityManager.flush();
        entityManager.clear();

        ConferenceEvent found = eventRepository.findById(saved.getId()).orElseThrow();
        assertThat(found.getRoom()).isEqualTo(LAB);
        assertThat(found.getFormat()).isEqualTo(EventFormat.WORKSHOP);
        assertThat(jdbcTemplate.queryForObject("select format from conference_event", String.class)).isEqualTo("W");
    }

    @Test
    void verify_event_with_speakers_slots_and_attendees() {
        Speaker frm = speakerRepository.save(speaker("Michael", "Freimüller", "FRM"));
        Speaker hub = speakerRepository.save(speaker("Anna", "Huber", "HUB"));
        Attendee lena = attendeeRepository.save(attendee("Lena", "Berger", "VIE000123"));
        ConferenceEvent event = event(EventFormat.PANEL, "Zukunft der Informatik", AULA);
        event.addSpeaker(frm);
        event.addSpeaker(hub);
        TimeSlot morning = slot(9);
        morning.addAttendee(lena);
        event.addTimeSlot(morning);
        event.addTimeSlot(slot(14));
        eventRepository.save(event);
        entityManager.flush();
        entityManager.clear();

        ConferenceEvent found = eventRepository.findById(event.getId()).orElseThrow();
        assertThat(found.getSpeakers()).extracting(s -> s.getSpeakerCode().value()).containsExactlyInAnyOrder("FRM", "HUB");
        assertThat(found.getTimeSlots()).hasSize(2).allSatisfy(s -> assertThat(s.getEvent()).isEqualTo(found));
        assertThat(found.getTimeSlots()).flatExtracting(TimeSlot::getAttendees)
                .extracting(a -> a.getPerson().getFirstName()).containsExactly("Lena");
    }

    @Test
    void verify_removed_slot_is_deleted() {
        ConferenceEvent event = event(EventFormat.TALK, "JPQL", AULA);
        TimeSlot first = slot(9);
        event.addTimeSlot(first);
        event.addTimeSlot(slot(10));
        eventRepository.save(event);
        entityManager.flush();

        event.removeTimeSlot(first);
        entityManager.flush();

        assertThat(timeSlotRepository.count()).isEqualTo(1);
    }

    @Test
    void verify_queries() {
        Attendee lena = attendeeRepository.save(attendee("Lena", "Berger", "VIE000123"));
        Attendee tom = attendeeRepository.save(attendee("Tom", "Gruber", "VIE000124"));
        ConferenceEvent panel = event(EventFormat.PANEL, "Zukunft der Informatik", AULA);
        TimeSlot a = slot(9);
        a.addAttendee(lena);
        a.addAttendee(tom);
        TimeSlot b = slot(14);
        b.addAttendee(lena);
        panel.addTimeSlot(a);
        panel.addTimeSlot(b);
        eventRepository.save(panel);
        eventRepository.save(event(EventFormat.WORKSHOP, "Spring Data JPA", LAB));
        entityManager.flush();
        entityManager.clear();

        assertThat(eventRepository.findOverview()).containsExactly(
                new EventOverview(EventFormat.WORKSHOP, "Spring Data JPA", "B.3.12", 24),
                new EventOverview(EventFormat.PANEL, "Zukunft der Informatik", "C.E.01", 300));
        assertThat(eventRepository.findByRoomFloor("3")).extracting(ConferenceEvent::getTitle).containsExactly("Spring Data JPA");
        assertThat(eventRepository.findAttendeeCounts()).containsExactly(
                new AttendeeCount("Spring Data JPA", 0),
                new AttendeeCount("Zukunft der Informatik", 2));
    }
}
