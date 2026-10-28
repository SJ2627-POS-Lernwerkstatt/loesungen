package businessservice.service;

import businessservice.model.Order;
import businessservice.model.Parcel;
import businessservice.model.Zone;

import java.util.Map;

/** The tariff of the shipping company. All amounts in cent. */
public class ShippingRules {

    static final int[] WEIGHT_STEPS_GRAMS = {2_000, 5_000, 10_000, 31_500};
    static final Map<Zone, long[]> PRICES = Map.of(
            Zone.DOMESTIC, new long[]{490, 690, 990, 1490},
            Zone.EU, new long[]{990, 1390, 1890, 2890},
            Zone.WORLD, new long[]{1690, 2490, 3490, 5490});
    static final long BULKY_SURCHARGE_CENTS = 1000;
    static final long FREE_SHIPPING_FROM_CENTS = 5000;

    /** Postage by zone and weight step, without surcharge. */
    long postageCents(Zone zone, Parcel parcel) {
        for (int step = 0; step < WEIGHT_STEPS_GRAMS.length; step++) {
            if (parcel.weightGrams() <= WEIGHT_STEPS_GRAMS[step]) {
                return PRICES.get(zone)[step];
            }
        }
        throw new ParcelTooHeavyException(parcel);
    }

    long parcelCents(Order order, Parcel parcel) {
        long postage = postageCents(order.zone(), parcel);
        if (freeShipping(order)) {
            postage = 0;
        }
        return postage + (parcel.bulky() ? BULKY_SURCHARGE_CENTS : 0);
    }

    boolean freeShipping(Order order) {
        return order.zone() == Zone.DOMESTIC && order.goodsValueCents() >= FREE_SHIPPING_FROM_CENTS;
    }
}
