package ormapping2.persistence;

import ormapping2.model.Employee;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

/** Polymorphic: finds doctors, nurses and clerks, each as its own subclass. */
public interface EmployeeRepository extends JpaRepository<Employee, Long> {

    List<Employee> findByOrderByNameAsc();

    @Query("select count(e) from Employee e where type(e) = :type")
    long countByType(@Param("type") Class<? extends Employee> type);
}
