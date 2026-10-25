package ormapping.model;

public enum EventFormat {
    TALK("T"), WORKSHOP("W"), PANEL("P");

    private final String code;

    EventFormat(String code) {
        this.code = code;
    }

    public String getCode() {
        return code;
    }

    public static EventFormat fromCode(String code) {
        for (EventFormat format : values()) {
            if (format.code.equals(code)) {
                return format;
            }
        }
        throw new IllegalArgumentException("unknown event format code: " + code);
    }
}
