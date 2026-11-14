package restfulapi.service;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** Body of POST and PUT: PUT replaces the whole room, so it needs every field as well. */
public record RoomCmd(
        @NotBlank @Size(max = 60) String name,
        @NotBlank @Size(max = 40) String theme,
        @NotBlank @Size(max = 60) String venue,
        @JsonProperty("min-players") @NotNull @Min(1) @Max(10) Integer minPlayers,
        @JsonProperty("max-players") @NotNull @Min(1) @Max(10) Integer maxPlayers,
        @JsonProperty("time-limit") @NotNull @Min(30) @Max(120) Integer timeLimit) {
}
