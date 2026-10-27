package ormapping.persistence;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import ormapping.model.Sale;

public interface SaleRepository extends JpaRepository<Sale, Long> {

    @Query("select sum(s.bottles) from Sale s")
    Long totalBottles();

    @Query("select avg(s.pricePerBottle) from Sale s where s.wine.vintage = :vintage")
    Double averagePriceByVintage(@Param("vintage") int vintage);
}
