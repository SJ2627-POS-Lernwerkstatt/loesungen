package ormapping2.model;

/** Driving licence classes, stored as their official code. */
public enum LicenseClass {
    MOPED("AM"),
    MOTORCYCLE("A"),
    CAR("B"),
    CAR_WITH_TRAILER("BE"),
    TRUCK("C");

    private final String code;

    LicenseClass(String code) {
        this.code = code;
    }

    public String getCode() {
        return code;
    }

    public static LicenseClass fromCode(String code) {
        for (LicenseClass licenseClass : values()) {
            if (licenseClass.code.equals(code)) {
                return licenseClass;
            }
        }
        throw new IllegalArgumentException("unknown licence class code: " + code);
    }
}
