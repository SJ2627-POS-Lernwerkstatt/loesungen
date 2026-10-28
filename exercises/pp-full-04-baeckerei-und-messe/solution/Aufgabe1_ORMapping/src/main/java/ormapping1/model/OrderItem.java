package ormapping1.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import org.springframework.data.jpa.domain.AbstractPersistable;

import java.math.BigDecimal;

@Entity
public class OrderItem extends AbstractPersistable<Long> {

    @NotNull
    @Min(1)
    @Column(nullable = false)
    private Integer quantity;

    /** Price at the time of ordering – the product price may change later. */
    @NotNull
    @Column(precision = 6, scale = 2, nullable = false)
    private BigDecimal unitPrice;

    @NotNull
    @ManyToOne
    @JoinColumn(name = "product_id", nullable = false, foreignKey = @ForeignKey(name = "fk_order_item_product"))
    private Product product;

    @NotNull
    @ManyToOne
    @JoinColumn(name = "customer_order_id", nullable = false, foreignKey = @ForeignKey(name = "fk_order_item_order"))
    private CustomerOrder customerOrder;

    protected OrderItem() {
    }

    /** The unit price is taken from the product. */
    public OrderItem(Integer quantity, Product product) {
        this.quantity = quantity;
        this.product = product;
        this.unitPrice = product.getPrice();
    }

    /** Only via {@link CustomerOrder#addItem}, which keeps both sides in sync. */
    void setCustomerOrder(CustomerOrder customerOrder) {
        this.customerOrder = customerOrder;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public BigDecimal getUnitPrice() {
        return unitPrice;
    }

    public Product getProduct() {
        return product;
    }

    public CustomerOrder getCustomerOrder() {
        return customerOrder;
    }
}
