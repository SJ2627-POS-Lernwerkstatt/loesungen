package ormapping.grading;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import ormapping.model.EventFormat;
import ormapping.persistence.ConferenceEventRepository;
import ormapping.persistence.TimeSlotRepository;

import static ormapping.grading.Fixtures.AULA;
import static ormapping.grading.Fixtures.event;
import static ormapping.grading.GradingSupport.assertRejected;

// Every save runs in its own transaction, so a rejected save does not affect the next check.
@DataJpaTest
@Transactional(propagation = Propagation.NOT_SUPPORTED)
class EventConstraintGradingTest {

    @Autowired
    private ConferenceEventRepository eventRepository;

    @Autowired
    private TimeSlotRepository timeSlotRepository;

    @BeforeEach
    void clean() {
        timeSlotRepository.deleteAll();
        eventRepository.deleteAll();
    }

    @Test
    @DisplayName("ConferenceEvent: title, format und room sind Pflicht")
    void event_required() {
        assertRejected(() -> eventRepository.saveAndFlush(event(EventFormat.TALK, null, AULA)), "Event ohne title");
        assertRejected(() -> eventRepository.saveAndFlush(event(null, "JPQL", AULA)), "Event ohne format");
        assertRejected(() -> eventRepository.saveAndFlush(event(EventFormat.TALK, "JPQL", null)), "Event ohne room");
    }
}
