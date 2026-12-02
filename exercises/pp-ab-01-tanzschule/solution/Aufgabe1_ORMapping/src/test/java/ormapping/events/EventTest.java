package ormapping.events;

import jakarta.validation.ConstraintViolationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.dao.DataIntegrityViolationException;
import ormapping.events.model.Ball;
import ormapping.events.model.Event;
import ormapping.events.model.Location;
import ormapping.events.model.Workshop;
import ormapping.events.persistence.EventRepository;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DataJpaTest
class EventTest {

    private static final Location HOFBURG = new Location("Hofburg", "Wien");
    private static final Location STUDIO_GRAZ = new Location("Studio Lend", "Graz");
    private static final LocalDate FEB = LocalDate.of(2027, 2, 6);

    @Autowired
    private TestEntityManager em;

    @Autowired
    private EventRepository events;

    private void flushAndClear() {
        em.flush();
        em.clear();
    }

    private Ball ball(String title, LocalDate day, String price) {
        return events.saveAndFlush(new Ball(title, day, HOFBURG, "Abendkleid und Frack", new BigDecimal(price)));
    }

    private Workshop workshop(String title, LocalDate day, Location location) {
        return events.saveAndFlush(new Workshop(title, day, location, "Mira Novak", 16));
    }

    @Nested
    class Mapping {

        @Test
        void verify_ball_comes_back_as_ball() {
            Long id = ball("Zuckerbäckerball", FEB, "89.50").getId();
            flushAndClear();

            Event read = events.findById(id).orElseThrow();
            assertThat(read).isInstanceOf(Ball.class);
            Ball ball = (Ball) read;
            assertThat(ball.getTitle()).isEqualTo("Zuckerbäckerball");
            assertThat(ball.getHeldOn()).isEqualTo(FEB);
            assertThat(ball.getLocation()).isEqualTo(HOFBURG);
            assertThat(ball.getDressCode()).isEqualTo("Abendkleid und Frack");
            assertThat(ball.getTicketPrice()).isEqualByComparingTo("89.50");
        }

        @Test
        void verify_workshop_comes_back_as_workshop() {
            Long id = workshop("Lindy Hop Basics", FEB, STUDIO_GRAZ).getId();
            flushAndClear();

            Event read = events.findById(id).orElseThrow();
            assertThat(read).isInstanceOf(Workshop.class);
            Workshop workshop = (Workshop) read;
            assertThat(workshop.getLocation()).isEqualTo(STUDIO_GRAZ);
            assertThat(workshop.getTrainer()).isEqualTo("Mira Novak");
            assertThat(workshop.getMaxParticipants()).isEqualTo(16);
        }

        @Test
        void verify_joined_tables_and_columns() {
            Long id = ball("Zuckerbäckerball", FEB, "89.50").getId();

            var entityManager = em.getEntityManager();
            assertThat(entityManager.createNativeQuery("select location_city from event where id = ?1")
                    .setParameter(1, id).getSingleResult()).isEqualTo("Wien");
            assertThat(entityManager.createNativeQuery("select count(*) from ball where id = ?1")
                    .setParameter(1, id).getSingleResult()).isEqualTo(1L);
            assertThat(SchemaSupport.columnType(entityManager, "ball", "ticket_price")).isEqualTo("NUMERIC(6,2) not null");
            assertThat(SchemaSupport.columnType(entityManager, "event", "location_name")).isEqualTo("CHARACTER VARYING(60) not null");
            assertThat(SchemaSupport.constraintExists(entityManager, "ball", "fk_ball_event")).isTrue();
            assertThat(SchemaSupport.constraintExists(entityManager, "workshop", "fk_workshop_event")).isTrue();
        }
    }

    @Nested
    class Constraints {

        @Test
        void verify_title_is_unique_across_subclasses() {
            ball("Frühlingsfest", FEB, "20.00");

            assertThatThrownBy(() -> workshop("Frühlingsfest", FEB, STUDIO_GRAZ))
                    .isInstanceOf(DataIntegrityViolationException.class);
        }

        @Test
        void verify_ball_without_dress_code_is_rejected() {
            assertThatThrownBy(() -> events.saveAndFlush(new Ball("Ball", FEB, HOFBURG, null, BigDecimal.TEN)))
                    .isInstanceOf(ConstraintViolationException.class);
        }

        @Test
        void verify_event_without_location_city_is_rejected() {
            assertThatThrownBy(() -> workshop("Salsa", FEB, new Location("Studio", null)))
                    .isInstanceOf(ConstraintViolationException.class);
        }

        @ParameterizedTest
        @ValueSource(ints = {1, 31})
        void verify_participants_outside_2_to_30_are_rejected(int max) {
            assertThatThrownBy(() -> events.saveAndFlush(new Workshop("Salsa", FEB, STUDIO_GRAZ, "Mira Novak", max)))
                    .isInstanceOf(ConstraintViolationException.class);
        }

        @ParameterizedTest
        @ValueSource(strings = {"-0.01", "10000.00", "9.999"})
        void verify_invalid_ticket_prices_are_rejected(String price) {
            assertThatThrownBy(() -> ball("Ball", FEB, price)).isInstanceOf(ConstraintViolationException.class);
        }
    }

    @Nested
    class Queries {

        @BeforeEach
        void data() {
            ball("Zuckerbäckerball", FEB, "89.50");
            ball("Schulball", FEB.plusDays(14), "25.00");
            ball("Gratis-Ball", FEB.plusDays(21), "0.00");
            workshop("Lindy Hop Basics", FEB.plusDays(1), STUDIO_GRAZ);
            workshop("Salsa Styling", FEB.plusDays(30), STUDIO_GRAZ);
            workshop("Walzer Intensiv", FEB.plusDays(2), HOFBURG);
            flushAndClear();
        }

        @Test
        void verify_find_by_title_is_polymorphic() {
            assertThat(events.findByTitle("Salsa Styling")).get().isInstanceOf(Workshop.class);
            assertThat(events.findByTitle("Schulball")).get().isInstanceOf(Ball.class);
            assertThat(events.findByTitle("Tango")).isEmpty();
        }

        @Test
        void verify_between_includes_both_days_and_sorts_by_day() {
            assertThat(events.findByHeldOnBetweenOrderByHeldOnAsc(FEB, FEB.plusDays(14)))
                    .extracting(Event::getTitle)
                    .containsExactly("Zuckerbäckerball", "Lindy Hop Basics", "Walzer Intensiv", "Schulball");
            assertThat(events.findByHeldOnBetweenOrderByHeldOnAsc(FEB.plusDays(31), FEB.plusDays(60))).isEmpty();
        }

        @Test
        void verify_balls_up_to_a_price_include_the_price() {
            assertThat(events.findBallsUpTo(new BigDecimal("25.00")))
                    .extracting(Ball::getTitle).containsExactly("Gratis-Ball", "Schulball");
            assertThat(events.findBallsUpTo(new BigDecimal("24.99")))
                    .extracting(Ball::getTitle).containsExactly("Gratis-Ball");
        }

        @Test
        void verify_count_workshops_ignores_balls_in_the_same_city() {
            assertThat(events.countWorkshopsIn("Graz")).isEqualTo(2);
            assertThat(events.countWorkshopsIn("Wien")).isEqualTo(1);
            assertThat(events.countWorkshopsIn("Linz")).isZero();
        }
    }
}
