package businessservice.service;

import businessservice.model.ProductGroup;
import businessservice.model.Purchase;
import businessservice.model.Tier;

/** Bonus points of one purchase. Knows nothing about tiers changing. */
public class BonusCalculator {

    public long points(Purchase purchase, Tier tier) {
        long euros = purchase.amountCents() / 100;
        long base = euros * pointsPerEuro(purchase.group());
        return switch (tier) {
            case BASIC -> base;
            case SILVER -> base * 3 / 2;
            case GOLD -> base * 2;
        };
    }

    private static long pointsPerEuro(ProductGroup group) {
        return switch (group) {
            case FOOD -> 1;
            case ELECTRONICS -> 2;
            case FASHION -> 3;
        };
    }
}
