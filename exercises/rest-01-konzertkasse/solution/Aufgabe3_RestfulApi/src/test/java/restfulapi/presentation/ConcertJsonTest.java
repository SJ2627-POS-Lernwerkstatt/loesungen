package restfulapi.presentation;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.json.JsonTest;
import org.springframework.boot.test.json.JacksonTester;
import restfulapi.service.ConcertCreateCmd;
import restfulapi.service.ConcertView;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@JsonTest
class ConcertJsonTest {

    @Autowired
    private JacksonTester<ConcertView> view;

    @Autowired
    private JacksonTester<ConcertCreateCmd> create;

    @Test
    void verify_view_json() throws Exception {
        ConcertView concert = new ConcertView(UUID.fromString("1198e346-551a-486a-868c-c7c17f33da38"),
                "Wanda", "Gasometer", LocalDateTime.of(2030, 5, 17, 20, 0), 4900, 3000, 120);

        assertThat(view.write(concert)).isEqualToJson("""
                {"reference": "1198e346-551a-486a-868c-c7c17f33da38", "artist": "Wanda", "venue": "Gasometer",
                 "start": "2030-05-17T20:00:00", "ticket-price": 4900, "capacity": 3000, "tickets-sold": 120}""");
    }

    @Test
    void verify_create_json() throws Exception {
        assertThat(create.parseObject("""
                {"artist": "Wanda", "venue": "Gasometer", "start": "2030-05-17T20:00:00", "ticket-price": 4900, "capacity": 3000}"""))
                .isEqualTo(new ConcertCreateCmd("Wanda", "Gasometer", LocalDateTime.of(2030, 5, 17, 20, 0), 4900, 3000));
    }
}
