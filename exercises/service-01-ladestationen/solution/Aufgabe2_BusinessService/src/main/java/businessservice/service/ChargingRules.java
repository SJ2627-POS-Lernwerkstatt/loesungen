package businessservice.service;

import businessservice.model.ChargingSession;
import businessservice.model.ChargingStation;

import java.time.Duration;

/** Billing rules for one charging session. All amounts in cents. */
public class ChargingRules {

    static final int MIN_SECONDS = 120;
    static final int AC_CENTS_PER_KWH = 39;
    static final int DC_CENTS_PER_KWH = 59;
    static final int FREE_MINUTES = 240;
    static final int BLOCKING_CENTS_PER_MINUTE = 10;
    static final int MAX_BLOCKING_CENTS = 1200;

    public boolean counts(ChargingSession session) {
        return Duration.between(session.start(), session.end()).getSeconds() >= MIN_SECONDS;
    }

    /** Energy price, rounded to whole cents (half up). */
    public long energyCents(ChargingSession session, ChargingStation station) {
        int centsPerKwh = station.isAc() ? AC_CENTS_PER_KWH : DC_CENTS_PER_KWH;
        return (session.energyWh() * (long) centsPerKwh + 500) / 1000;
    }

    /** 10 cents for every started minute after the first 240 minutes, at most 12 euros. */
    public long blockingCents(ChargingSession session) {
        long seconds = Duration.between(session.start(), session.end()).getSeconds();
        long extraSeconds = seconds - FREE_MINUTES * 60L;
        if (extraSeconds <= 0) {
            return 0;
        }
        long startedMinutes = (extraSeconds + 59) / 60;
        return Math.min(startedMinutes * BLOCKING_CENTS_PER_MINUTE, MAX_BLOCKING_CENTS);
    }

    public long priceCents(ChargingSession session, ChargingStation station) {
        if (!counts(session)) {
            return 0;
        }
        return energyCents(session, station) + blockingCents(session);
    }
}
