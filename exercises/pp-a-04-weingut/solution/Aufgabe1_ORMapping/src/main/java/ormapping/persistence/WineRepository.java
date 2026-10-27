package ormapping.persistence;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import ormapping.model.StockRow;
import ormapping.model.Wine;

import java.util.List;

public interface WineRepository extends JpaRepository<Wine, Long> {

    @Query("select new ormapping.model.StockRow(w.name, w.pricePerBottle * w.quantity) from Wine w")
    List<StockRow> stockRows();
}
