package ormapping.persistence;

import org.springframework.data.jpa.repository.JpaRepository;
import ormapping.model.PersonRole;

public interface PersonRoleRepository extends JpaRepository<PersonRole, Long> {
}
