package businessservice.service;

public class UnknownCustomerException extends RuntimeException {

    public UnknownCustomerException(String customerId) {
        super("unknown customer " + customerId);
    }
}
