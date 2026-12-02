package ormapping.events.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.PrimaryKeyJoinColumn;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@PrimaryKeyJoinColumn(foreignKey = @ForeignKey(name = "fk_ball_event"))
public class Ball extends Event {

    @NotNull
    @Size(max = 40)
    @Column(length = 40, nullable = false)
    private String dressCode;

    @NotNull
    @DecimalMin("0.00")
    @Digits(integer = 4, fraction = 2)
    @Column(precision = 6, scale = 2, nullable = false)
    private BigDecimal ticketPrice;

    protected Ball() {
    }

    public Ball(String title, LocalDate heldOn, Location location, String dressCode, BigDecimal ticketPrice) {
        super(title, heldOn, location);
        this.dressCode = dressCode;
        this.ticketPrice = ticketPrice;
    }

    public String getDressCode() {
        return dressCode;
    }

    public BigDecimal getTicketPrice() {
        return ticketPrice;
    }
}
