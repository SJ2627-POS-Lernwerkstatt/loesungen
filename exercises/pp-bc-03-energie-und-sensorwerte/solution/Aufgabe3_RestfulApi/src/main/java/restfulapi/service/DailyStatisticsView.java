package restfulapi.service;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.math.BigDecimal;
import java.time.LocalDate;

public record DailyStatisticsView(
        LocalDate date,
        int count,
        @JsonProperty("min-temperature") BigDecimal minTemperature,
        @JsonProperty("max-temperature") BigDecimal maxTemperature,
        @JsonProperty("avg-temperature") BigDecimal avgTemperature) {
}
