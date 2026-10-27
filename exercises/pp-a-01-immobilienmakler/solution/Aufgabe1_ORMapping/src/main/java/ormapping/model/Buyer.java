package ormapping.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.OneToMany;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.data.jpa.domain.AbstractPersistable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Entity
public class Buyer extends AbstractPersistable<Long> {

    @NotNull
    @Size(max = 80)
    @Column(length = 80, nullable = false)
    private String name;

    @NotNull
    @Column(length = 120, nullable = false, unique = true)
    private EmailAddress email;

    // Lesende Referenz: gespeichert wird das Viewing über die Kaskade der Property.
    @OneToMany(mappedBy = "buyer")
    private List<Viewing> viewings = new ArrayList<>();

    protected Buyer() {
    }

    public Buyer(String name, EmailAddress email) {
        this.name = name;
        this.email = email;
    }

    public void addViewing(Viewing viewing) {
        viewing.setBuyer(this);
        viewings.add(viewing);
    }

    public void removeViewing(Viewing viewing) {
        viewings.remove(viewing);
        viewing.setBuyer(null);
    }

    public String getName() {
        return name;
    }

    public EmailAddress getEmail() {
        return email;
    }

    public List<Viewing> getViewings() {
        return Collections.unmodifiableList(viewings);
    }
}
