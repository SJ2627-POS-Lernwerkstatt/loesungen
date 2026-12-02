package ormapping.events.persistence;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import ormapping.events.model.Ball;
import ormapping.events.model.Event;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/** Polymorphic: returns balls and workshops, each as its own subclass. */
public interface EventRepository extends JpaRepository<Event, Long> {

    Optional<Event> findByTitle(String title);

    List<Event> findByHeldOnBetweenOrderByHeldOnAsc(LocalDate from, LocalDate to);

    /** Balls with a ticket price up to max (inclusive), cheapest first, then by title. */
    @Query("select b from Ball b where b.ticketPrice <= :max order by b.ticketPrice, b.title")
    List<Ball> findBallsUpTo(@Param("max") BigDecimal max);

    /** Number of workshops in a city. */
    @Query("select count(e) from Event e where type(e) = Workshop and e.location.city = :city")
    long countWorkshopsIn(@Param("city") String city);
}
