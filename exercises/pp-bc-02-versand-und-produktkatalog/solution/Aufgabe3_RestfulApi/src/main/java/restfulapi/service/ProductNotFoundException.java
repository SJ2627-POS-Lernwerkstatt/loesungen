package restfulapi.service;

public class ProductNotFoundException extends RuntimeException {

    public ProductNotFoundException(String sku) {
        super("no product " + sku);
    }
}
