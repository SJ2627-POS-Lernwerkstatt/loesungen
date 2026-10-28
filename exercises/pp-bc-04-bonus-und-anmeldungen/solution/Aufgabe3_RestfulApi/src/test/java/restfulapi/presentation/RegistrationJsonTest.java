package restfulapi.presentation;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.json.JsonTest;
import org.springframework.boot.test.json.JacksonTester;
import restfulapi.service.ChildDto;
import restfulapi.service.GuardianDto;
import restfulapi.service.RegistrationUpdateCmd;
import restfulapi.service.RegistrationView;

import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

@JsonTest
class RegistrationJsonTest {

    static final RegistrationView MIA = new RegistrationView(17, "SOMMER-26-1",
            new ChildDto("Mia", "Berger", LocalDate.of(2016, 4, 12)),
            new GuardianDto("Lena Berger", "lena.berger@example.com", "+43 664 1234567"),
            "Vegetarisch", LocalDateTime.of(2026, 10, 20, 18, 30));

    @Autowired
    private JacksonTester<RegistrationView> view;

    @Autowired
    private JacksonTester<RegistrationUpdateCmd> update;

    @Test
    void verify_view_matches_specification() throws Exception {
        assertThat(view.write(MIA)).isEqualToJson("registration.json");
    }

    @Test
    void verify_view_round_trip() throws Exception {
        assertThat(view.parseObject(view.write(MIA).getJson())).isEqualTo(MIA);
    }

    @Test
    void verify_partial_update() throws Exception {
        assertThat(update.parseObject("""
                {"guardian-phone": "+43 660 7654321"}"""))
                .isEqualTo(new RegistrationUpdateCmd(null, "+43 660 7654321", null));
    }
}
