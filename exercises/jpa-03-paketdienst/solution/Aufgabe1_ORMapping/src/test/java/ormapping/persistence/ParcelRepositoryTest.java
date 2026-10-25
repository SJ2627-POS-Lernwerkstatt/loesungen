package ormapping.persistence;

import jakarta.validation.ConstraintViolationException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import ormapping.model.Parcel;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DataJpaTest
class ParcelRepositoryTest {

    @Autowired
    private ParcelRepository parcelRepository;

    @Test
    void verify_parcel_without_shipment_is_rejected() {
        Parcel parcel = new Parcel("Bücher", new BigDecimal("4.20"), false);

        assertThatThrownBy(() -> parcelRepository.saveAndFlush(parcel)).isInstanceOf(ConstraintViolationException.class);
    }
}
