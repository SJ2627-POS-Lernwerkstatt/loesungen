package restfulapi.service;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record MeasurementView(
        long id,
        @JsonProperty("sensor-id") String sensorId,
        LocalDateTime timestamp,
        BigDecimal temperature,
        int humidity) {
}
