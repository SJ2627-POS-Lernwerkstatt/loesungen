package ormapping.model;

public enum Species {
    KATZE("K"),
    HUND("H"),
    MEERSCHWEINCHEN("M");

    private final String code;

    Species(String code) {
        this.code = code;
    }

    public String getCode() {
        return code;
    }

    public static Species fromCode(String code) {
        for (Species s : values()) {
            if (s.code.equals(code)) {
                return s;
            }
        }
        throw new IllegalArgumentException("unknown code: " + code);
    }
}
