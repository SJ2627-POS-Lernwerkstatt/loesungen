package ormapping.persistence;

import jakarta.validation.ConstraintViolationException;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.dao.DataIntegrityViolationException;
import ormapping.model.*;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DataJpaTest
class EscapeRoomTest {

    private static final Address MITTE = new Address("Landstraßer Hauptstraße 1", "1030", "Wien");
    private static final Address GRAZ = new Address("Annenstraße 12", "8020", "Graz");
    private static final LocalDate SATURDAY = LocalDate.of(2026, 12, 5);
    private static final LocalTime EVENING = LocalTime.of(18, 30);

    @Autowired
    private TestEntityManager em;

    @Autowired
    private VenueRepository venues;

    @Autowired
    private RoomRepository rooms;

    @Autowired
    private BookingRepository bookings;

    private void flushAndClear() {
        em.flush();
        em.clear();
    }

    private static Room pharaoh() {
        return new Room("Grab des Pharao", "Ägypten", 2, 6, 60);
    }

    private static Room lab() {
        return new Room("Das Labor", "Science-Fiction", 3, 5, 75);
    }

    /** Venue "Wien Mitte" with both rooms, saved over the cascade. */
    private Venue saveVienna() {
        Venue vienna = new Venue("Wien Mitte", MITTE);
        vienna.addRoom(pharaoh());
        vienna.addRoom(lab());
        return venues.saveAndFlush(vienna);
    }

    private static PrivateBooking privateBooking(String code, LocalDate day, LocalTime start, Room room) {
        return new PrivateBooking(new BookingCode(code), day, start, 4, room, "Lena Berger", "+43 660 1234567");
    }

    private static CompanyBooking companyBooking(String code, LocalDate day, LocalTime start, Room room) {
        return new CompanyBooking(new BookingCode(code), day, start, 6, room, "Datenwerk GmbH", "KST-410");
    }

    @Nested
    class VenueAndRooms {

        @Test
        void verify_venue_with_rooms_is_saved_over_the_cascade() {
            Long id = saveVienna().getId();
            flushAndClear();

            Venue read = venues.findById(id).orElseThrow();
            assertThat(read.getName()).isEqualTo("Wien Mitte");
            assertThat(read.getAddress()).isEqualTo(MITTE);
            assertThat(read.getRooms()).extracting(Room::getName).containsExactlyInAnyOrder("Grab des Pharao", "Das Labor");
            assertThat(read.getRooms()).allSatisfy(room -> assertThat(room.getVenue()).isEqualTo(read));
            assertThat(rooms.count()).isEqualTo(2);
        }

        @Test
        void verify_helper_methods_set_both_sides() {
            Venue vienna = new Venue("Wien Mitte", MITTE);
            Room room = pharaoh();

            vienna.addRoom(room);
            assertThat(room.getVenue()).isSameAs(vienna);
            assertThat(vienna.getRooms()).containsExactly(room);

            vienna.removeRoom(room);
            assertThat(room.getVenue()).isNull();
            assertThat(vienna.getRooms()).isEmpty();
        }

        @Test
        void verify_rooms_list_is_unmodifiable() {
            Venue vienna = new Venue("Wien Mitte", MITTE);

            assertThatThrownBy(() -> vienna.getRooms().add(pharaoh()))
                    .isInstanceOf(UnsupportedOperationException.class);
        }

        @Test
        void verify_venue_name_is_unique() {
            venues.saveAndFlush(new Venue("Wien Mitte", MITTE));

            assertThatThrownBy(() -> venues.saveAndFlush(new Venue("Wien Mitte", GRAZ)))
                    .isInstanceOf(DataIntegrityViolationException.class);
        }

        @Test
        void verify_room_name_is_unique_per_venue_only() {
            saveVienna();
            Venue graz = new Venue("Graz Zentrum", GRAZ);
            graz.addRoom(pharaoh());
            venues.saveAndFlush(graz);
            assertThat(rooms.count()).isEqualTo(3);

            Venue vienna = venues.findAll().stream().filter(v -> v.getName().equals("Wien Mitte")).findFirst().orElseThrow();
            Room twin = pharaoh();
            vienna.addRoom(twin);
            assertThatThrownBy(() -> rooms.saveAndFlush(twin))
                    .isInstanceOf(DataIntegrityViolationException.class)
                    .hasMessageContaining("UK_ROOM_VENUE_NAME");
        }

        @Test
        void verify_room_needs_a_venue() {
            assertThatThrownBy(() -> rooms.saveAndFlush(pharaoh()))
                    .isInstanceOf(ConstraintViolationException.class)
                    .hasMessageContaining("venue");
        }

        @Test
        void verify_room_limits() {
            Venue vienna = venues.saveAndFlush(new Venue("Wien Mitte", MITTE));
            Room tooLong = new Room("Zu lang", "Krimi", 2, 6, 150);
            vienna.addRoom(tooLong);

            assertThatThrownBy(() -> rooms.saveAndFlush(tooLong))
                    .isInstanceOf(ConstraintViolationException.class)
                    .hasMessageContaining("timeLimitMinutes");
        }

        @Test
        void verify_suitable_rooms_at_the_limits() {
            Venue vienna = saveVienna();
            flushAndClear();
            Venue read = venues.findById(vienna.getId()).orElseThrow();

            assertThat(rooms.findSuitable(read, 1)).isEmpty();
            assertThat(rooms.findSuitable(read, 2)).extracting(Room::getName).containsExactly("Grab des Pharao");
            assertThat(rooms.findSuitable(read, 4)).extracting(Room::getName).containsExactly("Das Labor", "Grab des Pharao");
            assertThat(rooms.findSuitable(read, 5)).extracting(Room::getName).containsExactly("Das Labor", "Grab des Pharao");
            assertThat(rooms.findSuitable(read, 6)).extracting(Room::getName).containsExactly("Grab des Pharao");
            assertThat(rooms.findSuitable(read, 7)).isEmpty();
        }

        @Test
        void verify_schema_of_venue_and_room() {
            var entityManager = em.getEntityManager();
            assertThat(SchemaSupport.columnType(entityManager, "venue", "name")).isEqualTo("CHARACTER VARYING(60) not null");
            assertThat(SchemaSupport.columnType(entityManager, "venue", "street")).isEqualTo("CHARACTER VARYING(60) not null");
            assertThat(SchemaSupport.columnType(entityManager, "venue", "zip")).isEqualTo("CHARACTER VARYING(5) not null");
            assertThat(SchemaSupport.columnType(entityManager, "room", "theme")).isEqualTo("CHARACTER VARYING(40) not null");
            assertThat(SchemaSupport.columnType(entityManager, "room", "venue_id")).endsWith("not null");
            assertThat(SchemaSupport.constraintExists(entityManager, "room", "fk_room_venue")).isTrue();
            assertThat(SchemaSupport.constraintExists(entityManager, "room", "uk_room_venue_name")).isTrue();
        }
    }

    @Nested
    class Bookings {

        @Test
        void verify_subclasses_come_back_as_subclasses() {
            Room room = saveVienna().getRooms().getFirst();
            Long privateId = bookings.save(privateBooking("WIE-00001", SATURDAY, EVENING, room)).getId();
            Long companyId = bookings.save(companyBooking("WIE-00002", SATURDAY, LocalTime.of(14, 0), room)).getId();
            flushAndClear();

            assertThat(bookings.findById(privateId)).get().isInstanceOfSatisfying(PrivateBooking.class, b -> {
                assertThat(b.getContactName()).isEqualTo("Lena Berger");
                assertThat(b.getPhone()).isEqualTo("+43 660 1234567");
                assertThat(b.getDay()).isEqualTo(SATURDAY);
                assertThat(b.getStartTime()).isEqualTo(EVENING);
                assertThat(b.getPlayers()).isEqualTo(4);
                assertThat(b.getRoom().getName()).isEqualTo("Grab des Pharao");
            });
            assertThat(bookings.findById(companyId)).get().isInstanceOfSatisfying(CompanyBooking.class, b -> {
                assertThat(b.getCompanyName()).isEqualTo("Datenwerk GmbH");
                assertThat(b.getCostCenter()).isEqualTo("KST-410");
            });
        }

        @Test
        void verify_one_table_with_discriminator_and_renamed_day() {
            Room room = saveVienna().getRooms().getFirst();
            Long id = bookings.saveAndFlush(companyBooking("WIE-00002", SATURDAY, EVENING, room)).getId();

            Object[] row = (Object[]) em.getEntityManager()
                    .createNativeQuery("select booking_type, booking_day, code from booking where id = ?1")
                    .setParameter(1, id)
                    .getSingleResult();
            assertThat(row[0]).isEqualTo("COMPANY");
            assertThat(row[1].toString()).isEqualTo("2026-12-05");
            assertThat(row[2]).isEqualTo("WIE-00002");
            List<?> tables = em.getEntityManager()
                    .createNativeQuery("select TABLE_NAME from INFORMATION_SCHEMA.TABLES where TABLE_NAME in ('PRIVATE_BOOKING', 'COMPANY_BOOKING')")
                    .getResultList();
            assertThat(tables).as("SINGLE_TABLE: no table per subclass").isEmpty();
        }

        @Test
        void verify_cost_center_is_optional() {
            Room room = saveVienna().getRooms().getFirst();
            Long id = bookings.saveAndFlush(new CompanyBooking(new BookingCode("WIE-00003"), SATURDAY, EVENING, 5, room,
                    "Datenwerk GmbH", null)).getId();
            flushAndClear();

            assertThat(bookings.findById(id)).get().isInstanceOfSatisfying(CompanyBooking.class,
                    b -> assertThat(b.getCostCenter()).isNull());
        }

        @Test
        void verify_subclass_columns_are_nullable_but_required() {
            var entityManager = em.getEntityManager();
            assertThat(SchemaSupport.columnType(entityManager, "booking", "contact_name")).isEqualTo("CHARACTER VARYING(80)");
            assertThat(SchemaSupport.columnType(entityManager, "booking", "company_name")).isEqualTo("CHARACTER VARYING(80)");
            assertThat(SchemaSupport.columnType(entityManager, "booking", "code")).isEqualTo("CHARACTER VARYING(9) not null");

            Room room = saveVienna().getRooms().getFirst();
            assertThatThrownBy(() -> bookings.saveAndFlush(new PrivateBooking(new BookingCode("WIE-00004"), SATURDAY,
                    EVENING, 4, room, null, "+43 660 1234567")))
                    .isInstanceOf(ConstraintViolationException.class)
                    .hasMessageContaining("contactName");
        }

        @Test
        void verify_booking_code_is_unique() {
            Room room = saveVienna().getRooms().getFirst();
            bookings.saveAndFlush(privateBooking("WIE-00001", SATURDAY, EVENING, room));

            assertThatThrownBy(() -> bookings.saveAndFlush(companyBooking("WIE-00001", SATURDAY.plusDays(1), EVENING, room)))
                    .isInstanceOf(DataIntegrityViolationException.class)
                    .hasMessageContaining("UK_BOOKING_CODE");
        }

        @Test
        void verify_booking_needs_a_room() {
            assertThatThrownBy(() -> bookings.saveAndFlush(privateBooking("WIE-00001", SATURDAY, EVENING, null)))
                    .isInstanceOf(ConstraintViolationException.class)
                    .hasMessageContaining("room");
        }

        @Test
        void verify_booking_foreign_key_is_named() {
            assertThat(SchemaSupport.constraintExists(em.getEntityManager(), "booking", "fk_booking_room")).isTrue();
            assertThat(SchemaSupport.columnType(em.getEntityManager(), "booking", "room_id")).endsWith("not null");
        }

        @Test
        void verify_find_by_code() {
            Room room = saveVienna().getRooms().getFirst();
            bookings.save(privateBooking("WIE-00001", SATURDAY, EVENING, room));
            flushAndClear();

            assertThat(bookings.findByCode(new BookingCode("WIE-00001"))).get().isInstanceOf(PrivateBooking.class);
            assertThat(bookings.findByCode(new BookingCode("WIE-99999"))).isEmpty();
        }

        @Test
        void verify_bookings_of_a_room_on_a_day_sorted_by_start() {
            Venue vienna = saveVienna();
            Room pharaoh = vienna.getRooms().get(0);
            Room lab = vienna.getRooms().get(1);
            bookings.save(privateBooking("WIE-00001", SATURDAY, EVENING, pharaoh));
            bookings.save(companyBooking("WIE-00002", SATURDAY, LocalTime.of(14, 0), pharaoh));
            bookings.save(privateBooking("WIE-00003", SATURDAY.plusDays(1), LocalTime.of(10, 0), pharaoh));
            bookings.save(privateBooking("WIE-00004", SATURDAY, LocalTime.of(9, 0), lab));
            flushAndClear();

            Room read = rooms.findById(pharaoh.getId()).orElseThrow();
            assertThat(bookings.findByRoomAndDayOrderByStartTimeAsc(read, SATURDAY))
                    .extracting(b -> b.getCode().value())
                    .containsExactly("WIE-00002", "WIE-00001");
            assertThat(bookings.findByRoomAndDayOrderByStartTimeAsc(read, SATURDAY.minusDays(1))).isEmpty();
        }

        @Test
        void verify_count_company_bookings_with_both_days_included() {
            Room room = saveVienna().getRooms().getFirst();
            bookings.save(companyBooking("WIE-00001", SATURDAY, EVENING, room));
            bookings.save(companyBooking("WIE-00002", SATURDAY.plusDays(7), EVENING, room));
            bookings.save(companyBooking("WIE-00003", SATURDAY.plusDays(8), EVENING, room));
            bookings.save(privateBooking("WIE-00004", SATURDAY.plusDays(1), EVENING, room));
            flushAndClear();

            assertThat(bookings.countCompanyBookings(SATURDAY, SATURDAY.plusDays(7))).isEqualTo(2);
            assertThat(bookings.countCompanyBookings(SATURDAY.plusDays(1), SATURDAY.plusDays(6))).isZero();
        }
    }

    @Nested
    class Codes {

        @ParameterizedTest
        @ValueSource(strings = {"WIE-00042", "GRZ-12345"})
        void verify_valid_codes(String code) {
            assertThat(new BookingCode(code).value()).isEqualTo(code);
        }

        @ParameterizedTest
        @NullAndEmptySource
        @ValueSource(strings = {"wie-00042", "WI-00042", "WIEN-00042", "WIE-0042", "WIE-000420", "WIE00042"})
        void verify_invalid_codes_are_rejected(String code) {
            assertThatThrownBy(() -> new BookingCode(code)).isInstanceOf(IllegalArgumentException.class);
        }

        @Test
        void verify_converter_is_null_safe() {
            BookingCodeConverter converter = new BookingCodeConverter();

            assertThat(converter.convertToDatabaseColumn(null)).isNull();
            assertThat(converter.convertToEntityAttribute(null)).isNull();
            assertThat(converter.convertToDatabaseColumn(new BookingCode("WIE-00042"))).isEqualTo("WIE-00042");
            assertThat(converter.convertToEntityAttribute("WIE-00042")).isEqualTo(new BookingCode("WIE-00042"));
        }
    }
}
