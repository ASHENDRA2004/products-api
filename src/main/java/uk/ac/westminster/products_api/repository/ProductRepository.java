package uk.ac.westminster.products_api.repository;

import java.util.List;
import java.util.Optional;

import uk.ac.westminster.products_api.Product;

// Tutorial 7: a contract. No annotation, no bodies, no fields.
// It says WHAT storage must do, never HOW.
// An interface is not a bean - only the class that implements it is.
public interface ProductRepository {

    // Every product. An empty list if there are none - never null.
    List<Product> findAll();

    // One product, or Optional.empty() when the id does not exist. The caller decides what that means.
    Optional<Product> findById(Long id);

    // Insert (no id yet) or update (id already set). Returns the product because storage may assign the id.
    Product save(Product product);

    // Removes the product with that id if it is there.
    void delete(Long id);
}
