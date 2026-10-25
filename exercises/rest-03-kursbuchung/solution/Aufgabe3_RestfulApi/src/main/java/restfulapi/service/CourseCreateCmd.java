package restfulapi.service;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

import java.util.List;

public record CourseCreateCmd(
        @NotNull @Pattern(regexp = "[A-Z]{2}-\\d{3}") String code,
        @NotBlank String title,
        @NotNull Category category,
        @JsonProperty("max-participants") @NotNull @Min(2) @Max(30) Integer maxParticipants,
        @NotEmpty List<@Valid SessionDto> sessions) {
}
