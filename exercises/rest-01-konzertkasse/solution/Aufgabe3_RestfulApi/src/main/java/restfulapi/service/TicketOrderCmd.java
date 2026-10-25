package restfulapi.service;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

public record TicketOrderCmd(
        @NotBlank String holder,
        @NotNull @Pattern(regexp = "STANDING|SEATED|VIP") String category,
        @NotNull @Min(1) @Max(6) Integer quantity) {
}
