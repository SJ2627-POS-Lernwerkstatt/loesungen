package ormapping2.persistence;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import jakarta.persistence.PersistenceException;
import ormapping2.model.*;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DataJpaTest
class MesseTest {

    @Autowired
    private TestEntityManager em;

    @Autowired
    private FairRepository fairs;

    @Autowired
    private ProductRepository products;

    @Autowired
    private ExhibitorRepository exhibitors;

    private Fair bauen;
    private Hall a;
    private Hall b;
    private Product solar;
    private Product dach;
    private Product fenster;

    @BeforeEach
    void savedFairAndProducts() {
        bauen = new Fair("Bauen & Wohnen", LocalDate.of(2027, 2, 18), LocalDate.of(2027, 2, 21),
                new Address("Messeplatz 1", "1020", "Wien"));
        a = new Hall("A");
        b = new Hall("B");
        bauen.addHall(a);
        bauen.addHall(b);
        fairs.save(bauen);   // halls by the cascade
        solar = products.save(new Product("Solarmodul 400 W", "Energie"));
        dach = products.save(new Product("Dachziegel Ton", "Dach"));
        fenster = products.save(new Product("Holz-Alu-Fenster", "Fenster"));
    }

    private Exhibitor exhibitor(String company, Hall hall, Product... shown) {
        Exhibitor exhibitor = new Exhibitor(company, new EmailAddress("info@" + company.toLowerCase() + ".at"), hall);
        for (Product product : shown) {
            exhibitor.addProduct(product);
        }
        return exhibitors.save(exhibitor);
    }

    private void flushAndClear() {
        em.flush();
        em.clear();
    }

    private int joinRows() {
        return ((Number) em.getEntityManager()
                .createNativeQuery("select count(*) from exhibitor_products").getSingleResult()).intValue();
    }

    @Test
    void verify_m_to_n_round_trip() {
        Exhibitor sonnenkraft = exhibitor("Sonnenkraft", a, solar, dach);
        flushAndClear();

        Exhibitor found = exhibitors.findById(sonnenkraft.getId()).orElseThrow();
        assertThat(found.getProducts()).extracting(Product::getName)
                .containsExactlyInAnyOrder("Solarmodul 400 W", "Dachziegel Ton");
        assertThat(found.getHall().getFair().getName()).isEqualTo("Bauen & Wohnen");
        assertThat(joinRows()).isEqualTo(2);
    }

    @Test
    void verify_removing_a_product_deletes_only_the_join_row() {
        Exhibitor sonnenkraft = exhibitor("Sonnenkraft", a, solar, dach);
        flushAndClear();

        Exhibitor found = exhibitors.findById(sonnenkraft.getId()).orElseThrow();
        found.removeProduct(found.getProducts().stream()
                .filter(product -> product.getName().equals("Dachziegel Ton")).findFirst().orElseThrow());
        flushAndClear();

        assertThat(exhibitors.findById(sonnenkraft.getId()).orElseThrow().getProducts())
                .extracting(Product::getName).containsExactly("Solarmodul 400 W");
        assertThat(joinRows()).isEqualTo(1);
        assertThat(products.count()).as("the product itself stays").isEqualTo(3);
    }

    @Test
    void verify_add_product_twice_is_one_row() {
        Exhibitor sonnenkraft = exhibitor("Sonnenkraft", a, solar, solar);
        flushAndClear();

        assertThat(joinRows()).isEqualTo(1);
        assertThatThrownBy(() -> sonnenkraft.getProducts().add(dach)).isInstanceOf(UnsupportedOperationException.class);
    }

    @Test
    void verify_catalogue_projection_sorted() {
        exhibitor("Sonnenkraft", a, solar, dach);
        exhibitor("Alu-Fix", b, fenster);
        exhibitor("Dachprofi", b, dach);
        flushAndClear();

        assertThat(exhibitors.catalogue(fairs.findById(bauen.getId()).orElseThrow())).containsExactly(
                new ExhibitorProduct("Alu-Fix", "Holz-Alu-Fenster", "B"),
                new ExhibitorProduct("Dachprofi", "Dachziegel Ton", "B"),
                new ExhibitorProduct("Sonnenkraft", "Dachziegel Ton", "A"),
                new ExhibitorProduct("Sonnenkraft", "Solarmodul 400 W", "A"));
    }

    @Test
    void verify_halls_showing_a_product() {
        exhibitor("Sonnenkraft", a, solar, dach);
        exhibitor("Dachprofi", b, dach);
        exhibitor("Ziegelwerk", b, dach);
        flushAndClear();

        assertThat(exhibitors.hallsShowing(products.findById(dach.getId()).orElseThrow())).isEqualTo(2);
        assertThat(exhibitors.hallsShowing(products.findById(solar.getId()).orElseThrow())).isEqualTo(1);
        assertThat(exhibitors.hallsShowing(products.findById(fenster.getId()).orElseThrow())).isZero();
    }

    @Test
    void verify_exhibitors_per_category() {
        exhibitor("Sonnenkraft", a, solar, dach);
        exhibitor("Dachprofi", b, dach);
        flushAndClear();

        assertThat(exhibitors.exhibitorsPerCategory(fairs.findById(bauen.getId()).orElseThrow())).containsExactly(
                new CategoryCount("Dach", 2L),
                new CategoryCount("Energie", 1L));
    }

    @Test
    void verify_exhibitors_of_fair_by_company() {
        exhibitor("Sonnenkraft", a, solar);
        exhibitor("Alu-Fix", b, fenster);
        flushAndClear();

        assertThat(exhibitors.findByHallFairOrderByCompanyAsc(fairs.findById(bauen.getId()).orElseThrow()))
                .extracting(Exhibitor::getCompany).containsExactly("Alu-Fix", "Sonnenkraft");
    }

    @Test
    void verify_hall_label_unique_per_fair() {
        // Not fairs.save(fair): for a saved fair that is merge, and cascade PERSIST does not cover merge.
        Hall second = new Hall("A");
        bauen.addHall(second);

        assertThatThrownBy(() -> em.persistAndFlush(second)).isInstanceOf(PersistenceException.class)
                .hasMessageContaining("UK_HALL_FAIR_LABEL");
    }

    @Test
    void verify_same_label_at_another_fair() {
        Fair other = new Fair("Ferienmesse", LocalDate.of(2027, 1, 14), LocalDate.of(2027, 1, 17),
                new Address("Messeplatz 1", "1020", "Wien"));
        other.addHall(new Hall("A"));
        fairs.saveAndFlush(other);

        assertThat(fairs.count()).isEqualTo(2);
    }

    @Test
    void verify_schema() {
        assertThat(SchemaSupport.columnType(em.getEntityManager(), "exhibitor_products", "exhibitor_id")).endsWith("not null");
        assertThat(SchemaSupport.constraintExists(em.getEntityManager(), "exhibitor_products", "fk_exhibitor_products_exhibitor")).isTrue();
        assertThat(SchemaSupport.constraintExists(em.getEntityManager(), "exhibitor_products", "fk_exhibitor_products_product")).isTrue();
        assertThat(SchemaSupport.constraintExists(em.getEntityManager(), "hall", "uk_hall_fair_label")).isTrue();
        assertThat(SchemaSupport.constraintExists(em.getEntityManager(), "hall", "fk_hall_fair")).isTrue();
        assertThat(SchemaSupport.constraintExists(em.getEntityManager(), "exhibitor", "fk_exhibitor_hall")).isTrue();
    }
}
