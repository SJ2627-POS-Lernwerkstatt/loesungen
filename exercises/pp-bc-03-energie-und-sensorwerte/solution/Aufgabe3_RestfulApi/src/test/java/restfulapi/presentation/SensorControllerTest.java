package restfulapi.presentation;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import restfulapi.service.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.endsWith;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.notNullValue;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(SensorController.class)
class SensorControllerTest {

    private static final LocalDateTime MORNING = LocalDateTime.of(2026, 11, 2, 8, 0);
    /** @PastOrPresent: a new measurement must not lie in the future. */
    private static final LocalDateTime PAST = LocalDateTime.of(2026, 10, 1, 8, 0);
    private static final MeasurementView M1 = new MeasurementView(1, "WS-01", MORNING, new BigDecimal("12.5"), 81);
    private static final MeasurementView M2 = new MeasurementView(2, "WS-01", MORNING.plusMinutes(15), new BigDecimal("13.0"), 79);

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private SensorService sensorService;

    @Nested
    class Measurements {

        @Test
        void verify_range() throws Exception {
            when(sensorService.measurements("WS-01", MORNING, MORNING.plusHours(1))).thenReturn(List.of(M1, M2));

            mockMvc.perform(get("/api/sensors/WS-01/measurements")
                            .param("from", "2026-11-02T08:00:00").param("to", "2026-11-02T09:00:00"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$", hasSize(2)))
                    .andExpect(jsonPath("$[0].sensor-id").value("WS-01"))
                    .andExpect(jsonPath("$[0].timestamp").value("2026-11-02T08:00:00"))
                    .andExpect(jsonPath("$[0].temperature").value(12.5))
                    .andExpect(jsonPath("$[1].humidity").value(79));
        }

        @Test
        void verify_without_range_service_decides() throws Exception {
            when(sensorService.measurements("WS-01", null, null)).thenReturn(List.of(M1));

            mockMvc.perform(get("/api/sensors/WS-01/measurements"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$", hasSize(1)));
        }

        @Test
        void verify_empty_range() throws Exception {
            when(sensorService.measurements("WS-01", MORNING, MORNING)).thenReturn(List.of());

            mockMvc.perform(get("/api/sensors/WS-01/measurements")
                            .param("from", "2026-11-02T08:00:00").param("to", "2026-11-02T08:00:00"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$", hasSize(0)));
        }

        @Test
        void verify_exactly_31_days_allowed() throws Exception {
            when(sensorService.measurements("WS-01", MORNING, MORNING.plusDays(31))).thenReturn(List.of());

            mockMvc.perform(get("/api/sensors/WS-01/measurements")
                            .param("from", "2026-11-02T08:00:00").param("to", "2026-12-03T08:00:00"))
                    .andExpect(status().isOk());
        }

        @Test
        void verify_to_before_from() throws Exception {
            mockMvc.perform(get("/api/sensors/WS-01/measurements")
                            .param("from", "2026-11-02T09:00:00").param("to", "2026-11-02T08:00:00"))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.detail", containsString("before")))
                    .andExpect(jsonPath("$.reference", notNullValue()));
            verifyNoInteractions(sensorService);
        }

        @Test
        void verify_range_longer_than_31_days() throws Exception {
            mockMvc.perform(get("/api/sensors/WS-01/measurements")
                            .param("from", "2026-11-02T08:00:00").param("to", "2026-12-03T08:01:00"))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.detail", containsString("31 days")));
            verifyNoInteractions(sensorService);
        }

        @Test
        void verify_invalid_date_format() throws Exception {
            mockMvc.perform(get("/api/sensors/WS-01/measurements").param("from", "02.11.2026"))
                    .andExpect(status().isBadRequest());
            verifyNoInteractions(sensorService);
        }

        @Test
        void verify_unknown_sensor() throws Exception {
            when(sensorService.measurements("XX", null, null)).thenThrow(new SensorNotFoundException("XX"));

            mockMvc.perform(get("/api/sensors/XX/measurements"))
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.detail").value("no sensor XX"))
                    .andExpect(jsonPath("$.reference", notNullValue()));
        }

        @Test
        void verify_one_measurement() throws Exception {
            when(sensorService.measurement("WS-01", 2)).thenReturn(M2);

            mockMvc.perform(get("/api/sensors/WS-01/measurements/2"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.id").value(2));
        }

        @Test
        void verify_unknown_measurement() throws Exception {
            when(sensorService.measurement("WS-01", 99)).thenThrow(new MeasurementNotFoundException("WS-01", 99));

            mockMvc.perform(get("/api/sensors/WS-01/measurements/99"))
                    .andExpect(status().isNotFound());
        }
    }

    @Nested
    class Latest {

        @Test
        void verify_default_count_is_10() throws Exception {
            when(sensorService.latest("WS-01", 10)).thenReturn(List.of(M2, M1));

            mockMvc.perform(get("/api/sensors/WS-01/measurements/latest"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$[0].id").value(2));
        }

        @Test
        void verify_count_boundaries() throws Exception {
            when(sensorService.latest("WS-01", 1)).thenReturn(List.of(M2));
            when(sensorService.latest("WS-01", 100)).thenReturn(List.of(M2, M1));

            mockMvc.perform(get("/api/sensors/WS-01/measurements/latest").param("count", "1"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$", hasSize(1)));
            mockMvc.perform(get("/api/sensors/WS-01/measurements/latest").param("count", "100"))
                    .andExpect(status().isOk());
        }

        @Test
        void verify_count_out_of_range() throws Exception {
            mockMvc.perform(get("/api/sensors/WS-01/measurements/latest").param("count", "0"))
                    .andExpect(status().isBadRequest());
            mockMvc.perform(get("/api/sensors/WS-01/measurements/latest").param("count", "101"))
                    .andExpect(status().isBadRequest());
            mockMvc.perform(get("/api/sensors/WS-01/measurements/latest").param("count", "ten"))
                    .andExpect(status().isBadRequest());
            verifyNoInteractions(sensorService);
        }
    }

    @Nested
    class Statistics {

        @Test
        void verify_statistics() throws Exception {
            LocalDate day = LocalDate.of(2026, 11, 2);
            when(sensorService.statistics("WS-01", day)).thenReturn(Optional.of(new DailyStatisticsView(day, 96,
                    new BigDecimal("4.5"), new BigDecimal("13.0"), new BigDecimal("8.7"))));

            mockMvc.perform(get("/api/sensors/WS-01/statistics").param("date", "2026-11-02"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.count").value(96))
                    .andExpect(jsonPath("$.min-temperature").value(4.5))
                    .andExpect(jsonPath("$.avg-temperature").value(8.7));
        }

        @Test
        void verify_day_without_measurements() throws Exception {
            when(sensorService.statistics("WS-01", LocalDate.of(2026, 11, 3))).thenReturn(Optional.empty());

            mockMvc.perform(get("/api/sensors/WS-01/statistics").param("date", "2026-11-03"))
                    .andExpect(status().isNoContent())
                    .andExpect(content().string(""));
        }

        @Test
        void verify_date_is_required() throws Exception {
            mockMvc.perform(get("/api/sensors/WS-01/statistics"))
                    .andExpect(status().isBadRequest());
            verifyNoInteractions(sensorService);
        }
    }

    @Nested
    class Add {

        @Test
        void verify_add() throws Exception {
            MeasurementCreateCmd create = new MeasurementCreateCmd(PAST, new BigDecimal("12.5"), 81);
            when(sensorService.add("WS-01", create)).thenReturn(M1);

            mockMvc.perform(post("/api/sensors/WS-01/measurements")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("""
                                    {"timestamp": "2026-10-01T08:00:00", "temperature": 12.5, "humidity": 81}"""))
                    .andExpect(status().isCreated())
                    .andExpect(header().string("Location", endsWith("/api/sensors/WS-01/measurements/1")));
        }

        @Test
        void verify_add_invalid() throws Exception {
            mockMvc.perform(post("/api/sensors/WS-01/measurements")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("""
                                    {"timestamp": "2099-01-01T00:00:00", "temperature": 61, "humidity": -1}"""))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.detail", containsString("timestamp")))
                    .andExpect(jsonPath("$.detail", containsString("temperature")))
                    .andExpect(jsonPath("$.detail", containsString("humidity")));
            verifyNoInteractions(sensorService);
        }

        @Test
        void verify_add_to_unknown_sensor() throws Exception {
            when(sensorService.add(org.mockito.ArgumentMatchers.eq("XX"), org.mockito.ArgumentMatchers.any()))
                    .thenThrow(new SensorNotFoundException("XX"));

            mockMvc.perform(post("/api/sensors/XX/measurements")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("""
                                    {"timestamp": "2026-10-01T08:00:00", "temperature": 12.5, "humidity": 81}"""))
                    .andExpect(status().isNotFound());
        }
    }
}
