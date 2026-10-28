package ormapping1.persistence;

import ormapping1.model.Branch;
import ormapping1.model.CustomerOrder;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface CustomerOrderRepository extends JpaRepository<CustomerOrder, Long> {

    /** Orders to be picked up at the branch in the time span, earliest first. */
    List<CustomerOrder> findByBranchAndPickupAtBetweenOrderByPickupAtAsc(Branch branch, LocalDateTime from, LocalDateTime to);
}
