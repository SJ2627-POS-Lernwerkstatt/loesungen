package restfulapi.service;

public class SoldOutException extends RuntimeException {

    public SoldOutException(int requested, int left) {
        super("requested " + requested + " tickets, only " + left + " left");
    }
}
