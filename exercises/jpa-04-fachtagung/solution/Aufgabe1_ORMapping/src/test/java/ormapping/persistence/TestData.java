package ormapping.persistence;

import ormapping.model.*;

import java.time.LocalDate;
import java.time.LocalTime;

final class TestData {

    private TestData() {
    }

    static Speaker speaker(String first, String last, String code) {
        return new Speaker(new Person(first, last, LocalDate.of(1980, 5, 17)), new SpeakerCode(code));
    }

    static Attendee attendee(String first, String last, String ticket) {
        return new Attendee(new Person(first, last, LocalDate.of(2008, 2, 3)), new TicketNumber(ticket));
    }

    static ConferenceEvent event(EventFormat format, String title, Room room) {
        return new ConferenceEvent(format, title, null, room);
    }

    static TimeSlot slot(int hour) {
        return new TimeSlot(LocalDate.of(2026, 11, 20), LocalTime.of(hour, 0), LocalTime.of(hour + 1, 0));
    }
}
