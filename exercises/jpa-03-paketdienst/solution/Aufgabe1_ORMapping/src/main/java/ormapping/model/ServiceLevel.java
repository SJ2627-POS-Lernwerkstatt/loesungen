package ormapping.model;

public enum ServiceLevel {
    ECONOMY("E"), STANDARD("S"), EXPRESS("X"), SAME_DAY("D");

    private final String code;

    ServiceLevel(String code) {
        this.code = code;
    }

    public String getCode() {
        return code;
    }

    public static ServiceLevel fromCode(String code) {
        for (ServiceLevel level : values()) {
            if (level.code.equals(code)) {
                return level;
            }
        }
        throw new IllegalArgumentException("unknown service level code: " + code);
    }
}
