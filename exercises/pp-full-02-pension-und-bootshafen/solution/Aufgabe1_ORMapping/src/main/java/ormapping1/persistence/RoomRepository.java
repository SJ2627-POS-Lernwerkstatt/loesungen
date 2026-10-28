package ormapping1.persistence;

import ormapping1.model.Room;
import ormapping1.model.RoomNumber;
import org.springframework.data.jpa.repository.JpaRepository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface RoomRepository extends JpaRepository<Room, Long> {

    Optional<Room> findByNumber(RoomNumber number);

    List<Room> findByPricePerNightLessThanEqualOrderByPricePerNightAsc(BigDecimal maxPrice);
}
