package restfulapi.service;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.time.LocalDateTime;

public record ConcertCreateCmd(
        @NotBlank String artist,
        @NotBlank String venue,
        @NotNull @Future LocalDateTime start,
        @JsonProperty("ticket-price") @NotNull @Min(0) Integer ticketPrice,
        @NotNull @Positive @Max(20000) Integer capacity) {
}
