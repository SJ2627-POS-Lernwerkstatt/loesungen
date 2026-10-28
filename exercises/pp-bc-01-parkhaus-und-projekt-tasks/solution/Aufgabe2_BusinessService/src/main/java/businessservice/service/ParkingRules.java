package businessservice.service;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

/** The tariff of the car park. All amounts in cent. */
public class ParkingRules {

    static final int FREE_MINUTES = 15;
    static final int BLOCK_MINUTES = 30;
    static final int BLOCKS_PER_DAY = 24 * 60 / BLOCK_MINUTES;
    static final long DAY_BLOCK_CENTS = 150;
    static final long NIGHT_BLOCK_CENTS = 50;
    static final long DAILY_CAP_CENTS = 1800;

    public long feeCents(LocalDateTime entry, LocalDateTime exit) {
        if (exit.isBefore(entry)) {
            throw new IllegalArgumentException("exit before entry: " + exit + " < " + entry);
        }
        long minutes = ChronoUnit.MINUTES.between(entry, exit);
        if (minutes <= FREE_MINUTES) {
            return 0;
        }
        long blocks = (minutes + BLOCK_MINUTES - 1) / BLOCK_MINUTES;
        long total = 0;
        for (long first = 0; first < blocks; first += BLOCKS_PER_DAY) {
            long window = 0;
            for (long block = first; block < Math.min(blocks, first + BLOCKS_PER_DAY); block++) {
                window += blockCents(entry.plusMinutes(block * BLOCK_MINUTES));
            }
            total += Math.min(window, DAILY_CAP_CENTS);
        }
        return total;
    }

    /** A block costs the day rate if it starts between 6:00 and 22:00, otherwise the night rate. */
    long blockCents(LocalDateTime start) {
        int hour = start.getHour();
        return hour >= 6 && hour < 22 ? DAY_BLOCK_CENTS : NIGHT_BLOCK_CENTS;
    }
}
