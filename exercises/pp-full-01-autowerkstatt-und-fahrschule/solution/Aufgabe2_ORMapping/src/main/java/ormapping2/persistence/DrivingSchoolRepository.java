package ormapping2.persistence;

import ormapping2.model.DrivingSchool;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DrivingSchoolRepository extends JpaRepository<DrivingSchool, Long> {
}
