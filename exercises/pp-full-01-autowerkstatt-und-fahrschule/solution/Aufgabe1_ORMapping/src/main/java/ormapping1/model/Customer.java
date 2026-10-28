package ormapping1.model;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.OneToMany;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.data.jpa.domain.AbstractPersistable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Entity
public class Customer extends AbstractPersistable<Long> {

    @NotNull
    @Size(max = 80)
    @Column(length = 80, nullable = false)
    private String name;

    @NotNull
    @Column(length = 120, nullable = false, unique = true)
    private EmailAddress email;

    @NotNull
    @Valid
    @Embedded
    private Address address;

    @OneToMany(mappedBy = "customer", cascade = CascadeType.PERSIST)
    private List<RepairOrder> repairOrders = new ArrayList<>();

    protected Customer() {
    }

    public Customer(String name, EmailAddress email, Address address) {
        this.name = name;
        this.email = email;
        this.address = address;
    }

    public void addRepairOrder(RepairOrder order) {
        order.setCustomer(this);
        repairOrders.add(order);
    }

    public void removeRepairOrder(RepairOrder order) {
        repairOrders.remove(order);
        order.setCustomer(null);
    }

    public String getName() {
        return name;
    }

    public EmailAddress getEmail() {
        return email;
    }

    public Address getAddress() {
        return address;
    }

    public List<RepairOrder> getRepairOrders() {
        return Collections.unmodifiableList(repairOrders);
    }
}
