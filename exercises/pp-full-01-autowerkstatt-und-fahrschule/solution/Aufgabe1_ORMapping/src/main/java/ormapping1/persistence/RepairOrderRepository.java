package ormapping1.persistence;

import ormapping1.model.Customer;
import ormapping1.model.RepairOrder;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface RepairOrderRepository extends JpaRepository<RepairOrder, Long> {

    /** Orders of a customer opened between both dates, both included. */
    List<RepairOrder> findByCustomerAndOpenedOnBetween(Customer customer, LocalDate from, LocalDate to);
}
