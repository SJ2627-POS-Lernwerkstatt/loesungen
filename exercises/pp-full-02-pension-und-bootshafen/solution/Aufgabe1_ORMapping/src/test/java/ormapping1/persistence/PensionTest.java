package ormapping1.persistence;

import jakarta.validation.ConstraintViolationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.dao.DataIntegrityViolationException;
import ormapping1.model.*;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DataJpaTest
class PensionTest {

    private static final LocalDate JULY = LocalDate.of(2027, 7, 1);

    @Autowired
    private TestEntityManager em;

    @Autowired
    private GuestRepository guests;

    @Autowired
    private RoomRepository rooms;

    @Autowired
    private StayRepository stays;

    private Guest anna;
    private Guest ben;

    @BeforeEach
    void savedGuests() {
        anna = guests.save(new Guest("Anna Gruber", new EmailAddress("anna@example.com"),
                new Address("Seestraße 4", "9570", "Ossiach")));
        ben = guests.save(new Guest("Ben Huber", new EmailAddress("ben@example.com"),
                new Address("Hauptplatz 1", "8010", "Graz")));
    }

    private static Room room(String number, String price) {
        return new Room(new RoomNumber(number), 1, new BigDecimal(price), "Doppelzimmer mit Seeblick");
    }

    private void flushAndClear() {
        em.flush();
        em.clear();
    }

    @Test
    void verify_room_with_stays_round_trip() {
        Room room = room("D-101", "129.00");
        room.addStay(new Stay(JULY, JULY.plusDays(7), 2, anna));
        room.addStay(new Stay(JULY.plusDays(7), JULY.plusDays(10), 1, ben));
        Long id = rooms.saveAndFlush(room).getId();   // stays are saved by the cascade
        flushAndClear();

        Room found = rooms.findById(id).orElseThrow();
        assertThat(found.getNumber()).isEqualTo(new RoomNumber("D-101"));
        assertThat(found.getPricePerNight()).isEqualByComparingTo("129.00");
        assertThat(found.getStays()).extracting(stay -> stay.getGuest().getName())
                .containsExactlyInAnyOrder("Anna Gruber", "Ben Huber");
        assertThat(found.getStays()).allSatisfy(stay -> assertThat(stay.getRoom()).isSameAs(found));
    }

    @Test
    void verify_find_rooms() {
        rooms.save(room("D-101", "129.00"));
        rooms.save(room("D-102", "89.00"));
        rooms.save(room("E-201", "159.00"));
        flushAndClear();

        assertThat(rooms.findByNumber(new RoomNumber("E-201"))).isPresent();
        assertThat(rooms.findByPricePerNightLessThanEqualOrderByPricePerNightAsc(new BigDecimal("129.00")))
                .extracting(r -> r.getNumber().value())
                .containsExactly("D-102", "D-101");
    }

    @Test
    void verify_find_stays() {
        Room room = room("D-101", "129.00");
        room.addStay(new Stay(JULY, JULY.plusDays(7), 2, anna));
        room.addStay(new Stay(JULY.plusDays(7), JULY.plusDays(10), 1, ben));
        room.addStay(new Stay(JULY.minusDays(10), JULY.minusDays(3), 2, anna));
        rooms.saveAndFlush(room);
        flushAndClear();

        Room found = rooms.findById(room.getId()).orElseThrow();
        assertThat(stays.findByRoomAndDepartureAfter(found, JULY.plusDays(7)))
                .extracting(stay -> stay.getGuest().getName())
                .containsExactly("Ben Huber");   // departure on the day itself is not after it
        assertThat(stays.findByGuestOrderByArrivalAsc(guests.findById(anna.getId()).orElseThrow()))
                .extracting(Stay::getArrival)
                .containsExactly(JULY.minusDays(10), JULY);
    }

    @Test
    void verify_room_number_is_unique() {
        rooms.saveAndFlush(room("D-101", "129.00"));

        assertThatThrownBy(() -> rooms.saveAndFlush(room("D-101", "99.00")))
                .isInstanceOf(DataIntegrityViolationException.class)
                .hasMessageContaining("UK_ROOM_NUMBER");
    }

    @Test
    void verify_stay_needs_a_room() {
        assertThatThrownBy(() -> stays.saveAndFlush(new Stay(JULY, JULY.plusDays(1), 2, anna)))
                .isInstanceOf(ConstraintViolationException.class)
                .hasMessageContaining("room");
    }

    @Test
    void verify_stay_rules() {
        assertThatThrownBy(() -> new Stay(JULY, JULY, 2, anna)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new RoomNumber("101")).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void verify_at_least_one_person() {
        Room room = room("D-101", "129.00");
        room.addStay(new Stay(JULY, JULY.plusDays(1), 0, anna));

        assertThatThrownBy(() -> rooms.saveAndFlush(room)).isInstanceOf(ConstraintViolationException.class);
    }

    @Test
    void verify_helper_methods_keep_both_sides() {
        Room room = room("D-101", "129.00");
        Stay stay = new Stay(JULY, JULY.plusDays(2), 2, anna);

        room.addStay(stay);
        assertThat(stay.getRoom()).isSameAs(room);
        room.removeStay(stay);
        assertThat(stay.getRoom()).isNull();
        assertThatThrownBy(() -> room.getStays().add(stay)).isInstanceOf(UnsupportedOperationException.class);
    }

    @Test
    void verify_schema() {
        assertThat(SchemaSupport.columnType(em.getEntityManager(), "room", "price_per_night")).isEqualTo("NUMERIC(6,2) not null");
        assertThat(SchemaSupport.columnType(em.getEntityManager(), "room", "description")).isEqualTo("CHARACTER VARYING(200)");
        assertThat(SchemaSupport.columnType(em.getEntityManager(), "room", "number")).isEqualTo("CHARACTER VARYING(5) not null");
        assertThat(SchemaSupport.constraintExists(em.getEntityManager(), "room", "uk_room_number")).isTrue();
        assertThat(SchemaSupport.constraintExists(em.getEntityManager(), "stay", "fk_stay_guest")).isTrue();
        assertThat(SchemaSupport.constraintExists(em.getEntityManager(), "stay", "fk_stay_room")).isTrue();
    }
}
