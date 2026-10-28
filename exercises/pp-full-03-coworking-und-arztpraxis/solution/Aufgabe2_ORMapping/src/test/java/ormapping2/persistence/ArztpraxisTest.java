package ormapping2.persistence;

import jakarta.validation.ConstraintViolationException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import ormapping2.model.*;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DataJpaTest
class ArztpraxisTest {

    private static final Address PRAXIS = new Address("Mariahilfer Straße 88", "1070", "Wien");
    private static final LocalDate BORN = LocalDate.of(1980, 3, 14);

    @Autowired
    private TestEntityManager em;

    @Autowired
    private EmployeeRepository employees;

    @Autowired
    private DoctorRepository doctors;

    @Autowired
    private NurseRepository nurses;

    @Autowired
    private PatientRepository patients;

    private void flushAndClear() {
        em.flush();
        em.clear();
    }

    private void saveStaff() {
        employees.save(new Doctor("Dr. Eva Lindner", BORN, PRAXIS, "Allgemeinmedizin"));
        employees.save(new Doctor("Dr. Paul Frank", BORN, PRAXIS, "Kardiologie"));
        employees.save(new Nurse("Mia Kern", BORN, PRAXIS, Shift.EARLY));
        employees.save(new Nurse("Jonas Wolf", BORN, PRAXIS, Shift.NIGHT));
        employees.save(new Clerk("Sara Weiß", BORN, PRAXIS, "Empfang"));
        flushAndClear();
    }

    @Test
    void verify_subclasses_come_back_as_subclasses() {
        saveStaff();

        List<Employee> all = employees.findByOrderByNameAsc();
        assertThat(all).extracting(Employee::getName)
                .containsExactly("Dr. Eva Lindner", "Dr. Paul Frank", "Jonas Wolf", "Mia Kern", "Sara Weiß");
        assertThat(all.get(0)).isInstanceOfSatisfying(Doctor.class,
                doctor -> assertThat(doctor.getSpecialty()).isEqualTo("Allgemeinmedizin"));
        assertThat(all.get(2)).isInstanceOfSatisfying(Nurse.class,
                nurse -> assertThat(nurse.getShift()).isEqualTo(Shift.NIGHT));
        assertThat(all.get(4)).isInstanceOf(Clerk.class);
    }

    @Test
    void verify_find_by_id_returns_the_subclass() {
        Long id = employees.saveAndFlush(new Doctor("Dr. Eva Lindner", BORN, PRAXIS, "Allgemeinmedizin")).getId();
        flushAndClear();

        assertThat(employees.findById(id)).get().isInstanceOf(Doctor.class);
    }

    @Test
    void verify_one_table_with_discriminator() {
        Nurse mia = employees.saveAndFlush(new Nurse("Mia Kern", BORN, PRAXIS, Shift.EARLY));

        Object type = em.getEntityManager()
                .createNativeQuery("select employee_type from employee where id = ?1")
                .setParameter(1, mia.getId())
                .getSingleResult();
        assertThat(type).isEqualTo("NURSE");
        List<?> tables = em.getEntityManager()
                .createNativeQuery("select TABLE_NAME from INFORMATION_SCHEMA.TABLES where TABLE_NAME in ('DOCTOR', 'NURSE', 'CLERK')")
                .getResultList();
        assertThat(tables).as("SINGLE_TABLE: no table per subclass").isEmpty();
    }

    @Test
    void verify_subclass_queries() {
        saveStaff();

        assertThat(nurses.findAllByShift(Shift.EARLY)).extracting(Employee::getName).containsExactly("Mia Kern");
        assertThat(nurses.findAllByShift(Shift.LATE)).isEmpty();
        assertThat(doctors.findBySpecialty("Kardiologie")).extracting(Employee::getName).containsExactly("Dr. Paul Frank");
        assertThat(doctors.count()).isEqualTo(2);
        assertThat(employees.countByType(Nurse.class)).isEqualTo(2);
        assertThat(employees.countByType(Clerk.class)).isEqualTo(1);
    }

    @Test
    void verify_patients_of_a_doctor() {
        Doctor eva = doctors.save(new Doctor("Dr. Eva Lindner", BORN, PRAXIS, "Allgemeinmedizin"));
        Doctor paul = doctors.save(new Doctor("Dr. Paul Frank", BORN, PRAXIS, "Kardiologie"));
        patients.save(new Patient("Karl Huber", PRAXIS, eva));
        patients.save(new Patient("Lisa Moser", PRAXIS, eva));
        flushAndClear();

        assertThat(patients.countByDoctor(doctors.findById(eva.getId()).orElseThrow())).isEqualTo(2);
        assertThat(patients.countByDoctor(doctors.findById(paul.getId()).orElseThrow())).isZero();
        assertThat(patients.findAll().getFirst().getDoctor().getSpecialty()).isEqualTo("Allgemeinmedizin");
    }

    @Test
    void verify_subclass_fields_are_nullable_columns_but_required() {
        assertThat(SchemaSupport.columnType(em.getEntityManager(), "employee", "specialty")).doesNotContain("not null");
        assertThat(SchemaSupport.columnType(em.getEntityManager(), "employee", "shift")).doesNotContain("not null");
        assertThat(SchemaSupport.columnType(em.getEntityManager(), "employee", "name")).endsWith("not null");

        assertThatThrownBy(() -> employees.saveAndFlush(new Doctor("Dr. Ohne Fach", BORN, PRAXIS, null)))
                .isInstanceOf(ConstraintViolationException.class)
                .hasMessageContaining("specialty");
    }

    @Test
    void verify_patient_needs_a_doctor() {
        assertThatThrownBy(() -> patients.saveAndFlush(new Patient("Karl Huber", PRAXIS, null)))
                .isInstanceOf(ConstraintViolationException.class);
    }

    // Own test: after a rejected save the invalid patient stays in the persistence context,
    // and the next query would try to flush it again.
    @Test
    void verify_patient_foreign_key_is_named() {
        assertThat(SchemaSupport.constraintExists(em.getEntityManager(), "patient", "fk_patient_doctor")).isTrue();
    }
}
