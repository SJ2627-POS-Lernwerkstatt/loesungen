package restfulapi.service;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

public record CourseView(
        String code,
        String title,
        Category category,
        @JsonProperty("max-participants") int maxParticipants,
        int participants,
        List<SessionDto> sessions) {
}
