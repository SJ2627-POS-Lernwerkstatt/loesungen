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
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DataJpaTest
class CoworkingTest {

    private static final LocalDateTime NINE = LocalDateTime.of(2026, 11, 2, 9, 0);

    @Autowired
    private TestEntityManager em;

    @Autowired
    private MemberRepository members;

    @Autowired
    private RoomRepository rooms;

    @Autowired
    private BookingRepository bookings;

    private Member pixel;

    @BeforeEach
    void savedMember() {
        pixel = members.save(new Member("Pixelwerk GmbH", new EmailAddress("office@pixelwerk.at"),
                new Address("Neubaugasse 12", "1070", "Wien"), LocalDate.of(2025, 9, 1)));
    }

    private static Room room(String name, int capacity, String price) {
        return new Room(name, capacity, new BigDecimal(price));
    }

    private void flushAndClear() {
        em.flush();
        em.clear();
    }

    @Test
    void verify_room_with_bookings_round_trip() {
        Room loft = room("Loft", 12, "45.00");
        loft.addBooking(new Booking(NINE, NINE.plusHours(2), pixel));
        loft.addBooking(new Booking(NINE.plusDays(1), NINE.plusDays(1).plusHours(4), pixel));
        Long id = rooms.saveAndFlush(loft).getId();
        flushAndClear();

        Room found = rooms.findById(id).orElseThrow();
        assertThat(found.getPricePerHour()).isEqualByComparingTo("45.00");
        assertThat(found.getBookings()).hasSize(2)
                .allSatisfy(booking -> {
                    assertThat(booking.getRoom()).isSameAs(found);
                    assertThat(booking.getMember().getCompany()).isEqualTo("Pixelwerk GmbH");
                });
    }

    @Test
    void verify_rooms_by_capacity_cheapest_first() {
        rooms.save(room("Loft", 12, "45.00"));
        rooms.save(room("Fokus", 2, "12.00"));
        rooms.save(room("Atelier", 8, "30.00"));
        rooms.save(room("Studio", 8, "38.00"));
        flushAndClear();

        assertThat(rooms.findByCapacityGreaterThanEqualOrderByPricePerHourAsc(8))
                .extracting(Room::getName)
                .containsExactly("Atelier", "Studio", "Loft");
    }

    @Test
    void verify_overlapping_bookings() {
        Room loft = room("Loft", 12, "45.00");
        loft.addBooking(new Booking(NINE, NINE.plusHours(2), pixel));   // 9:00-11:00
        rooms.saveAndFlush(loft);
        flushAndClear();
        Room found = rooms.findById(loft.getId()).orElseThrow();

        assertThat(bookings.existsByRoomAndStartsAtBeforeAndEndsAtAfter(found, NINE.plusHours(3), NINE.plusHours(1)))
                .as("10:00-12:00 overlaps").isTrue();
        assertThat(bookings.existsByRoomAndStartsAtBeforeAndEndsAtAfter(found, NINE.plusHours(3), NINE.plusHours(2)))
                .as("11:00-12:00 starts when the booking ends").isFalse();
        assertThat(bookings.existsByRoomAndStartsAtBeforeAndEndsAtAfter(found, NINE, NINE.minusHours(1)))
                .as("8:00-9:00 ends when the booking starts").isFalse();
    }

    @Test
    void verify_bookings_of_member_sorted() {
        Room loft = room("Loft", 12, "45.00");
        loft.addBooking(new Booking(NINE.plusDays(2), NINE.plusDays(2).plusHours(1), pixel));
        loft.addBooking(new Booking(NINE, NINE.plusHours(1), pixel));
        rooms.saveAndFlush(loft);
        flushAndClear();

        assertThat(bookings.findByMemberOrderByStartsAtAsc(members.findById(pixel.getId()).orElseThrow()))
                .extracting(Booking::getStartsAt)
                .containsExactly(NINE, NINE.plusDays(2));
    }

    @Test
    void verify_room_name_is_unique() {
        rooms.saveAndFlush(room("Loft", 12, "45.00"));

        assertThatThrownBy(() -> rooms.saveAndFlush(room("Loft", 4, "20.00")))
                .isInstanceOf(DataIntegrityViolationException.class)
                .hasMessageContaining("UK_ROOM_NAME");
    }

    @Test
    void verify_capacity_must_be_positive() {
        assertThatThrownBy(() -> rooms.saveAndFlush(room("Leer", 0, "10.00")))
                .isInstanceOf(ConstraintViolationException.class);
    }

    @Test
    void verify_booking_rules() {
        assertThatThrownBy(() -> new Booking(NINE, NINE, pixel)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> bookings.saveAndFlush(new Booking(NINE, NINE.plusHours(1), pixel)))
                .isInstanceOf(ConstraintViolationException.class)
                .hasMessageContaining("room");
    }

    @Test
    void verify_schema() {
        assertThat(SchemaSupport.columnType(em.getEntityManager(), "room", "price_per_hour")).isEqualTo("NUMERIC(6,2) not null");
        assertThat(SchemaSupport.columnType(em.getEntityManager(), "booking", "starts_at")).startsWith("TIMESTAMP");
        assertThat(SchemaSupport.constraintExists(em.getEntityManager(), "room", "uk_room_name")).isTrue();
        assertThat(SchemaSupport.constraintExists(em.getEntityManager(), "booking", "fk_booking_room")).isTrue();
        assertThat(SchemaSupport.constraintExists(em.getEntityManager(), "booking", "fk_booking_member")).isTrue();
    }
}
