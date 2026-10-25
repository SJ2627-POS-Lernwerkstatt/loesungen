package ormapping.model;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.OneToMany;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import org.hibernate.annotations.EmbeddedColumnNaming;
import org.springframework.data.jpa.domain.AbstractPersistable;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Entity
public class Shipment extends AbstractPersistable<Long> {

    @NotNull
    @Column(length = 13, nullable = false, unique = true)
    private TrackingNumber trackingNumber;

    @NotNull
    @Valid
    @Embedded
    @EmbeddedColumnNaming("sender_%s")
    private Address sender;

    @NotNull
    @Valid
    @Embedded
    @EmbeddedColumnNaming("recipient_%s")
    private Address recipient;

    @NotNull
    @Column(nullable = false)
    private ServiceLevel serviceLevel;

    @NotNull
    @Column(nullable = false)
    private LocalDateTime createdAt;

    // Composition: a parcel only exists inside its shipment.
    @OneToMany(mappedBy = "shipment", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Parcel> parcels = new ArrayList<>();

    protected Shipment() {
    }

    public Shipment(TrackingNumber trackingNumber, Address sender, Address recipient, ServiceLevel serviceLevel,
                    LocalDateTime createdAt) {
        this.trackingNumber = trackingNumber;
        this.sender = sender;
        this.recipient = recipient;
        this.serviceLevel = serviceLevel;
        this.createdAt = createdAt;
    }

    public TrackingNumber getTrackingNumber() {
        return trackingNumber;
    }

    public Address getSender() {
        return sender;
    }

    public Address getRecipient() {
        return recipient;
    }

    public ServiceLevel getServiceLevel() {
        return serviceLevel;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public List<Parcel> getParcels() {
        return Collections.unmodifiableList(parcels);
    }

    public void addParcel(Parcel parcel) {
        parcels.add(parcel);
        parcel.setShipment(this);
    }

    public void removeParcel(Parcel parcel) {
        parcels.remove(parcel);
        parcel.setShipment(null);
    }
}
