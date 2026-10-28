package restfulapi.service;

public class ProductExistsException extends RuntimeException {

    public ProductExistsException(String sku) {
        super("product " + sku + " already exists");
    }
}
