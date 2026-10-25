package ormapping.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.data.jpa.domain.AbstractPersistable;

import java.math.BigDecimal;

@Entity
public class Parcel extends AbstractPersistable<Long> {

    @NotNull
    @Size(max = 64)
    @Column(length = 64, nullable = false)
    private String contents;

    @NotNull
    @Column(precision = 5, scale = 2, nullable = false)
    private BigDecimal weightKg;

    private boolean fragile;

    @NotNull
    @ManyToOne
    @JoinColumn(name = "shipment_id", nullable = false, foreignKey = @ForeignKey(name = "fk_parcel_shipment"))
    private Shipment shipment;

    protected Parcel() {
    }

    public Parcel(String contents, BigDecimal weightKg, boolean fragile) {
        this.contents = contents;
        this.weightKg = weightKg;
        this.fragile = fragile;
    }

    public String getContents() {
        return contents;
    }

    public BigDecimal getWeightKg() {
        return weightKg;
    }

    public boolean isFragile() {
        return fragile;
    }

    public Shipment getShipment() {
        return shipment;
    }

    void setShipment(Shipment shipment) {
        this.shipment = shipment;
    }
}
