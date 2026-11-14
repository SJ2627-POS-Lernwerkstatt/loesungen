package restfulapi.service;

import com.fasterxml.jackson.annotation.JsonProperty;

public record RoomView(
        long id,
        String name,
        String theme,
        String venue,
        @JsonProperty("min-players") int minPlayers,
        @JsonProperty("max-players") int maxPlayers,
        @JsonProperty("time-limit") int timeLimit) {
}
