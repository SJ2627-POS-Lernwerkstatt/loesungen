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

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DataJpaTest
class AutowerkstattTest {

    private static final Address VIENNA = new Address("Spengergasse 20", "1050", "Wien");
    private static final LocalDate MONDAY = LocalDate.of(2026, 11, 2);

    @Autowired
    private TestEntityManager em;

    @Autowired
    private CustomerRepository customers;

    @Autowired
    private VehicleRepository vehicles;

    @Autowired
    private MechanicRepository mechanics;

    @Autowired
    private RepairOrderRepository orders;

    private Vehicle golf;
    private Mechanic mechanic;

    @BeforeEach
    void savedVehicleAndMechanic() {
        golf = vehicles.save(new Vehicle("VW Golf", new LicensePlate("W-12345A"), LocalDate.of(2027, 3, 1)));
        mechanic = mechanics.save(new Mechanic("Kurt Wagner", 2015));
    }

    private static Customer customer(String email) {
        return new Customer("Anna Gruber", new EmailAddress(email), VIENNA);
    }

    private RepairOrder order(String number, LocalDate openedOn) {
        return new RepairOrder(number, openedOn, new BigDecimal("349.90"), golf, mechanic);
    }

    private void flushAndClear() {
        em.flush();
        em.clear();
    }

    @Test
    void verify_customer_with_orders_round_trip() {
        Customer anna = customer("anna@example.com");
        anna.addRepairOrder(order("R-2026-0001", MONDAY));
        anna.addRepairOrder(order("R-2026-0002", MONDAY.plusDays(3)));
        Long id = customers.saveAndFlush(anna).getId();   // orders are saved by the cascade
        flushAndClear();

        Customer found = customers.findById(id).orElseThrow();
        assertThat(found.getEmail()).isEqualTo(new EmailAddress("anna@example.com"));
        assertThat(found.getAddress()).isEqualTo(VIENNA);
        assertThat(found.getRepairOrders()).extracting(RepairOrder::getOrderNumber)
                .containsExactlyInAnyOrder("R-2026-0001", "R-2026-0002");
        RepairOrder first = found.getRepairOrders().getFirst();
        assertThat(first.getCustomer()).isSameAs(found);
        assertThat(first.getVehicle().getLicensePlate()).isEqualTo(new LicensePlate("W-12345A"));
        assertThat(first.getAmount()).isEqualByComparingTo("349.90");
        assertThat(orders.count()).isEqualTo(2);
    }

    @Test
    void verify_order_without_mechanic() {
        Customer anna = customer("anna@example.com");
        anna.addRepairOrder(new RepairOrder("R-2026-0003", MONDAY, BigDecimal.TEN, golf, null));
        customers.saveAndFlush(anna);
        flushAndClear();

        assertThat(orders.findAll().getFirst().getMechanic()).isNull();
    }

    @Test
    void verify_helper_methods_keep_both_sides() {
        Customer anna = customer("anna@example.com");
        RepairOrder order = order("R-2026-0004", MONDAY);

        anna.addRepairOrder(order);
        assertThat(order.getCustomer()).isSameAs(anna);
        anna.removeRepairOrder(order);
        assertThat(order.getCustomer()).isNull();
        assertThat(anna.getRepairOrders()).isEmpty();
        assertThatThrownBy(() -> anna.getRepairOrders().add(order)).isInstanceOf(UnsupportedOperationException.class);
    }

    @Test
    void verify_find_orders_of_customer_between() {
        Customer anna = customer("anna@example.com");
        anna.addRepairOrder(order("R-1", MONDAY.minusDays(1)));
        anna.addRepairOrder(order("R-2", MONDAY));
        anna.addRepairOrder(order("R-3", MONDAY.plusDays(7)));
        anna.addRepairOrder(order("R-4", MONDAY.plusDays(8)));
        Customer ben = customer("ben@example.com");
        ben.addRepairOrder(order("R-5", MONDAY));
        customers.saveAndFlush(anna);
        customers.saveAndFlush(ben);
        flushAndClear();

        Customer found = customers.findById(anna.getId()).orElseThrow();
        assertThat(orders.findByCustomerAndOpenedOnBetween(found, MONDAY, MONDAY.plusDays(7)))
                .extracting(RepairOrder::getOrderNumber)
                .containsExactlyInAnyOrder("R-2", "R-3");
    }

    @Test
    void verify_find_vehicle_by_plate() {
        flushAndClear();

        assertThat(vehicles.findByLicensePlate(new LicensePlate("W-12345A"))).isPresent();
        assertThat(vehicles.findByLicensePlate(new LicensePlate("G-99999"))).isEmpty();
    }

    @Test
    void verify_email_is_unique() {
        customers.saveAndFlush(customer("anna@example.com"));

        assertThatThrownBy(() -> customers.saveAndFlush(customer("anna@example.com")))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void verify_license_plate_is_unique() {
        assertThatThrownBy(() -> vehicles.saveAndFlush(new Vehicle("Skoda", new LicensePlate("W-12345A"), null)))
                .isInstanceOf(DataIntegrityViolationException.class)
                .hasMessageContaining("UK_VEHICLE_LICENSE_PLATE");
    }

    @Test
    void verify_customer_name_is_required() {
        assertThatThrownBy(() -> customers.saveAndFlush(new Customer(null, new EmailAddress("x@example.com"), VIENNA)))
                .isInstanceOf(ConstraintViolationException.class);
    }

    @Test
    void verify_order_needs_a_customer() {
        assertThatThrownBy(() -> orders.saveAndFlush(order("R-9", MONDAY)))
                .isInstanceOf(ConstraintViolationException.class)
                .hasMessageContaining("customer");
    }

    @Test
    void verify_schema() {
        assertThat(SchemaSupport.columnType(em.getEntityManager(), "repair_order", "amount")).isEqualTo("NUMERIC(8,2) not null");
        assertThat(SchemaSupport.columnType(em.getEntityManager(), "customer", "email")).isEqualTo("CHARACTER VARYING(120) not null");
        assertThat(SchemaSupport.columnType(em.getEntityManager(), "repair_order", "mechanic_id")).doesNotContain("not null");
        // @NotNull on the @Embedded field makes the @NotNull components not null, too
        assertThat(SchemaSupport.columnType(em.getEntityManager(), "customer", "street")).isEqualTo("CHARACTER VARYING(60) not null");
        for (String fk : new String[]{"fk_repair_order_customer", "fk_repair_order_vehicle", "fk_repair_order_mechanic",
                "uk_repair_order_number"}) {
            assertThat(SchemaSupport.constraintExists(em.getEntityManager(), "repair_order", fk)).as(fk).isTrue();
        }
        assertThat(SchemaSupport.constraintExists(em.getEntityManager(), "vehicle", "uk_vehicle_license_plate")).isTrue();
    }

    @Test
    void verify_rich_types_reject_invalid_values() {
        assertThatThrownBy(() -> new LicensePlate("w-123")).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new EmailAddress("anna.example.com")).isInstanceOf(IllegalArgumentException.class);
        assertThat(new LicensePlateConverter().convertToDatabaseColumn(null)).isNull();
        assertThat(new LicensePlateConverter().convertToEntityAttribute(null)).isNull();
    }
}
