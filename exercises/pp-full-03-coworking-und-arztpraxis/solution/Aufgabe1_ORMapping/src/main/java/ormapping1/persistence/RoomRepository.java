package ormapping1.persistence;

import ormapping1.model.Room;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RoomRepository extends JpaRepository<Room, Long> {

    /** Rooms for at least {@code persons} people, cheapest first. */
    List<Room> findByCapacityGreaterThanEqualOrderByPricePerHourAsc(Integer persons);
}
