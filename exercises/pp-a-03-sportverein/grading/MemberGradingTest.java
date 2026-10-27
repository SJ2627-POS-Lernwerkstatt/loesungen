package ormapping.grading;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import ormapping.model.Member;
import ormapping.persistence.DepartmentRepository;
import ormapping.persistence.MemberRepository;

import javax.sql.DataSource;
import java.math.BigDecimal;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static ormapping.grading.GradingSupport.assertProtectedNoArgsConstructor;
import static ormapping.grading.GradingSupport.assertRejected;
import static ormapping.grading.GradingSupport.column;

// Every save runs in its own transaction, so a rejected save does not affect the next check.
@DataJpaTest
@Transactional(propagation = Propagation.NOT_SUPPORTED)
class MemberGradingTest {

    @Autowired
    private MemberRepository repository;

    @Autowired
    private DepartmentRepository departmentRepository;

    @Autowired
    private DataSource dataSource;

    @BeforeEach
    void clean() {
        repository.deleteAll();
        departmentRepository.deleteAll();
    }

    static Member member(String name, String fee) {
        return new Member(name, LocalDate.of(2027, 1, 15), new BigDecimal(fee));
    }

    @Test
    @DisplayName("Member: speichern und lesen")
    void save_and_read() {
        Member saved = repository.saveAndFlush(member("Anna Berger", "49.90"));

        assertThat(saved.getId()).as("Id nach dem Speichern").isNotNull();
        assertThat(repository.findById(saved.getId())).hasValueSatisfying(found -> {
            assertThat(found.getName()).isEqualTo("Anna Berger");
            assertThat(found.getJoinDate()).isEqualTo(LocalDate.of(2027, 1, 15));
            assertThat(found.getMonthlyFee()).isEqualByComparingTo("49.90");
        });
    }

    @Test
    @DisplayName("Member: protected Konstruktor ohne Parameter")
    void protected_constructor() throws Exception {
        assertProtectedNoArgsConstructor(Member.class);
    }

    @Test
    @DisplayName("Member: monthlyFee mit Precision 6 und Scale 2")
    void fee_precision() throws Exception {
        assertThat(column(dataSource, "MEMBER", "MONTHLY_FEE")).hasValueSatisfying(c -> {
            assertThat(c.precision()).as("Precision").isEqualTo(6);
            assertThat(c.scale()).as("Scale").isEqualTo(2);
        });
    }

    @Test
    @DisplayName("Member: name, joinDate und monthlyFee sind Pflicht")
    void not_null() {
        assertRejected(() -> repository.saveAndFlush(
                        new Member(null, LocalDate.of(2027, 1, 15), new BigDecimal("49.90"))),
                "name ist null");
        assertRejected(() -> repository.saveAndFlush(
                        new Member("Ann", null, new BigDecimal("49.90"))),
                "joinDate ist null");
        assertRejected(() -> repository.saveAndFlush(
                        new Member("Ann", LocalDate.of(2027, 1, 15), null)),
                "monthlyFee ist null");
    }

    @Test
    @DisplayName("MemberRepository: findByMonthlyFeeGreaterThan")
    void derived_query() {
        repository.saveAndFlush(member("Günstig", "40.00"));
        repository.saveAndFlush(member("Teuer", "120.00"));

        assertThat(repository.findByMonthlyFeeGreaterThan(new BigDecimal("100")))
                .extracting(Member::getName).containsExactly("Teuer");
    }
}
