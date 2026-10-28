package restfulapi.service;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record ProductCreateCmd(
        @NotNull @Pattern(regexp = "[A-Z]{2}-\\d{4}") String sku,
        @NotBlank @Size(max = 100) String name,
        @JsonProperty("price-cents") @NotNull @Positive Integer priceCents,
        @JsonProperty("in-stock") @NotNull Boolean inStock) {
}
