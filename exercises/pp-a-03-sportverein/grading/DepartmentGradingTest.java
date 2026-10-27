package ormapping.grading;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import ormapping.model.Department;
import ormapping.persistence.DepartmentRepository;

import static org.assertj.core.api.Assertions.assertThat;
import static ormapping.grading.GradingSupport.assertRejected;

@DataJpaTest
@Transactional(propagation = Propagation.NOT_SUPPORTED)
class DepartmentGradingTest {

    @Autowired
    private DepartmentRepository repository;

    @BeforeEach
    void clean() {
        repository.deleteAll();
    }

    @Test
    @DisplayName("Department: speichern und lesen")
    void save_and_read() {
        Department saved = repository.saveAndFlush(new Department("Tennis", 12));

        assertThat(saved.getId()).as("Id nach dem Speichern").isNotNull();
        assertThat(repository.findById(saved.getId())).hasValueSatisfying(found -> {
            assertThat(found.getName()).isEqualTo("Tennis");
            assertThat(found.getMaxGroupSize()).isEqualTo(12);
        });
    }

    @Test
    @DisplayName("Department: name ist eindeutig")
    void name_unique() {
        repository.saveAndFlush(new Department("Tennis", 12));

        assertRejected(() -> repository.saveAndFlush(new Department("Tennis", 20)),
                "zweites Department mit demselben name");
    }

    @Test
    @DisplayName("Department: maxGroupSize ist Pflicht")
    void max_group_size_required() {
        assertRejected(() -> repository.saveAndFlush(new Department("Squash", null)),
                "maxGroupSize ist null");
    }
}
