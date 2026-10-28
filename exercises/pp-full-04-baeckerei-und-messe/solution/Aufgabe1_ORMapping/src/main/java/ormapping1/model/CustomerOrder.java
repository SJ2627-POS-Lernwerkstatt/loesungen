package ormapping1.model;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.data.jpa.domain.AbstractPersistable;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** "order" is a reserved word in SQL and JPQL, hence CustomerOrder. */
@Entity
public class CustomerOrder extends AbstractPersistable<Long> {

    @NotNull
    @Column(nullable = false)
    private LocalDate orderedOn;

    @NotNull
    @Column(nullable = false)
    private LocalDateTime pickupAt;

    @NotNull
    @Size(max = 80)
    @Column(length = 80, nullable = false)
    private String customerName;

    @NotNull
    @ManyToOne
    @JoinColumn(name = "branch_id", nullable = false, foreignKey = @ForeignKey(name = "fk_customer_order_branch"))
    private Branch branch;

    /** Composition: the items live and die with their order. */
    @OneToMany(mappedBy = "customerOrder", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<@Valid OrderItem> items = new ArrayList<>();

    protected CustomerOrder() {
    }

    public CustomerOrder(LocalDate orderedOn, LocalDateTime pickupAt, String customerName, Branch branch) {
        this.orderedOn = orderedOn;
        this.pickupAt = pickupAt;
        this.customerName = customerName;
        this.branch = branch;
    }

    public void addItem(OrderItem item) {
        item.setCustomerOrder(this);
        items.add(item);
    }

    /** With orphanRemoval the removed item is deleted at the next flush. */
    public void removeItem(OrderItem item) {
        items.remove(item);
        item.setCustomerOrder(null);
    }

    /** Sum of quantity × unit price of all items; not stored. */
    public BigDecimal total() {
        return items.stream()
                .map(item -> item.getUnitPrice().multiply(BigDecimal.valueOf(item.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public LocalDate getOrderedOn() {
        return orderedOn;
    }

    public LocalDateTime getPickupAt() {
        return pickupAt;
    }

    public String getCustomerName() {
        return customerName;
    }

    public Branch getBranch() {
        return branch;
    }

    public List<OrderItem> getItems() {
        return Collections.unmodifiableList(items);
    }
}
