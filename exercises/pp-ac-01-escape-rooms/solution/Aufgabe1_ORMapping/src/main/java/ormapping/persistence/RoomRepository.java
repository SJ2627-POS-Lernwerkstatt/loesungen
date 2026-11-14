package ormapping.persistence;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import ormapping.model.Room;
import ormapping.model.Venue;

import java.util.List;

public interface RoomRepository extends JpaRepository<Room, Long> {

    /** Rooms of the venue a group of this size may play, by name. */
    @Query("select r from Room r where r.venue = :venue and r.minPlayers <= :players and r.maxPlayers >= :players order by r.name")
    List<Room> findSuitable(@Param("venue") Venue venue, @Param("players") int players);
}
