package ormapping1.persistence;

import ormapping1.model.Guest;
import ormapping1.model.Room;
import ormapping1.model.Stay;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface StayRepository extends JpaRepository<Stay, Long> {

    /** Stays of the room that end after the date, i.e. are still running or still to come. */
    List<Stay> findByRoomAndDepartureAfter(Room room, LocalDate date);

    List<Stay> findByGuestOrderByArrivalAsc(Guest guest);
}
