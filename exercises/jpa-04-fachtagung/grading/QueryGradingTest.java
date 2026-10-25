package ormapping.grading;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import ormapping.model.*;
import ormapping.persistence.*;

import static org.assertj.core.api.Assertions.assertThat;
import static ormapping.grading.Fixtures.*;

@DataJpaTest
class QueryGradingTest {

    @Autowired
    private ConferenceEventRepository eventRepository;

    @Autowired
    private TimeSlotRepository timeSlotRepository;

    @Autowired
    private AttendeeRepository attendeeRepository;

    @Autowired
    private PersonRoleRepository personRoleRepository;

    @Autowired
    private PersonRepository personRepository;

    @Autowired
    private TestEntityManager entityManager;

    @BeforeEach
    void data() {
        timeSlotRepository.deleteAll();
        eventRepository.deleteAll();
        personRoleRepository.deleteAll();
        personRepository.deleteAll();
        entityManager.flush();

        Attendee berger = attendeeRepository.save(attendee("Berger", "VIE000123"));
        Attendee gruber = attendeeRepository.save(attendee("Gruber", "VIE000124"));
        Attendee ott = attendeeRepository.save(attendee("Ott", "VIE000125"));

        ConferenceEvent panel = event(EventFormat.PANEL, "Zukunft der Informatik", AULA);
        TimeSlot a = slot(9);
        a.addAttendee(berger);
        a.addAttendee(gruber);
        TimeSlot b = slot(14);
        b.addAttendee(berger);
        b.addAttendee(ott);
        panel.addTimeSlot(a);
        panel.addTimeSlot(b);
        eventRepository.save(panel);

        ConferenceEvent workshop = event(EventFormat.WORKSHOP, "Spring Data JPA", LAB);
        TimeSlot c = slot(10);
        c.addAttendee(gruber);
        workshop.addTimeSlot(c);
        eventRepository.save(workshop);

        eventRepository.save(event(EventFormat.TALK, "Bücher digitalisieren", LIBRARY));
        entityManager.flush();
        entityManager.clear();
    }

    @Test
    @DisplayName("findByLastNameIgnoreCase")
    void find_by_last_name_ignore_case() {
        personRepository.save(person("Maria", "Schmidt"));
        personRepository.save(person("Paul", "SCHMIDT"));
        personRepository.save(person("Eva", "schmidt"));
        personRepository.save(person("Jan", "Schmidtbauer"));
        personRepository.save(person("Ida", "Schmid"));

        assertThat(personRepository.findByLastNameIgnoreCase("Schmidt")).as("findByLastNameIgnoreCase(\"Schmidt\")")
                .extracting(Person::getFirstName).containsExactlyInAnyOrder("Maria", "Paul", "Eva");
        assertThat(personRepository.findByLastNameIgnoreCase("sCHMIDT")).as("findByLastNameIgnoreCase(\"sCHMIDT\")").hasSize(3);
    }

    @Test
    @DisplayName("findOverview: Format, Titel, Raumnummer und Sitzplätze")
    void find_overview() {
        assertThat(eventRepository.findOverview()).as("findOverview(), sortiert nach title").containsExactly(
                new EventOverview(EventFormat.TALK, "Bücher digitalisieren", "A.3.05", 40),
                new EventOverview(EventFormat.WORKSHOP, "Spring Data JPA", "B.3.12", 24),
                new EventOverview(EventFormat.PANEL, "Zukunft der Informatik", "C.E.01", 300));
    }

    @Test
    @DisplayName("findByRoomFloor")
    void find_by_room_floor() {
        assertThat(eventRepository.findByRoomFloor("3")).as("findByRoomFloor(\"3\")")
                .extracting(ConferenceEvent::getTitle).containsExactlyInAnyOrder("Bücher digitalisieren", "Spring Data JPA");
        assertThat(eventRepository.findByRoomFloor("E")).as("findByRoomFloor(\"E\")")
                .extracting(ConferenceEvent::getTitle).containsExactly("Zukunft der Informatik");
        assertThat(eventRepository.findByRoomFloor("9")).as("findByRoomFloor(\"9\")").isEmpty();
    }

    @Test
    @DisplayName("findAttendeeCounts: verschiedene Teilnehmende pro Event")
    void find_attendee_counts() {
        assertThat(eventRepository.findAttendeeCounts()).as("findAttendeeCounts(), sortiert nach title").containsExactly(
                new AttendeeCount("Bücher digitalisieren", 0),
                new AttendeeCount("Spring Data JPA", 1),
                new AttendeeCount("Zukunft der Informatik", 3));
    }
}
