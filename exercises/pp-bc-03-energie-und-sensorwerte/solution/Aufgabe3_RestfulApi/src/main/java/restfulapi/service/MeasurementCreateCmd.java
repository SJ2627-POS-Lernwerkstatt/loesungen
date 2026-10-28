package restfulapi.service;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record MeasurementCreateCmd(
        @NotNull @PastOrPresent LocalDateTime timestamp,
        @NotNull @DecimalMin("-50.0") @DecimalMax("60.0") BigDecimal temperature,
        @NotNull @Min(0) @Max(100) Integer humidity) {
}
