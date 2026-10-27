package ormapping.grading;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import ormapping.model.Department;
import ormapping.model.Member;
import ormapping.persistence.DepartmentRepository;
import ormapping.persistence.MemberRepository;

import javax.sql.DataSource;
import java.math.BigDecimal;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

// Reading the many-to-many collections needs a live session; this class has no rejected saves.
@DataJpaTest
class RelationGradingTest {

    @Autowired
    private MemberRepository memberRepository;

    @Autowired
    private DepartmentRepository departmentRepository;

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private DataSource dataSource;

    @BeforeEach
    void clean() {
        memberRepository.deleteAll();
        departmentRepository.deleteAll();
        entityManager.flush();
    }

    @Test
    @DisplayName("Member: Abteilungen nach dem Neuladen")
    void member_departments_read() {
        Member member = new Member("Anna Berger", LocalDate.of(2027, 1, 15), new BigDecimal("49.90"));
        Department tennis = new Department("Tennis", 12);
        Department schach = new Department("Schach", 8);
        member.addDepartment(tennis);
        member.addDepartment(schach);
        memberRepository.saveAndFlush(member);

        entityManager.clear();

        Member found = memberRepository.findById(member.getId()).orElseThrow();
        assertThat(found.getDepartments())
                .as("Abteilungen des Members")
                .extracting(Department::getName)
                .containsExactlyInAnyOrder("Tennis", "Schach");
    }

    @Test
    @DisplayName("Department: Mitglieder nach dem Neuladen")
    void department_members_read() {
        Department fitness = new Department("Fitness", 30);
        Member a = new Member("Anna", LocalDate.of(2027, 1, 1), new BigDecimal("60.00"));
        Member b = new Member("Ben", LocalDate.of(2027, 1, 2), new BigDecimal("60.00"));
        a.addDepartment(fitness);
        b.addDepartment(fitness);
        memberRepository.saveAndFlush(a);
        memberRepository.saveAndFlush(b);

        entityManager.clear();

        Department found = departmentRepository.findById(fitness.getId()).orElseThrow();
        assertThat(found.getMembers())
                .as("Mitglieder im Department")
                .extracting(Member::getName)
                .containsExactlyInAnyOrder("Anna", "Ben");
    }

    @Test
    @DisplayName("Join-Tabelle member_departments mit benannten Fremdschlüsseln")
    void join_table_and_named_foreign_keys() throws Exception {
        try (var connection = dataSource.getConnection();
             var statement = connection.createStatement();
             var result = statement.executeQuery(
                     "select table_name from information_schema.tables where table_name = 'MEMBER_DEPARTMENTS'")) {
            assertThat(result.next()).as("Tabelle MEMBER_DEPARTMENTS vorhanden").isTrue();
        }

        assertThat(GradingSupport.foreignKeyTable(dataSource, "FK_MEMBER_DEPARTMENTS_MEMBER"))
                .as("Fremdschlüssel zum Member").hasValue("MEMBER_DEPARTMENTS");
        assertThat(GradingSupport.foreignKeyTable(dataSource, "FK_MEMBER_DEPARTMENTS_DEPARTMENT"))
                .as("Fremdschlüssel zum Department").hasValue("MEMBER_DEPARTMENTS");
    }

    @Test
    @DisplayName("Department: getMembers() ist unveränderlich")
    void members_collection_unmodifiable() {
        Department yoga = new Department("Yoga", 10);
        departmentRepository.saveAndFlush(yoga);
        entityManager.clear();

        Department found = departmentRepository.findById(yoga.getId()).orElseThrow();
        assertThatThrownBy(() -> found.getMembers().add(new Member("Cem", LocalDate.now(), new BigDecimal("10.00"))))
                .as("add() auf der zurückgegebenen Liste")
                .isInstanceOf(UnsupportedOperationException.class);
    }
}
