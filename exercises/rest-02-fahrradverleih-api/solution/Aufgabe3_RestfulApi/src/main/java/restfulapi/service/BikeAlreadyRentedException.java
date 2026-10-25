package restfulapi.service;

public class BikeAlreadyRentedException extends RuntimeException {

    public BikeAlreadyRentedException(String inventoryNumber) {
        super("bike " + inventoryNumber + " is already rented");
    }
}
