package ormapping.grading;

import ormapping.model.*;

import java.time.LocalDate;
import java.time.LocalTime;

final class Fixtures {

    static final Room AULA = new Room("C", "E", "01", 300);
    static final Room LAB = new Room("B", "3", "12", 24);
    static final Room LIBRARY = new Room("A", "3", "05", 40);

    private Fixtures() {
    }

    static Person person(String first, String last) {
        return new Person(first, last, LocalDate.of(1985, 4, 12));
    }

    static Speaker speaker(String last, String code) {
        return new Speaker(person("Sara", last), new SpeakerCode(code));
    }

    static Attendee attendee(String last, String ticket) {
        return new Attendee(person("Tim", last), new TicketNumber(ticket));
    }

    static ConferenceEvent event(EventFormat format, String title, Room room) {
        return new ConferenceEvent(format, title, "Beschreibung", room);
    }

    static TimeSlot slot(int hour) {
        return new TimeSlot(LocalDate.of(2026, 11, 20), LocalTime.of(hour, 0), LocalTime.of(hour + 1, 30));
    }
}
