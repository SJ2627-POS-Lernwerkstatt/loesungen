package businessservice.model;

/** Limits for bronze, silver and gold. Sprint in hundredths of a second (lower is better), the others in cm. */
public enum Discipline {
    SPRINT_60M(false, 1050, 980, 920),
    LONG_JUMP(true, 330, 380, 430),
    BALL_THROW(true, 2800, 3400, 4000);

    private final boolean higherIsBetter;
    private final int bronze;
    private final int silver;
    private final int gold;

    Discipline(boolean higherIsBetter, int bronze, int silver, int gold) {
        this.higherIsBetter = higherIsBetter;
        this.bronze = bronze;
        this.silver = silver;
        this.gold = gold;
    }

    public boolean higherIsBetter() {
        return higherIsBetter;
    }

    public int bronze() {
        return bronze;
    }

    public int silver() {
        return silver;
    }

    public int gold() {
        return gold;
    }
}
