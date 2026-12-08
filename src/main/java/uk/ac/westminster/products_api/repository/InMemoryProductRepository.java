package uk.ac.westminster.products_api.repository;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.stereotype.Repository;

import uk.ac.westminster.products_api.BundleProduct;
import uk.ac.westminster.products_api.DigitalProduct;
import uk.ac.westminster.products_api.PhysicalProduct;
import uk.ac.westminster.products_api.Product;

// Tutorial 7: the only class that knows products live in a HashMap.
// @Repository makes it a bean: the container creates ONE instance at startup (singleton scope)
// and injects that same object wherever a ProductRepository is asked for.
@Repository
public class InMemoryProductRepository implements ProductRepository {

    // A Map keyed by id, not a List: findById and delete become one line instead of a loop.
    private final Map<Long, Product> store = new HashMap<>();
    private Long nextId = 1L;

    // Seed data moved here from ProductService. save() assigns the ids, so we pass null.
    public InMemoryProductRepository() {
        Product ebook = save(new DigitalProduct(
                null, "Clean Code (E-book)", 29.99,
                "/downloads/clean-code.pdf", 4.2));

        Product monitor = save(new PhysicalProduct(
                null, "27-inch Monitor", 249.99,
                5.4, "61cm x 41cm x 18cm"));

        // A bundle IS-A Product and HAS-A list of Products
        save(new BundleProduct(
                null, "Developer Starter Kit", 259.99,
                List.of(ebook, monitor)));
    }

    @Override
    public Product save(Product product) {
        // Assign the id BEFORE putting it in the map, or the key would be null.
        if (product.getId() == null) {
            product.setId(nextId++);   // use the value, then add one
        }
        store.put(product.getId(), product);
        return product;
    }

    @Override
    public List<Product> findAll() {
        // A copy, so callers cannot modify the storage by accident.
        return new ArrayList<>(store.values());
    }

    @Override
    public Optional<Product> findById(Long id) {
        // Turns "maybe null" into "definitely an Optional".
        return Optional.ofNullable(store.get(id));
    }

    @Override
    public void delete(Long id) {
        store.remove(id);
    }
}
