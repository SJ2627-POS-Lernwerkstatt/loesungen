package restfulapi.service;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.LocalDate;

public record CampView(
        String id,
        String title,
        LocalDate start,
        LocalDate end,
        @JsonProperty("min-age") int minAge,
        @JsonProperty("max-age") int maxAge,
        int capacity,
        int registered) {
}
