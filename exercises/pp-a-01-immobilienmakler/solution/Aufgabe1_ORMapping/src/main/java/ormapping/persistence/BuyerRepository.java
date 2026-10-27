package ormapping.persistence;

import org.springframework.data.jpa.repository.JpaRepository;
import ormapping.model.Buyer;

public interface BuyerRepository extends JpaRepository<Buyer, Long> {
}
