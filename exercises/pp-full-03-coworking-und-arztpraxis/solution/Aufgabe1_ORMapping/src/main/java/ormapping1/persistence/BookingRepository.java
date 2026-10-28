package ormapping1.persistence;

import ormapping1.model.Booking;
import ormapping1.model.Member;
import ormapping1.model.Room;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface BookingRepository extends JpaRepository<Booking, Long> {

    List<Booking> findByMemberOrderByStartsAtAsc(Member member);

    /**
     * Is the room booked at some point between start and end? Two time spans overlap when each one
     * starts before the other ends: call with (room, end, start).
     */
    boolean existsByRoomAndStartsAtBeforeAndEndsAtAfter(Room room, LocalDateTime end, LocalDateTime start);
}
