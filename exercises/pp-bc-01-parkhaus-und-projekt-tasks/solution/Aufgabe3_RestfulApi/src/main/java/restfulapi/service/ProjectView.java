package restfulapi.service;

import com.fasterxml.jackson.annotation.JsonProperty;

public record ProjectView(String key, String name, String owner, @JsonProperty("open-tasks") int openTasks) {
}
