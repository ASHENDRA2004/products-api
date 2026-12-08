package uk.ac.westminster.products_api;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;

import uk.ac.westminster.products_api.repository.ProductRepository;

// Tutorial 7: the service holds business rules only. Storage lives behind ProductRepository,
// so this class does not know or care whether products are in a HashMap or a database.
@Service
public class ProductService {

    // The interface, never the implementation.
    private final ProductRepository repository;

    // Constructor injection: one constructor, so Spring uses it automatically (no annotation needed).
    // In a test I can write new ProductService(anyRepositoryILike).
    public ProductService(ProductRepository repository) {
        this.repository = repository;
    }

    public List<Product> getAllProducts() {
        return repository.findAll();
    }

    // Tutorial 5: one method call, different answer per object. No instanceof, no casts.
    // A new subclass needs zero changes here.
    public List<String> getAllSummaries() {
        List<String> summaries = new ArrayList<>();
        for (Product p : repository.findAll()) {
            summaries.add(p.getSummary());
        }
        return summaries;
    }

    // Tutorial 6 behaviour kept exactly: a missing id is a 404, thrown from the service.
    public Product getProductById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException(id));
    }

    // Business rule: POST always creates a NEW product, so any id sent by the client is ignored
    // and the repository assigns the next one (same behaviour as before the refactor).
    public Product addProduct(Product product) {
        product.setId(null);
        return repository.save(product);
    }

    public void deleteProduct(Long id) {
        getProductById(id);   // throws 404 if it is not there
        repository.delete(id);
    }

    // Search rules are about products, not storage, so they stay in the service.
    public List<Product> findByName(String name) {
        return repository.findAll().stream()
                .filter(p -> p.getName().contains(name))
                .toList();
    }

    // stretch task: a rule about products, not about HTTP, so it lives in the service
    public List<Product> findCheaperThan(double price) {
        return repository.findAll().stream()
                .filter(p -> p.getPrice() < price)
                .toList();
    }
}
