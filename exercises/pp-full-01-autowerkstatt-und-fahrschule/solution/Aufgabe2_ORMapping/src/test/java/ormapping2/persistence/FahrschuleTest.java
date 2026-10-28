package ormapping2.persistence;

import jakarta.validation.ConstraintViolationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import ormapping2.model.*;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DataJpaTest
class FahrschuleTest {

    private static final LocalDate MONDAY = LocalDate.of(2026, 11, 2);

    @Autowired
    private TestEntityManager em;

    @Autowired
    private DrivingSchoolRepository schools;

    @Autowired
    private InstructorRepository instructors;

    @Autowired
    private LearnerRepository learners;

    @Autowired
    private DrivingLessonRepository lessons;

    private Instructor eva;

    @BeforeEach
    void savedSchoolAndInstructor() {
        DrivingSchool school = schools.save(new DrivingSchool("Fahrschule Margareten",
                new Address("Reinprechtsdorfer Straße 1", "1050", "Wien")));
        eva = instructors.save(new Instructor("Eva Novak", school));
    }

    private static Learner learner(String name, LicenseClass licenseClass) {
        return new Learner(name, LocalDate.of(2009, 5, 17), licenseClass);
    }

    private void flushAndClear() {
        em.flush();
        em.clear();
    }

    private Object storedCode(Learner learner) {
        return em.getEntityManager()
                .createNativeQuery("select license_class from learner where id = ?1")
                .setParameter(1, learner.getId())
                .getSingleResult();
    }

    @Test
    void verify_learner_with_lessons_round_trip() {
        Learner max = learner("Max Huber", LicenseClass.CAR_WITH_TRAILER);
        max.assignInstructor(eva);
        max.addLesson(new DrivingLesson(MONDAY, 50, "Stadtfahrt"));
        max.addLesson(new DrivingLesson(MONDAY.plusDays(2), 100, "Autobahn"));
        Long id = learners.saveAndFlush(max).getId();
        flushAndClear();

        Learner found = learners.findById(id).orElseThrow();
        assertThat(found.getLicenseClass()).isEqualTo(LicenseClass.CAR_WITH_TRAILER);
        assertThat(found.getInstructor().getSchool().getName()).isEqualTo("Fahrschule Margareten");
        assertThat(found.getLessons()).extracting(DrivingLesson::getTopic).containsExactlyInAnyOrder("Stadtfahrt", "Autobahn");
        assertThat(found.getLessons()).allSatisfy(lesson -> assertThat(lesson.getLearner()).isSameAs(found));
    }

    @ParameterizedTest
    @EnumSource(LicenseClass.class)
    void verify_licence_class_is_stored_as_code(LicenseClass licenseClass) {
        Learner learner = learners.saveAndFlush(learner("Lena Berger", licenseClass));

        assertThat(storedCode(learner)).isEqualTo(licenseClass.getCode());
    }

    @Test
    void verify_codes_and_from_code() {
        assertThat(LicenseClass.CAR.getCode()).isEqualTo("B");
        assertThat(LicenseClass.CAR_WITH_TRAILER.getCode()).isEqualTo("BE");
        assertThat(LicenseClass.MOPED.getCode()).isEqualTo("AM");
        assertThat(LicenseClass.fromCode("A")).isEqualTo(LicenseClass.MOTORCYCLE);
        assertThatThrownBy(() -> LicenseClass.fromCode("X")).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void verify_converter_is_null_safe() {
        LicenseClassConverter converter = new LicenseClassConverter();

        assertThat(converter.convertToDatabaseColumn(null)).isNull();
        assertThat(converter.convertToEntityAttribute(null)).isNull();
        assertThat(converter.convertToDatabaseColumn(LicenseClass.TRUCK)).isEqualTo("C");
    }

    @Test
    void verify_licence_class_is_required() {
        assertThatThrownBy(() -> learners.saveAndFlush(learner("Lena Berger", null)))
                .isInstanceOf(ConstraintViolationException.class);
    }

    @Test
    void verify_find_by_licence_class_and_without_instructor() {
        Learner max = learner("Max Huber", LicenseClass.CAR);
        max.assignInstructor(eva);
        learners.save(max);
        learners.save(learner("Lena Berger", LicenseClass.CAR));
        learners.save(learner("Tom Bauer", LicenseClass.MOTORCYCLE));
        flushAndClear();

        assertThat(learners.findByLicenseClass(LicenseClass.CAR)).extracting(Learner::getName)
                .containsExactlyInAnyOrder("Max Huber", "Lena Berger");
        assertThat(learners.findByLicenseClass(LicenseClass.TRUCK)).isEmpty();
        assertThat(learners.findByInstructorIsNull()).extracting(Learner::getName)
                .containsExactlyInAnyOrder("Lena Berger", "Tom Bauer");
    }

    @Test
    void verify_count_and_sum_queries() {
        Learner max = learner("Max Huber", LicenseClass.CAR);
        max.assignInstructor(eva);
        max.addLesson(new DrivingLesson(MONDAY, 50, "Stadtfahrt"));
        max.addLesson(new DrivingLesson(MONDAY.plusDays(1), 100, "Autobahn"));
        Learner lena = learner("Lena Berger", LicenseClass.CAR);
        learners.save(max);
        learners.save(lena);
        flushAndClear();

        assertThat(lessons.countByInstructor(instructors.findById(eva.getId()).orElseThrow())).isEqualTo(2);
        assertThat(lessons.totalMinutes(learners.findById(max.getId()).orElseThrow())).isEqualTo(150);
        assertThat(lessons.totalMinutes(learners.findById(lena.getId()).orElseThrow())).isNull();
    }

    @Test
    void verify_lesson_needs_a_learner() {
        assertThatThrownBy(() -> lessons.saveAndFlush(new DrivingLesson(MONDAY, 50, "Parken")))
                .isInstanceOf(ConstraintViolationException.class);
    }

    @Test
    void verify_schema() {
        assertThat(SchemaSupport.columnType(em.getEntityManager(), "learner", "license_class"))
                .isEqualTo("CHARACTER VARYING(2) not null");
        assertThat(SchemaSupport.columnType(em.getEntityManager(), "learner", "instructor_id")).doesNotContain("not null");
        assertThat(SchemaSupport.constraintExists(em.getEntityManager(), "instructor", "fk_instructor_school")).isTrue();
        assertThat(SchemaSupport.constraintExists(em.getEntityManager(), "learner", "fk_learner_instructor")).isTrue();
        assertThat(SchemaSupport.constraintExists(em.getEntityManager(), "driving_lesson", "fk_driving_lesson_learner")).isTrue();
    }
}
