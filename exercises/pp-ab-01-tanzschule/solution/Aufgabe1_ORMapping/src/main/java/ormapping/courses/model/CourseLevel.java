package ormapping.courses.model;

import java.util.Arrays;

/** Stored as its one-letter code. */
public enum CourseLevel {
    BEGINNER("B"),
    INTERMEDIATE("I"),
    ADVANCED("A");

    private final String code;

    CourseLevel(String code) {
        this.code = code;
    }

    public String getCode() {
        return code;
    }

    public static CourseLevel fromCode(String code) {
        return Arrays.stream(values())
                .filter(level -> level.code.equals(code))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("unknown course level code: " + code));
    }
}
