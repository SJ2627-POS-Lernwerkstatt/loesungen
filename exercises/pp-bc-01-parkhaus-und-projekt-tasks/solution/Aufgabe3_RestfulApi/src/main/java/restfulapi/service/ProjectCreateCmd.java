package restfulapi.service;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record ProjectCreateCmd(
        @NotNull @Pattern(regexp = "[A-Z]{2,5}") String key,
        @NotBlank @Size(max = 80) String name,
        @NotBlank String owner) {
}
