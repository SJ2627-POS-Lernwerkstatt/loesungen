package businessservice.persistence;

import businessservice.model.Order;

import java.time.LocalDate;
import java.util.List;

/** Data access interface from the task; there is no implementation, the tests replace it. */
public interface OrderRepository {

    List<Order> findByDate(LocalDate date);
}
