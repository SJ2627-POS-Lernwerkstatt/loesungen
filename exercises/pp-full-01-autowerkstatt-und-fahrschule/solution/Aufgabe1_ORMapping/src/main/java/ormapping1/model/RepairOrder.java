package ormapping1.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.data.jpa.domain.AbstractPersistable;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(uniqueConstraints = @UniqueConstraint(name = "uk_repair_order_number", columnNames = "order_number"))
public class RepairOrder extends AbstractPersistable<Long> {

    @NotNull
    @Size(max = 12)
    @Column(name = "order_number", length = 12, nullable = false)
    private String orderNumber;

    @NotNull
    @Column(nullable = false)
    private LocalDate openedOn;

    @NotNull
    @Column(precision = 8, scale = 2, nullable = false)
    private BigDecimal amount;

    @NotNull
    @ManyToOne
    @JoinColumn(name = "customer_id", nullable = false, foreignKey = @ForeignKey(name = "fk_repair_order_customer"))
    private Customer customer;

    @NotNull
    @ManyToOne
    @JoinColumn(name = "vehicle_id", nullable = false, foreignKey = @ForeignKey(name = "fk_repair_order_vehicle"))
    private Vehicle vehicle;

    /** Not yet assigned to a mechanic: null. */
    @ManyToOne
    @JoinColumn(name = "mechanic_id", foreignKey = @ForeignKey(name = "fk_repair_order_mechanic"))
    private Mechanic mechanic;

    protected RepairOrder() {
    }

    public RepairOrder(String orderNumber, LocalDate openedOn, BigDecimal amount, Vehicle vehicle, Mechanic mechanic) {
        this.orderNumber = orderNumber;
        this.openedOn = openedOn;
        this.amount = amount;
        this.vehicle = vehicle;
        this.mechanic = mechanic;
    }

    /** Only via {@link Customer#addRepairOrder}, which keeps both sides in sync. */
    void setCustomer(Customer customer) {
        this.customer = customer;
    }

    public void assignMechanic(Mechanic mechanic) {
        this.mechanic = mechanic;
    }

    public String getOrderNumber() {
        return orderNumber;
    }

    public LocalDate getOpenedOn() {
        return openedOn;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public Customer getCustomer() {
        return customer;
    }

    public Vehicle getVehicle() {
        return vehicle;
    }

    public Mechanic getMechanic() {
        return mechanic;
    }
}
