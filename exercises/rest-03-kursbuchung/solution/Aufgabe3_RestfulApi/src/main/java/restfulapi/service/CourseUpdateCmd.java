package restfulapi.service;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;

/** PATCH: null means "leave unchanged". */
public record CourseUpdateCmd(
        @Size(min = 1) String title,
        @JsonProperty("max-participants") @Min(2) @Max(30) Integer maxParticipants) {
}
