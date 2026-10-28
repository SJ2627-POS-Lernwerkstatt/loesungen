package ormapping2.persistence;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.dao.DataIntegrityViolationException;
import ormapping2.model.*;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DataJpaTest
class BootshafenTest {

    private static final LocalDate SPRING = LocalDate.of(2026, 4, 1);

    @Autowired
    private TestEntityManager em;

    @Autowired
    private OwnerRepository owners;

    @Autowired
    private BerthRepository berths;

    @Autowired
    private BoatRepository boats;

    private Berth a1;
    private Berth a2;

    @BeforeEach
    void savedBerths() {
        a1 = berths.save(new Berth("A-01", new BigDecimal("8.50")));
        a2 = berths.save(new Berth("A-02", new BigDecimal("12.00")));
    }

    private static Owner owner() {
        return new Owner("Karin Stadler", new Address("Uferweg 3", "4865", "Nußdorf"));
    }

    private static Boat boat(String name, String registration, String length) {
        return new Boat(name, new RegistrationNumber(registration), new BigDecimal(length));
    }

    private void flushAndClear() {
        em.flush();
        em.clear();
    }

    @Test
    void verify_boat_with_berth_and_maintenances_round_trip() {
        Owner karin = owner();
        Boat seeadler = boat("Seeadler", "AT-123456", "7.80");
        seeadler.assignBerth(a1);
        seeadler.addMaintenance(new Maintenance(SPRING, new BigDecimal("450.00"), "Unterwasseranstrich"));
        seeadler.addMaintenance(new Maintenance(SPRING.plusMonths(6), new BigDecimal("120.50"), "Motorservice"));
        karin.addBoat(seeadler);
        owners.saveAndFlush(karin);   // the boat is saved by the cascade, the maintenances with the boat
        flushAndClear();

        Boat found = boats.findById(seeadler.getId()).orElseThrow();
        assertThat(found.getOwner().getName()).isEqualTo("Karin Stadler");
        assertThat(found.getBerth().getLabel()).isEqualTo("A-01");
        assertThat(found.getMaintenances()).extracting(Maintenance::description)
                .containsExactly("Unterwasseranstrich", "Motorservice");
        assertThatThrownBy(() -> found.getMaintenances().add(null)).isInstanceOf(UnsupportedOperationException.class);
    }

    @Test
    void verify_maintenances_are_rows_of_boat_maintenances() {
        Owner karin = owner();
        Boat seeadler = boat("Seeadler", "AT-123456", "7.80");
        seeadler.addMaintenance(new Maintenance(SPRING, new BigDecimal("450.00"), "Unterwasseranstrich"));
        karin.addBoat(seeadler);
        owners.saveAndFlush(karin);

        Object count = em.getEntityManager()
                .createNativeQuery("select count(*) from boat_maintenances where boat_id = ?1")
                .setParameter(1, seeadler.getId())
                .getSingleResult();
        assertThat(((Number) count).intValue()).isEqualTo(1);
    }

    @Test
    void verify_one_boat_per_berth() {
        Owner karin = owner();
        Boat seeadler = boat("Seeadler", "AT-123456", "7.80");
        Boat moewe = boat("Möwe", "AT-654321", "6.00");
        seeadler.assignBerth(a1);
        moewe.assignBerth(a1);
        karin.addBoat(seeadler);
        karin.addBoat(moewe);

        assertThatThrownBy(() -> owners.saveAndFlush(karin)).isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void verify_boat_must_fit_the_berth() {
        Boat yacht = boat("Albatros", "AT-111111", "10.20");

        assertThatThrownBy(() -> yacht.assignBerth(a1)).isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("too long");
        yacht.assignBerth(a2);
        assertThat(yacht.getBerth()).isSameAs(a2);
        boat("Exakt", "AT-222222", "8.50").assignBerth(a1);   // exactly the maximum length fits
    }

    @Test
    void verify_find_by_berth_and_without_berth() {
        Owner karin = owner();
        Boat seeadler = boat("Seeadler", "AT-123456", "7.80");
        seeadler.assignBerth(a2);
        karin.addBoat(seeadler);
        karin.addBoat(boat("Möwe", "AT-654321", "6.00"));
        owners.saveAndFlush(karin);
        flushAndClear();

        assertThat(boats.findByBerth(berths.findById(a2.getId()).orElseThrow()))
                .hasValueSatisfying(boat -> assertThat(boat.getName()).isEqualTo("Seeadler"));
        assertThat(boats.findByBerth(berths.findById(a1.getId()).orElseThrow())).isEmpty();
        assertThat(boats.findByBerthIsNull()).extracting(Boat::getName).containsExactly("Möwe");
    }

    @Test
    void verify_total_maintenance_costs() {
        Owner karin = owner();
        Boat seeadler = boat("Seeadler", "AT-123456", "7.80");
        seeadler.addMaintenance(new Maintenance(SPRING, new BigDecimal("450.00"), "Unterwasseranstrich"));
        seeadler.addMaintenance(new Maintenance(SPRING.plusMonths(6), new BigDecimal("120.50"), "Motorservice"));
        Boat moewe = boat("Möwe", "AT-654321", "6.00");
        karin.addBoat(seeadler);
        karin.addBoat(moewe);
        owners.saveAndFlush(karin);
        flushAndClear();

        assertThat(boats.totalMaintenanceCosts(boats.findById(seeadler.getId()).orElseThrow()))
                .isEqualByComparingTo("570.50");
        assertThat(boats.totalMaintenanceCosts(boats.findById(moewe.getId()).orElseThrow())).isNull();
    }

    @Test
    void verify_registration_number_is_unique() {
        Owner karin = owner();
        karin.addBoat(boat("Seeadler", "AT-123456", "7.80"));
        karin.addBoat(boat("Kopie", "AT-123456", "5.00"));

        assertThatThrownBy(() -> owners.saveAndFlush(karin)).isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void verify_schema() {
        assertThat(SchemaSupport.columnType(em.getEntityManager(), "boat_maintenances", "costs")).isEqualTo("NUMERIC(8,2) not null");
        assertThat(SchemaSupport.columnType(em.getEntityManager(), "boat_maintenances", "boat_id")).endsWith("not null");
        assertThat(SchemaSupport.columnType(em.getEntityManager(), "boat", "berth_id")).doesNotContain("not null");
        assertThat(SchemaSupport.constraintExists(em.getEntityManager(), "boat", "fk_boat_owner")).isTrue();
        assertThat(SchemaSupport.constraintExists(em.getEntityManager(), "boat", "fk_boat_berth")).isTrue();
        assertThat(SchemaSupport.constraintExists(em.getEntityManager(), "boat_maintenances", "fk_boat_maintenances_boat")).isTrue();
    }

    @Test
    void verify_rich_type() {
        assertThatThrownBy(() -> new RegistrationNumber("AT123456")).isInstanceOf(IllegalArgumentException.class);
        assertThat(new RegistrationNumberConverter().convertToEntityAttribute(null)).isNull();
    }
}
