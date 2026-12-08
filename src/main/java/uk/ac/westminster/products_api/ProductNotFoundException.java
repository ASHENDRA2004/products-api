package uk.ac.westminster.products_api;

// Thrown by the service when an id does not exist.
// The GlobalExceptionHandler turns it into a 404 with a JSON body instead of a 500.
public class ProductNotFoundException extends RuntimeException {

    private final Long id;

    public ProductNotFoundException(Long id) {
        super("Product with id " + id + " was not found");
        this.id = id;
    }

    public Long getId() {
        return id;
    }
}
