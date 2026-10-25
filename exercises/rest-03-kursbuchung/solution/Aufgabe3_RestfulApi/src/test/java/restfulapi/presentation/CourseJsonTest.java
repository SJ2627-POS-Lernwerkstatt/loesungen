package restfulapi.presentation;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.json.JsonTest;
import org.springframework.boot.test.json.JacksonTester;
import restfulapi.service.Category;
import restfulapi.service.CourseUpdateCmd;
import restfulapi.service.CourseView;
import restfulapi.service.SessionDto;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@JsonTest
class CourseJsonTest {

    static final CourseView JAVA = new CourseView("IT-101", "Java für Einsteiger", Category.IT, 12, 3, List.of(
            new SessionDto(LocalDate.of(2026, 11, 23), LocalTime.of(18, 0), LocalTime.of(20, 0), "C.3.07")));

    @Autowired
    private JacksonTester<CourseView> view;

    @Autowired
    private JacksonTester<CourseUpdateCmd> update;

    @Test
    void verify_view_matches_specification() throws Exception {
        assertThat(view.write(JAVA)).isEqualToJson("course.json");
    }

    @Test
    void verify_view_round_trip() throws Exception {
        assertThat(view.parseObject(view.write(JAVA).getJson())).isEqualTo(JAVA);
    }

    @Test
    void verify_partial_update() throws Exception {
        assertThat(update.parseObject("""
                {"max-participants": 15}""")).isEqualTo(new CourseUpdateCmd(null, 15));
    }
}
