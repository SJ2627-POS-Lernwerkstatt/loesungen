package ormapping.persistence;

import jakarta.validation.ConstraintViolationException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.jdbc.core.JdbcTemplate;
import ormapping.model.Address;
import ormapping.model.Parcel;
import ormapping.model.ServiceLevel;
import ormapping.model.Shipment;
import ormapping.model.TrackingNumber;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DataJpaTest
class ShipmentRepositoryTest {

    private static final Address SENDER = new Address("Spengergasse 20", "1050", "Wien", "AT");
    private static final Address RECIPIENT = new Address("Kernstockgasse 2", "8020", "Graz", "AT");

    @Autowired
    private ShipmentRepository shipmentRepository;

    @Autowired
    private ParcelRepository parcelRepository;

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private static Shipment shipment(String trackingNumber) {
        return new Shipment(new TrackingNumber(trackingNumber), SENDER, RECIPIENT, ServiceLevel.EXPRESS,
                LocalDateTime.of(2026, 11, 3, 9, 15));
    }

    @Test
    void verify_save_and_read() {
        Shipment saved = shipmentRepository.save(shipment("RR123456789AT"));
        entityManager.flush();
        entityManager.clear();

        Shipment found = shipmentRepository.findById(saved.getId()).orElseThrow();
        assertThat(found.getTrackingNumber()).isEqualTo(new TrackingNumber("RR123456789AT"));
        assertThat(found.getSender()).isEqualTo(SENDER);
        assertThat(found.getRecipient()).isEqualTo(RECIPIENT);
        assertThat(found.getServiceLevel()).isEqualTo(ServiceLevel.EXPRESS);
        assertThat(found.getCreatedAt()).isEqualTo(LocalDateTime.of(2026, 11, 3, 9, 15));
    }

    @Test
    void verify_columns() {
        shipmentRepository.saveAndFlush(shipment("RR123456789AT"));

        assertThat(jdbcTemplate.queryForObject("select service_level from shipment", String.class)).isEqualTo("X");
        assertThat(jdbcTemplate.queryForObject("select tracking_number from shipment", String.class)).isEqualTo("RR123456789AT");
        assertThat(jdbcTemplate.queryForObject("select sender_city from shipment", String.class)).isEqualTo("Wien");
        assertThat(jdbcTemplate.queryForObject("select recipient_city from shipment", String.class)).isEqualTo("Graz");
    }

    @Test
    void verify_invalid_address_is_rejected() {
        Shipment shipment = new Shipment(new TrackingNumber("RR123456789AT"), SENDER,
                new Address("Kernstockgasse 2", "802", "Graz", "AUT"), ServiceLevel.STANDARD, LocalDateTime.now());

        assertThatThrownBy(() -> shipmentRepository.saveAndFlush(shipment)).isInstanceOf(ConstraintViolationException.class);
    }

    @Test
    void verify_shipment_with_parcels() {
        Shipment shipment = shipment("RR123456789AT");
        shipment.addParcel(new Parcel("Bücher", new BigDecimal("4.20"), false));
        shipment.addParcel(new Parcel("Gläser", new BigDecimal("1.75"), true));
        shipmentRepository.save(shipment);
        entityManager.flush();
        entityManager.clear();

        Shipment found = shipmentRepository.findById(shipment.getId()).orElseThrow();
        assertThat(found.getParcels()).extracting(Parcel::getContents).containsExactlyInAnyOrder("Bücher", "Gläser");
        assertThat(found.getParcels()).allSatisfy(p -> assertThat(p.getShipment()).isEqualTo(found));
    }

    @Test
    void verify_removed_parcel_is_deleted() {
        Shipment shipment = shipment("RR123456789AT");
        Parcel books = new Parcel("Bücher", new BigDecimal("4.20"), false);
        shipment.addParcel(books);
        shipment.addParcel(new Parcel("Gläser", new BigDecimal("1.75"), true));
        shipmentRepository.save(shipment);
        entityManager.flush();

        shipment.removeParcel(books);
        entityManager.flush();
        entityManager.clear();

        assertThat(parcelRepository.findAll()).extracting(Parcel::getContents).containsExactly("Gläser");
    }

    @Test
    void verify_deleting_shipment_deletes_parcels() {
        Shipment shipment = shipment("RR123456789AT");
        shipment.addParcel(new Parcel("Bücher", new BigDecimal("4.20"), false));
        shipmentRepository.save(shipment);
        entityManager.flush();

        shipmentRepository.delete(shipment);
        entityManager.flush();

        assertThat(parcelRepository.count()).isZero();
    }
}
