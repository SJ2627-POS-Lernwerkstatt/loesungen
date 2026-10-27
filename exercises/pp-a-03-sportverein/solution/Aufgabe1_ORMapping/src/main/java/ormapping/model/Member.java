package ormapping.model;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ForeignKey;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.data.jpa.domain.AbstractPersistable;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
public class Member extends AbstractPersistable<Long> {

    @NotNull
    @Size(max = 80)
    @Column(length = 80, nullable = false)
    private String name;

    @NotNull
    @Column(nullable = false)
    private LocalDate joinDate;

    @NotNull
    @Column(precision = 6, scale = 2, nullable = false)
    private BigDecimal monthlyFee;

    @ManyToMany(cascade = CascadeType.PERSIST)
    @JoinTable(name = "member_departments",
            joinColumns = @JoinColumn(name = "member_id",
                    foreignKey = @ForeignKey(name = "fk_member_departments_member")),
            inverseJoinColumns = @JoinColumn(name = "department_id",
                    foreignKey = @ForeignKey(name = "fk_member_departments_department")))
    private List<Department> departments = new ArrayList<>();

    protected Member() {
    }

    public Member(String name, LocalDate joinDate, BigDecimal monthlyFee) {
        this.name = name;
        this.joinDate = joinDate;
        this.monthlyFee = monthlyFee;
    }

    public void addDepartment(Department department) {
        departments.add(department);
        department.getMutableMembers().add(this);
    }

    public void removeDepartment(Department department) {
        departments.remove(department);
        department.getMutableMembers().remove(this);
    }

    public String getName() {
        return name;
    }

    public LocalDate getJoinDate() {
        return joinDate;
    }

    public BigDecimal getMonthlyFee() {
        return monthlyFee;
    }

    public List<Department> getDepartments() {
        return java.util.Collections.unmodifiableList(departments);
    }
}
