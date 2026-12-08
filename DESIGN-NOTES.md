# Design Notes

## Tutorial 7 — Constructor injection and the ProductRepository interface (LO4)

**(a) Modularity:** I applied the Dependency Inversion Principle: `ProductService` depends only on the `ProductRepository` interface (`src/main/java/uk/ac/westminster/products_api/repository/ProductRepository.java`), so the business rules in the service and the HashMap storage in `InMemoryProductRepository` now live in separate layers that meet only through four method signatures.

**(b) Testability:** Because `ProductController` and `ProductService` now receive their collaborators through constructors instead of `@Autowired` fields, a test can write `new ProductService(fakeRepository)` with any `ProductRepository` it likes (for example a Mockito mock in Lecture 8), which was impossible in Lecture 6 when Spring set a private field by reflection and the service built its own `List<Product>`.

**(c) The swap test:** Moving to a database would mean adding one new class such as `JdbcProductRepository implements ProductRepository` and removing `@Repository` from `InMemoryProductRepository` (or marking the new one `@Primary`), while `ProductService.java`, `ProductController.java` and every endpoint would change by zero lines, because they never name the concrete class.
