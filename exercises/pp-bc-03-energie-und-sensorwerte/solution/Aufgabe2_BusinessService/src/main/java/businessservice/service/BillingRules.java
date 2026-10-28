package businessservice.service;

import java.time.LocalDate;
import java.time.Period;

/** Rules of the tariff that do not depend on the repositories. */
public class BillingRules {

    /** Every started month of the period counts; at least one month. */
    long billedMonths(LocalDate from, LocalDate to) {
        Period period = Period.between(from, to);
        long months = period.toTotalMonths() + (period.getDays() > 0 ? 1 : 0);
        return Math.max(months, 1);
    }

    /** The feed-in credit lowers the energy price at most to zero; the base fee is always paid. */
    long feedInCreditCents(long energyCents, long fedInKwh, long feedInPerKwhCents) {
        return Math.min(fedInKwh * feedInPerKwhCents, energyCents);
    }
}
