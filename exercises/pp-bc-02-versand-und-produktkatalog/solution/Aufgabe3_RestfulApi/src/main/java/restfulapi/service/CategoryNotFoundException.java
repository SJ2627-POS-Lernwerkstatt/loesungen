package restfulapi.service;

public class CategoryNotFoundException extends RuntimeException {

    public CategoryNotFoundException(String slug) {
        super("no category " + slug);
    }
}
