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
import java.time.LocalDate;

@Entity
public class Bike extends AbstractPersistable<Long> {

    @NotNull
    @Column(length = 8, nullable = false, unique = true)
    private InventoryNumber inventoryNumber;

    @NotNull
    @Size(max = 64)
    @Column(length = 64, nullable = false)
    private String model;

    @NotNull
    @Column(nullable = false)
    private BikeType type;

    // "year" is a reserved word in H2.
    @NotNull
    @Column(name = "build_year", nullable = false)
    private Integer year;

    @NotNull
    @Column(precision = 7, scale = 2, nullable = false)
    private BigDecimal purchasePrice;

    private LocalDate purchasedAt;

    private boolean electric;

    @ManyToOne
    @JoinColumn(name = "station_id", foreignKey = @ForeignKey(name = "fk_bike_station"))
    private Station station;

    protected Bike() {
    }

    public Bike(InventoryNumber inventoryNumber, String model, BikeType type, Integer year,
                BigDecimal purchasePrice, LocalDate purchasedAt, boolean electric) {
        this.inventoryNumber = inventoryNumber;
        this.model = model;
        this.type = type;
        this.year = year;
        this.purchasePrice = purchasePrice;
        this.purchasedAt = purchasedAt;
        this.electric = electric;
    }

    void setStation(Station station) {
        this.station = station;
    }

    public InventoryNumber getInventoryNumber() {
        return inventoryNumber;
    }

    public String getModel() {
        return model;
    }

    public BikeType getType() {
        return type;
    }

    public Integer getYear() {
        return year;
    }

    public BigDecimal getPurchasePrice() {
        return purchasePrice;
    }

    public LocalDate getPurchasedAt() {
        return purchasedAt;
    }

    public boolean isElectric() {
        return electric;
    }

    public Station getStation() {
        return station;
    }
}
