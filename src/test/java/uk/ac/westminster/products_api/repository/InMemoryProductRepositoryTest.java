package uk.ac.westminster.products_api.repository;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import uk.ac.westminster.products_api.DigitalProduct;
import uk.ac.westminster.products_api.Product;

import static org.junit.jupiter.api.Assertions.*;

// Tutorial 8: the REAL repository. No Mockito - it has no collaborators, so we just use new.
// In ProductServiceTest the repository was a mock, so none of this code ever ran there.
class InMemoryProductRepositoryTest {

    private InMemoryProductRepository repository;

    @BeforeEach
    void setUp() {
        repository = new InMemoryProductRepository();   // fresh for every test (includes the 3 seed products)
    }

    @Test
    void shouldAssignIdWhenSavingNewProduct() {
        Product notes = new DigitalProduct(null, "Course notes", 4.99, "/dl/2", 1.1);

        Product saved = repository.save(notes);

        assertNotNull(saved.getId());                       // not "== 1": the seed products used 1-3
        assertSame(notes, repository.findById(saved.getId()).get());
    }

    @Test
    void shouldReturnEmptyWhenIdDoesNotExist() {
        Optional<Product> result = repository.findById(999L);

        assertTrue(result.isEmpty());
    }

    @Test
    void shouldDeleteProduct() {
        Product saved = repository.save(new DigitalProduct(null, "Temp", 1.00, "/dl/t", 0.1));
        Long id = saved.getId();

        repository.delete(id);

        assertTrue(repository.findById(id).isEmpty());
    }

    @Test
    void shouldKeepIdWhenSavingExistingProduct() {
        Product saved = repository.save(new DigitalProduct(null, "Notes", 4.99, "/dl/2", 1.1));
        int before = repository.findAll().size();

        saved.setName("Notes v2");
        repository.save(saved);                             // update, not insert

        assertEquals(before, repository.findAll().size());
        assertEquals("Notes v2", repository.findById(saved.getId()).get().getName());
    }

    @Test
    void shouldReturnCopyFromFindAll() {
        int before = repository.findAll().size();

        repository.findAll().clear();                       // a caller messing with the list

        assertEquals(before, repository.findAll().size());
    }
}
