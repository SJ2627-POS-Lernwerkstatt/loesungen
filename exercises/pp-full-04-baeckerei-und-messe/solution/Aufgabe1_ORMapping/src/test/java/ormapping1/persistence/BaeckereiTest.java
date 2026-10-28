package ormapping1.persistence;

import jakarta.validation.ConstraintViolationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.dao.DataIntegrityViolationException;
import ormapping1.model.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DataJpaTest
class BaeckereiTest {

    private static final LocalDate MONDAY = LocalDate.of(2026, 11, 2);
    private static final LocalDateTime PICKUP = MONDAY.atTime(7, 30);

    @Autowired
    private TestEntityManager em;

    @Autowired
    private BranchRepository branches;

    @Autowired
    private ProductRepository products;

    @Autowired
    private CustomerOrderRepository orders;

    @Autowired
    private OrderItemRepository items;

    private Branch neubau;
    private Product semmel;
    private Product kipferl;

    @BeforeEach
    void savedBranchAndProducts() {
        neubau = branches.save(new Branch("Neubau", new Address("Burggasse 7", "1070", "Wien"), LocalDate.of(2019, 4, 1)));
        semmel = products.save(new Product("Kaisersemmel", new BigDecimal("0.65"), null));
        kipferl = products.save(new Product("Butterkipferl", new BigDecimal("1.40"), "Mit Butter aus dem Mühlviertel"));
    }

    private CustomerOrder order(String customer, LocalDateTime pickup) {
        return new CustomerOrder(MONDAY, pickup, customer, neubau);
    }

    private void flushAndClear() {
        em.flush();
        em.clear();
    }

    @Test
    void verify_order_with_items_round_trip() {
        CustomerOrder order = order("Familie Berger", PICKUP);
        order.addItem(new OrderItem(6, semmel));
        order.addItem(new OrderItem(2, kipferl));
        Long id = orders.saveAndFlush(order).getId();   // items are saved by the cascade
        flushAndClear();

        CustomerOrder found = orders.findById(id).orElseThrow();
        assertThat(found.getBranch().getName()).isEqualTo("Neubau");
        assertThat(found.getItems()).extracting(item -> item.getProduct().getName())
                .containsExactlyInAnyOrder("Kaisersemmel", "Butterkipferl");
        assertThat(found.getItems()).allSatisfy(item -> assertThat(item.getCustomerOrder()).isSameAs(found));
        assertThat(found.total()).isEqualByComparingTo("6.70");   // 6 × 0.65 + 2 × 1.40
    }

    @Test
    void verify_unit_price_is_kept_from_the_order() {
        OrderItem item = new OrderItem(1, kipferl);

        assertThat(item.getUnitPrice()).isEqualByComparingTo("1.40");
    }

    @Test
    void verify_removed_item_is_deleted() {
        CustomerOrder order = order("Familie Berger", PICKUP);
        order.addItem(new OrderItem(6, semmel));
        order.addItem(new OrderItem(2, kipferl));
        orders.saveAndFlush(order);
        flushAndClear();

        CustomerOrder found = orders.findById(order.getId()).orElseThrow();
        found.removeItem(found.getItems().getFirst());
        flushAndClear();

        assertThat(items.count()).as("orphanRemoval deletes the item").isEqualTo(1);
        assertThat(orders.findById(order.getId()).orElseThrow().getItems()).hasSize(1);
        assertThat(products.count()).as("the product stays").isEqualTo(2);
    }

    @Test
    void verify_deleting_an_order_deletes_its_items() {
        CustomerOrder order = order("Familie Berger", PICKUP);
        order.addItem(new OrderItem(6, semmel));
        orders.saveAndFlush(order);
        flushAndClear();

        orders.delete(orders.findById(order.getId()).orElseThrow());
        flushAndClear();

        assertThat(items.count()).isZero();
        assertThat(products.count()).isEqualTo(2);
    }

    @Test
    void verify_orders_to_pick_up() {
        orders.save(order("Später", PICKUP.plusHours(2)));
        orders.save(order("Früh", PICKUP));
        orders.save(order("Morgen", PICKUP.plusDays(1)));
        flushAndClear();

        Branch branch = branches.findById(neubau.getId()).orElseThrow();
        assertThat(orders.findByBranchAndPickupAtBetweenOrderByPickupAtAsc(branch, PICKUP, PICKUP.plusHours(2)))
                .extracting(CustomerOrder::getCustomerName)
                .containsExactly("Früh", "Später");
    }

    @Test
    void verify_quantity_at_least_one() {
        CustomerOrder order = order("Familie Berger", PICKUP);
        order.addItem(new OrderItem(0, semmel));

        assertThatThrownBy(() -> orders.saveAndFlush(order)).isInstanceOf(ConstraintViolationException.class);
    }

    @Test
    void verify_product_name_is_unique() {
        assertThatThrownBy(() -> products.saveAndFlush(new Product("Kaisersemmel", BigDecimal.ONE, null)))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void verify_schema() {
        assertThat(SchemaSupport.columnType(em.getEntityManager(), "order_item", "unit_price")).isEqualTo("NUMERIC(6,2) not null");
        assertThat(SchemaSupport.columnType(em.getEntityManager(), "order_item", "customer_order_id")).endsWith("not null");
        assertThat(SchemaSupport.constraintExists(em.getEntityManager(), "customer_order", "fk_customer_order_branch")).isTrue();
        assertThat(SchemaSupport.constraintExists(em.getEntityManager(), "order_item", "fk_order_item_order")).isTrue();
        assertThat(SchemaSupport.constraintExists(em.getEntityManager(), "order_item", "fk_order_item_product")).isTrue();
    }
}
