package ormapping2.persistence;

import ormapping2.model.CategoryCount;
import ormapping2.model.Exhibitor;
import ormapping2.model.ExhibitorProduct;
import ormapping2.model.Fair;
import ormapping2.model.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ExhibitorRepository extends JpaRepository<Exhibitor, Long> {

    /** Derived query over the path hall.fair. */
    List<Exhibitor> findByHallFairOrderByCompanyAsc(Fair fair);

    @Query("""
            select new ormapping2.model.ExhibitorProduct(e.company, p.name, h.label)
            from Exhibitor e join e.hall h join e.products p
            where h.fair = :fair
            order by e.company, p.name""")
    List<ExhibitorProduct> catalogue(@Param("fair") Fair fair);

    /** In how many halls is the product shown? */
    @Query("select count(distinct e.hall) from Exhibitor e join e.products p where p = :product")
    long hallsShowing(@Param("product") Product product);

    @Query("""
            select new ormapping2.model.CategoryCount(p.category, count(distinct e))
            from Exhibitor e join e.products p
            where e.hall.fair = :fair
            group by p.category
            order by p.category""")
    List<CategoryCount> exhibitorsPerCategory(@Param("fair") Fair fair);
}
