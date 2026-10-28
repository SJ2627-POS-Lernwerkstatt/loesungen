package ormapping2.model;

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

/** A label is unique within its fair, not across all fairs. */
@Entity
@Table(uniqueConstraints = @UniqueConstraint(name = "uk_hall_fair_label", columnNames = {"fair_id", "label"}))
public class Hall extends AbstractPersistable<Long> {

    @NotNull
    @Size(max = 20)
    @Column(name = "label", length = 20, nullable = false)
    private String label;

    @NotNull
    @ManyToOne
    @JoinColumn(name = "fair_id", nullable = false, foreignKey = @ForeignKey(name = "fk_hall_fair"))
    private Fair fair;

    protected Hall() {
    }

    public Hall(String label) {
        this.label = label;
    }

    /** Only via {@link Fair#addHall}, which keeps both sides in sync. */
    void setFair(Fair fair) {
        this.fair = fair;
    }

    public String getLabel() {
        return label;
    }

    public Fair getFair() {
        return fair;
    }
}
