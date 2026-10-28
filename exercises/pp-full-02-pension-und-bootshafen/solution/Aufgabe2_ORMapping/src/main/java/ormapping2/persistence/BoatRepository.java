package ormapping2.persistence;

import ormapping2.model.Berth;
import ormapping2.model.Boat;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface BoatRepository extends JpaRepository<Boat, Long> {

    Optional<Boat> findByBerth(Berth berth);

    List<Boat> findByBerthIsNull();

    /** Sum over the element collection; no maintenance at all: null. */
    @Query("select sum(m.costs) from Boat b join b.maintenances m where b = :boat")
    BigDecimal totalMaintenanceCosts(@Param("boat") Boat boat);
}
