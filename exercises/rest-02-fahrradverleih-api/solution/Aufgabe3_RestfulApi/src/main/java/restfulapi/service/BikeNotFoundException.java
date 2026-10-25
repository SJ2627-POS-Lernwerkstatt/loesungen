package restfulapi.service;

public class BikeNotFoundException extends RuntimeException {

    public BikeNotFoundException(String inventoryNumber) {
        super("no bike " + inventoryNumber);
    }
}
