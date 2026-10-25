package ormapping.grading;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import ormapping.model.Address;
import ormapping.model.Parcel;
import ormapping.model.ServiceLevel;
import ormapping.model.Shipment;
import ormapping.model.TrackingNumber;
import ormapping.persistence.ParcelRepository;
import ormapping.persistence.ShipmentRepository;

import javax.sql.DataSource;
import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;
import static ormapping.grading.GradingSupport.assertRejected;
import static ormapping.grading.GradingSupport.column;
import static ormapping.grading.GradingSupport.foreignKeyTable;

// Default @DataJpaTest: every test runs in a transaction that is rolled back.
@DataJpaTest
class ParcelGradingTest {

    private static final Address SENDER = new Address("Spengergasse 20", "1050", "Wien", "AT");
    private static final Address RECIPIENT = new Address("Kernstockgasse 2", "8020", "Graz", "AT");

    @Autowired
    private ShipmentRepository shipmentRepository;

    @Autowired
    private ParcelRepository parcelRepository;

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private DataSource dataSource;

    // Other grading classes commit their data; start from empty tables (rolled back afterwards).
    @BeforeEach
    void clean() {
        parcelRepository.deleteAll();
        shipmentRepository.deleteAll();
        entityManager.flush();
    }

    private static Shipment shipment() {
        return new Shipment(new TrackingNumber("RR123456789AT"), SENDER, RECIPIENT, ServiceLevel.STANDARD,
                LocalDateTime.of(2026, 11, 3, 9, 15));
    }

    @Test
    @DisplayName("Parcel: speichern über die Sendung")
    void save_with_shipment() {
        Shipment shipment = shipment();
        shipment.addParcel(new Parcel("Bücher", new BigDecimal("4.20"), false));
        shipment.addParcel(new Parcel("Gläser", new BigDecimal("1.75"), true));
        shipmentRepository.save(shipment);
        entityManager.flush();
        entityManager.clear();

        assertThat(parcelRepository.count()).as("Anzahl gespeicherter Parcels nach shipmentRepository.save(shipment)").isEqualTo(2);
        Shipment found = shipmentRepository.findById(shipment.getId()).orElseThrow();
        assertThat(found.getParcels()).as("getParcels() nach dem Lesen").hasSize(2)
                .allSatisfy(p -> assertThat(p.getShipment()).as("getShipment() eines Parcels").isEqualTo(found));
        Parcel glass = found.getParcels().stream().filter(Parcel::isFragile).findFirst().orElseThrow();
        assertThat(glass.getContents()).isEqualTo("Gläser");
        assertThat(glass.getWeightKg()).isEqualByComparingTo("1.75");
    }

    @Test
    @DisplayName("addParcel setzt beide Seiten")
    void add_parcel_sets_both_sides() {
        Shipment shipment = shipment();
        Parcel parcel = new Parcel("Bücher", new BigDecimal("4.20"), false);

        shipment.addParcel(parcel);

        assertThat(shipment.getParcels()).as("shipment.getParcels()").containsExactly(parcel);
        assertThat(parcel.getShipment()).as("parcel.getShipment()").isSameAs(shipment);
    }

    @Test
    @DisplayName("getParcels lässt sich von außen nicht ändern")
    void parcels_encapsulated() {
        Shipment shipment = shipment();

        catchThrowable(() -> shipment.getParcels().add(new Parcel("Bücher", new BigDecimal("4.20"), false)));

        assertThat(shipment.getParcels()).as("getParcels().add(...) darf die Liste der Sendung nicht ändern").isEmpty();
    }

    @Test
    @DisplayName("removeParcel löscht das Paket")
    void remove_parcel_deletes_it() {
        Shipment shipment = shipment();
        Parcel books = new Parcel("Bücher", new BigDecimal("4.20"), false);
        shipment.addParcel(books);
        shipment.addParcel(new Parcel("Gläser", new BigDecimal("1.75"), true));
        shipmentRepository.save(shipment);
        entityManager.flush();

        shipment.removeParcel(books);
        entityManager.flush();
        entityManager.clear();

        assertThat(parcelRepository.findAll()).as("Parcels nach removeParcel").extracting(Parcel::getContents)
                .containsExactly("Gläser");
    }

    @Test
    @DisplayName("Sendung löschen löscht ihre Pakete")
    void delete_shipment_deletes_parcels() {
        Shipment shipment = shipment();
        shipment.addParcel(new Parcel("Bücher", new BigDecimal("4.20"), false));
        shipmentRepository.save(shipment);
        entityManager.flush();
        assertThat(parcelRepository.count()).as("Parcels vor dem Löschen der Sendung").isEqualTo(1);

        shipmentRepository.delete(shipment);
        entityManager.flush();

        assertThat(parcelRepository.count()).as("Parcels nach dem Löschen der Sendung").isZero();
    }

    @Test
    @DisplayName("Parcel ohne Sendung wird abgelehnt")
    void parcel_without_shipment() {
        assertRejected(() -> parcelRepository.saveAndFlush(new Parcel("Bücher", new BigDecimal("4.20"), false)), "Parcel ohne Shipment");
    }

    @Test
    @DisplayName("Parcel: weightKg mit Precision 5 und Scale 2")
    void weight_precision() throws Exception {
        assertThat(column(dataSource, "PARCEL", "WEIGHT_KG")).as("Spalte WEIGHT_KG in PARCEL").hasValueSatisfying(c -> {
            assertThat(c.precision()).as("Precision").isEqualTo(5);
            assertThat(c.scale()).as("Scale").isEqualTo(2);
        });
    }

    @Test
    @DisplayName("Fremdschlüssel fk_parcel_shipment")
    void foreign_key_name() throws Exception {
        assertThat(foreignKeyTable(dataSource, "FK_PARCEL_SHIPMENT")).as("Fremdschlüssel FK_PARCEL_SHIPMENT").hasValue("PARCEL");
    }
}
