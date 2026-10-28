package businessservice.service;

import businessservice.model.Parcel;

public class ParcelTooHeavyException extends RuntimeException {

    public ParcelTooHeavyException(Parcel parcel) {
        super("parcel " + parcel.trackingId() + " weighs " + parcel.weightGrams() + " g, at most 31500 g allowed");
    }
}
