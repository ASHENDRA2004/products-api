package uk.ac.westminster.products_api;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import uk.ac.westminster.products_api.repository.ProductRepository;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

// Tutorial 8: ProductService tested ON ITS OWN. The repository is a Mockito fake,
// so a failing test here points at a business rule in the service, never at storage.
// This only works because Tutorial 7 made the repository arrive through the constructor.
@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    private ProductRepository repository;     // "make me a fake of this interface"

    @InjectMocks
    private ProductService service;           // "make the REAL class and give it the fakes"

    private final Product ebook =
            new DigitalProduct(1L, "E-book", 9.99, "/dl/1", 4.2);
    private final Product monitor =
            new PhysicalProduct(2L, "Monitor", 249.99, 5.4, "60x40");

    // ── Activity 2: when(...).thenReturn(...) ──────────────────

    @Test
    void shouldReturnAllProducts() {
        // "when the repository is asked for all products, answer with this list"
        when(repository.findAll()).thenReturn(List.of(ebook, monitor));

        List<Product> result = service.getAllProducts();

        assertEquals(2, result.size());
        assertEquals("E-book", result.get(0).getName());
    }

    @Test
    void shouldReturnProductById() {
        when(repository.findById(1L)).thenReturn(Optional.of(ebook));

        Product result = service.getProductById(1L);

        assertEquals("E-book", result.getName());
        assertEquals(9.99, result.getPrice(), 0.001);
    }

    @Test
    void shouldThrowExceptionWhenProductNotFound() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ProductNotFoundException.class,
                () -> service.getProductById(99L));
    }

    // ── Activity 3: verify(...) and never() ────────────────────

    @Test
    void shouldSaveNewProduct() {
        Product notes = new DigitalProduct(null, "Course notes", 4.99, "/dl/2", 1.1);
        when(repository.save(notes)).thenReturn(notes);

        Product result = service.addProduct(notes);

        verify(repository).save(notes);
        assertEquals("Course notes", result.getName());
    }

    @Test
    void shouldIgnoreClientIdWhenAddingProduct() {
        // Business rule from Tutorial 7: POST always creates, so the service clears any id sent in.
        Product sneaky = new DigitalProduct(1L, "Overwrite attempt", 1.00, "/dl/x", 0.5);
        when(repository.save(sneaky)).thenReturn(sneaky);

        service.addProduct(sneaky);

        verify(repository).save(sneaky);
        assertNull(sneaky.getId());
    }

    @Test
    void shouldDeleteProductWhenFound() {
        when(repository.findById(1L)).thenReturn(Optional.of(ebook));

        service.deleteProduct(1L);

        verify(repository).delete(1L);
    }

    @Test
    void shouldNotDeleteWhenProductMissing() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ProductNotFoundException.class,
                () -> service.deleteProduct(99L));

        verify(repository, never()).delete(any());
    }

    // ── Extra business rules that live in the service ─────────

    @Test
    void shouldReturnOnlyMatchingProductsWhenSearchingByName() {
        when(repository.findAll()).thenReturn(List.of(ebook, monitor));

        List<Product> result = service.findByName("Moni");

        assertEquals(1, result.size());
        assertEquals("Monitor", result.get(0).getName());
    }

    @Test
    void shouldReturnOnlyCheaperProductsWhenFilteringByPrice() {
        when(repository.findAll()).thenReturn(List.of(ebook, monitor));

        List<Product> result = service.findCheaperThan(100.0);

        assertEquals(1, result.size());
        assertEquals("E-book", result.get(0).getName());
    }

    @Test
    void shouldReturnEachProductsOwnSummary() {
        when(repository.findAll()).thenReturn(List.of(ebook, monitor));

        List<String> result = service.getAllSummaries();

        assertEquals(List.of("Digital: E-book | Download: /dl/1",
                             "Physical: Monitor | Weight: 5.4 kg"), result);
    }
}
