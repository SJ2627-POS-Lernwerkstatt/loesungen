package ormapping.grading;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import ormapping.model.Address;
import ormapping.model.ServiceLevel;
import ormapping.model.ServiceLevelConverter;
import ormapping.model.Shipment;
import ormapping.model.TrackingNumber;
import ormapping.persistence.ParcelRepository;
import ormapping.persistence.ShipmentRepository;

import javax.sql.DataSource;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.catchThrowable;
import static ormapping.grading.GradingSupport.assertRejected;
import static ormapping.grading.GradingSupport.column;
import static ormapping.grading.GradingSupport.firstValue;

// Every save runs in its own transaction, so a rejected save does not affect the next check.
@DataJpaTest
@Transactional(propagation = Propagation.NOT_SUPPORTED)
class ShipmentGradingTest {

    private static final Address SENDER = new Address("Spengergasse 20", "1050", "Wien", "AT");
    private static final Address RECIPIENT = new Address("Kernstockgasse 2", "8020", "Graz", "AT");
    private static final LocalDateTime CREATED = LocalDateTime.of(2026, 11, 3, 9, 15);

    @Autowired
    private ShipmentRepository shipmentRepository;

    @Autowired
    private ParcelRepository parcelRepository;

    @Autowired
    private DataSource dataSource;

    @BeforeEach
    void clean() {
        parcelRepository.deleteAll();
        shipmentRepository.deleteAll();
    }

    private static Shipment shipment(String trackingNumber, Address sender, Address recipient, ServiceLevel level) {
        return new Shipment(new TrackingNumber(trackingNumber), sender, recipient, level, CREATED);
    }

    @Test
    @DisplayName("Shipment: speichern und lesen mit Absender und Empfänger")
    void save_and_read() {
        Shipment saved = shipmentRepository.saveAndFlush(shipment("RR123456789AT", SENDER, RECIPIENT, ServiceLevel.SAME_DAY));

        assertThat(shipmentRepository.findById(saved.getId())).hasValueSatisfying(found -> {
            assertThat(found.getTrackingNumber()).as("trackingNumber").isEqualTo(new TrackingNumber("RR123456789AT"));
            assertThat(found.getSender()).as("sender").isEqualTo(SENDER);
            assertThat(found.getRecipient()).as("recipient").isEqualTo(RECIPIENT);
            assertThat(found.getServiceLevel()).as("serviceLevel").isEqualTo(ServiceLevel.SAME_DAY);
            assertThat(found.getCreatedAt()).as("createdAt").isEqualTo(CREATED);
        });
    }

    @Test
    @DisplayName("Shipment: Spalten sender_* und recipient_*")
    void address_columns() throws Exception {
        for (String part : new String[]{"STREET", "ZIP", "CITY", "COUNTRY"}) {
            assertThat(column(dataSource, "SHIPMENT", "SENDER_" + part)).as("Spalte SENDER_" + part + " in SHIPMENT").isPresent();
            assertThat(column(dataSource, "SHIPMENT", "RECIPIENT_" + part)).as("Spalte RECIPIENT_" + part + " in SHIPMENT").isPresent();
        }
    }

    @Test
    @DisplayName("Shipment: sender und recipient sind Pflicht")
    void addresses_required() {
        assertRejected(() -> shipmentRepository.saveAndFlush(shipment("RR123456789AT", null, RECIPIENT, ServiceLevel.STANDARD)), "Shipment ohne sender");
        assertRejected(() -> shipmentRepository.saveAndFlush(shipment("RR123456780AT", SENDER, null, ServiceLevel.STANDARD)), "Shipment ohne recipient");
    }

    @Test
    @DisplayName("Address: zip hat 4 bis 5 Zeichen")
    void zip_length() {
        assertRejected(() -> shipmentRepository.saveAndFlush(shipment("RR123456789AT",
                new Address("Spengergasse 20", "105", "Wien", "AT"), RECIPIENT, ServiceLevel.STANDARD)), "sender.zip mit 3 Zeichen");
        assertRejected(() -> shipmentRepository.saveAndFlush(shipment("RR123456780AT", SENDER,
                new Address("Kernstockgasse 2", "802000", "Graz", "AT"), ServiceLevel.STANDARD)), "recipient.zip mit 6 Zeichen");
        shipmentRepository.saveAndFlush(shipment("RR123456781DE", SENDER,
                new Address("Unter den Linden 1", "10117", "Berlin", "DE"), ServiceLevel.STANDARD));
    }

    @Test
    @DisplayName("Address: country hat 2 Zeichen")
    void country_length() {
        assertRejected(() -> shipmentRepository.saveAndFlush(shipment("RR123456789AT",
                new Address("Spengergasse 20", "1050", "Wien", "AUT"), RECIPIENT, ServiceLevel.STANDARD)), "sender.country mit 3 Zeichen");
        assertRejected(() -> shipmentRepository.saveAndFlush(shipment("RR123456780AT", SENDER,
                new Address("Kernstockgasse 2", "8020", "Graz", "A"), ServiceLevel.STANDARD)), "recipient.country mit 1 Zeichen");
    }

    @Test
    @DisplayName("Shipment: trackingNumber ist eindeutig")
    void tracking_number_unique() {
        shipmentRepository.saveAndFlush(shipment("RR123456789AT", SENDER, RECIPIENT, ServiceLevel.STANDARD));

        assertRejected(() -> shipmentRepository.saveAndFlush(shipment("RR123456789AT", RECIPIENT, SENDER, ServiceLevel.ECONOMY)),
                "zweite Sendung mit derselben trackingNumber");
    }

    @Test
    @DisplayName("Shipment: trackingNumber in einer Spalte")
    void tracking_number_column() throws Exception {
        shipmentRepository.saveAndFlush(shipment("CP000000001DE", SENDER, RECIPIENT, ServiceLevel.STANDARD));

        assertThat(firstValue(dataSource, "SHIPMENT", "TRACKING_NUMBER")).as("Wert der Spalte TRACKING_NUMBER").hasValue("CP000000001DE");
    }

    @Test
    @DisplayName("Shipment: serviceLevel wird als Code gespeichert")
    void service_level_stored_as_code() throws Exception {
        shipmentRepository.saveAndFlush(shipment("RR123456789AT", SENDER, RECIPIENT, ServiceLevel.EXPRESS));

        assertThat(firstValue(dataSource, "SHIPMENT", "SERVICE_LEVEL")).as("Wert der Spalte SERVICE_LEVEL für EXPRESS").hasValue("X");
    }

    @Test
    @DisplayName("Shipment: serviceLevel ist Pflicht")
    void service_level_required() {
        assertRejected(() -> shipmentRepository.saveAndFlush(shipment("RR123456789AT", SENDER, RECIPIENT, null)), "Shipment ohne serviceLevel");
    }

    @Test
    @DisplayName("ServiceLevel: Codes und fromCode")
    void service_level_codes() {
        assertThat(ServiceLevel.ECONOMY.getCode()).isEqualTo("E");
        assertThat(ServiceLevel.STANDARD.getCode()).isEqualTo("S");
        assertThat(ServiceLevel.EXPRESS.getCode()).isEqualTo("X");
        assertThat(ServiceLevel.SAME_DAY.getCode()).isEqualTo("D");
        assertThat(ServiceLevel.fromCode("D")).isEqualTo(ServiceLevel.SAME_DAY);
        assertThatThrownBy(() -> ServiceLevel.fromCode("Q")).as("fromCode(\"Q\")").isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    @DisplayName("ServiceLevelConverter: null-sicher")
    void converter_null_safe() {
        ServiceLevelConverter converter = new ServiceLevelConverter();

        assertThat(catchThrowable(() -> converter.convertToDatabaseColumn(null))).as("convertToDatabaseColumn(null)").isNull();
        assertThat(converter.convertToDatabaseColumn(null)).isNull();
        assertThat(catchThrowable(() -> converter.convertToEntityAttribute(null))).as("convertToEntityAttribute(null)").isNull();
        assertThat(converter.convertToEntityAttribute(null)).isNull();
    }
}
