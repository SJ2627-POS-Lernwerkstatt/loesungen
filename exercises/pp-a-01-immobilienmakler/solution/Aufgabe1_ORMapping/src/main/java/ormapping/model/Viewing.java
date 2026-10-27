package ormapping.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.data.jpa.domain.AbstractPersistable;

import java.time.LocalDateTime;

@Entity
public class Viewing extends AbstractPersistable<Long> {

    @NotNull
    @Column(nullable = false)
    private LocalDateTime scheduledAt;

    @Size(max = 200)
    @Column(length = 200)
    private String note;

    @NotNull
    @ManyToOne
    @JoinColumn(name = "property_id", foreignKey = @ForeignKey(name = "fk_viewing_property"), nullable = false)
    private Property property;

    @NotNull
    @ManyToOne
    @JoinColumn(name = "buyer_id", foreignKey = @ForeignKey(name = "fk_viewing_buyer"), nullable = false)
    private Buyer buyer;

    protected Viewing() {
    }

    public Viewing(LocalDateTime scheduledAt, String note) {
        this.scheduledAt = scheduledAt;
        this.note = note;
    }

    // Called by the helper methods of Property and Buyer; set both sides or saving fails.
    public void setProperty(Property property) {
        this.property = property;
    }

    public void setBuyer(Buyer buyer) {
        this.buyer = buyer;
    }

    public LocalDateTime getScheduledAt() {
        return scheduledAt;
    }

    public String getNote() {
        return note;
    }

    public Property getProperty() {
        return property;
    }

    public Buyer getBuyer() {
        return buyer;
    }
}
