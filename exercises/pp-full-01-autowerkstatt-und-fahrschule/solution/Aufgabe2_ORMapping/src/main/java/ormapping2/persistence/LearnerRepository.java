package ormapping2.persistence;

import ormapping2.model.LicenseClass;
import ormapping2.model.Learner;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface LearnerRepository extends JpaRepository<Learner, Long> {

    List<Learner> findByLicenseClass(LicenseClass licenseClass);

    List<Learner> findByInstructorIsNull();
}
