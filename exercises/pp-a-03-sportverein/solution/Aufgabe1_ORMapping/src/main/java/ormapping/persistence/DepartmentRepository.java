package ormapping.persistence;

import org.springframework.data.jpa.repository.JpaRepository;
import ormapping.model.Department;

public interface DepartmentRepository extends JpaRepository<Department, Long> {
}
