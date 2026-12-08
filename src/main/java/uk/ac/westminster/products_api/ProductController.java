package uk.ac.westminster.products_api;

import java.util.List;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ProductController {

    // Tutorial 7: constructor injection. The field is final, so it can never be null or reassigned,
    // and the constructor signature lists everything this class needs.
    private final ProductService productService;

    // One constructor, so Spring uses it automatically - no annotation needed on it (Spring 4.3+).
    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @GetMapping("/products")
    public List<Product> getAllProducts() {
        return productService.getAllProducts();
    }

    // Literal path, so it does not clash with /products/{id}
    @GetMapping("/products/summaries")
    public List<String> getSummaries() {
        return productService.getAllSummaries();
    }

    @GetMapping("/products/{id}")
    public Product getProductById(@PathVariable Long id) {
        return productService.getProductById(id);
    }

    // Temporary fix (Tutorial 5): Product is abstract, so Jackson cannot build one. Proper fix in Lectures 6-7.
    @PostMapping("/products")
    public Product addProduct(@RequestBody DigitalProduct product) {
        return productService.addProduct(product);
    }

    @DeleteMapping("/products/{id}")
    public void deleteProduct(@PathVariable Long id) {
        productService.deleteProduct(id);
    }

    // literal path, so it does not clash with /products/{id}
    @GetMapping("/products/search")
    public List<Product> search(@RequestParam String name) {
        return productService.findByName(name);
    }

    @GetMapping("/products/cheaper-than")
    public List<Product> cheaperThan(@RequestParam double price) {
        return productService.findCheaperThan(price);
    }
}
