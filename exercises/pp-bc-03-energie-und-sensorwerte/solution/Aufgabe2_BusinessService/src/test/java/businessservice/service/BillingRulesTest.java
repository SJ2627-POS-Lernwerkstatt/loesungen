package businessservice.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

class BillingRulesTest {

    private final BillingRules rules = new BillingRules();

    @ParameterizedTest(name = "{0} - {1}: {2} months")
    @CsvSource({
            "2026-01-15, 2026-01-20, 1",   // less than a month still counts
            "2026-01-15, 2026-02-15, 1",   // exactly one month
            "2026-01-15, 2026-02-16, 2",   // one day more starts the second month
            "2026-01-01, 2026-12-31, 12",
            "2026-01-01, 2027-01-01, 12"
    })
    void verify_billed_months(LocalDate from, LocalDate to, long expectedMonths) {
        assertThat(rules.billedMonths(from, to)).isEqualTo(expectedMonths);
    }

    @Test
    void verify_feed_in_credit_at_most_energy_price() {
        assertThat(rules.feedInCreditCents(45000, 600, 8)).isEqualTo(4800);
        assertThat(rules.feedInCreditCents(2500, 1000, 8)).isEqualTo(2500);
        assertThat(rules.feedInCreditCents(0, 0, 8)).isZero();
    }
}
