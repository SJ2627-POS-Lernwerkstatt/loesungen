package businessservice.persistence;

import businessservice.model.Performance;

import java.util.List;

/** Data access as given in the task; tests replace it with a stub or a mock. */
public interface PerformanceRepository {

    List<Performance> findByYear(int year);
}
