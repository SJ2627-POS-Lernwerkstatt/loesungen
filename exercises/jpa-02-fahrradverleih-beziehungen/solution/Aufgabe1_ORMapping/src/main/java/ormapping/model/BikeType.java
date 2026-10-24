package ormapping.model;

public enum BikeType {
    CITY("C"), TREKKING("T"), MOUNTAIN("M"), CARGO("L");

    private final String code;

    BikeType(String code) {
        this.code = code;
    }

    public String getCode() {
        return code;
    }

    public static BikeType fromCode(String code) {
        for (BikeType type : values()) {
            if (type.code.equals(code)) {
                return type;
            }
        }
        throw new IllegalArgumentException("unknown bike type code: " + code);
    }
}
