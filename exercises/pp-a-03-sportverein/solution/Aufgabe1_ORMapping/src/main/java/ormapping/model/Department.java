package ormapping.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.ManyToMany;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.data.jpa.domain.AbstractPersistable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Entity
public class Department extends AbstractPersistable<Long> {

    @NotNull
    @Size(max = 50)
    @Column(length = 50, nullable = false, unique = true)
    private String name;

    @NotNull
    @Column(nullable = false)
    private Integer maxGroupSize;

    @ManyToMany(mappedBy = "departments")
    private List<Member> members = new ArrayList<>();

    protected Department() {
    }

    public Department(String name, Integer maxGroupSize) {
        this.name = name;
        this.maxGroupSize = maxGroupSize;
    }

    public String getName() {
        return name;
    }

    public Integer getMaxGroupSize() {
        return maxGroupSize;
    }

    public List<Member> getMembers() {
        return Collections.unmodifiableList(members);
    }

    // package-private: only the owning Member side may change the collection
    List<Member> getMutableMembers() {
        return members;
    }
}
