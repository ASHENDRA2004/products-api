# Tutorial 7 — Spring IoC & Dependency Injection: my answers

## Activity 0 — Who Builds This Object?

Rule: a class is a bean only if it **(Q1) has a stereotype annotation** and **(Q2) sits in or below the `@SpringBootApplication` package** (`com.example.shop`). Anything made with `new` is never a bean.

| # | Class or line | Bean? | Who creates it — and when? |
|---|---------------|-------|----------------------------|
| 1 | `@RestController class ProductController` | Yes | The container, at startup. `@RestController` is a stereotype and the class is in `com.example.shop.controller`, so the component scan finds it. |
| 2 | `@Service class ProductService` | Yes | The container, at startup (one singleton instance), then injected into the controller. |
| 3 | `class ProductService` (annotation deleted) | No | Fails **Q1** — no stereotype annotation, so Spring never considers it. The controller then fails at startup because nothing can fill its `ProductService`. |
| 4 | `new ArrayList<>()` inside `ProductService` | No | Created by **my code** with `new` when ProductService is constructed. It is not a bean — it is storage hard-wired inside the service. |
| 5 | `@Component class SlugGenerator` | Yes | The container, at startup. It is in `com.example.shop.util`, which is below `com.example.shop`. |
| 6 | `@Component class PdfExporter` | No | Fails **Q2** — it is in `com.thirdparty.tools`, outside the scanned tree, so it is invisible even though it is annotated. |
| 7 | `new Product(1L, "Mug", 8.50)` | No | Created by **my code** with `new`. Product is a domain object (data), not a bean. |
| 8 | `@Repository class InMemoryProductRepository` | Yes | The container, at startup (singleton), then injected wherever a `ProductRepository` is asked for. |

**Rows 4 vs 7:** `new ArrayList<>()` is the design problem because the service is building its own *collaborator* (its storage), so the storage can never be swapped or faked; `new Product(...)` is fine and always will be, because a Product is just *data* — creating domain objects with `new` is normal, they are not services anyone needs to swap.

**Row 6 discussion:** if `PdfExporter` were injected somewhere, the error would be *"Parameter 0 of constructor in … required a bean of type '…PdfExporter' that could not be found"* — and it would appear **at startup**, before any request, because the container wires every bean when the application context is built.

## Activity 1 — Constructor injection

- **Task 3:** after adding `final`, the compiler says *"variable productService not initialized in the default constructor"* (IntelliJ: *"variable productService might not have been initialized"*). That is correct: a final field must be assigned during construction.
- **Task 4:** `ProductController` now has one constructor `ProductController(ProductService productService)` and `@Autowired` (and its import) is gone.
- **Task 5 — what improved if the output is identical?** The field is now `final`, so it can never be null or reassigned; the constructor signature shows the controller's dependency at a glance; and the controller can be created in a plain test with `new ProductController(someService)`.
- **Task 6 — missing bean:** with `@Service` commented out the app refuses to start: *"Parameter 0 of constructor in uk.ac.westminster.products_api.ProductController required a bean of type 'uk.ac.westminster.products_api.ProductService' that could not be found."* Failing **at startup** is better than failing on the first request, because the mistake is found immediately by the developer instead of by a user hitting an endpoint later.

## Activity 2 — The contract

- **Task 9:** adding `private List<Product> store = new ArrayList<>();` to the interface gives *"modifier private not allowed here"*. An interface cannot hold instance state: every field in an interface is implicitly `public static final` (a constant), because an interface is only a contract, not an object.

## Activity 3 — InMemoryProductRepository

- Storage is a `Map<Long, Product>` plus `nextId`. `save()` assigns the id **before** putting the product in the map. `findAll()` returns a copy, `findById()` uses `Optional.ofNullable`, `delete()` is one line.
- The three seed products (E-book, Monitor, Developer Starter Kit bundle) moved from `ProductService` into the repository constructor, created with `null` ids so `save()` assigns 1, 2, 3.

## Activity 4 — Wiring

- `ProductService` has one constructor taking a `ProductRepository`, no collection field, and still throws `ProductNotFoundException` from `getProductById`.
- **Task 17 — why the interface version is better when both work:** if the storage changes (e.g. to a database with `JdbcProductRepository`), a service that depends on `ProductRepository` needs no changes at all, while a service that names `InMemoryProductRepository` would have to be edited and recompiled for every storage change.

## Activity 5 — Prove it, then break it

- **Task 18:** every endpoint behaves the same as before: same products, ids and order; `GET /products/999` returns 404 with the JSON error body.
- **Task 19:** a product POSTed gets an id from the repository and is still there on every later `GET /products`, which shows there is **one `InMemoryProductRepository` instance shared by everything** — a singleton, created once by the container.
- **Task 20:** with a second `@Repository` class `JdbcProductRepository` the app will not start: *"Parameter 0 of constructor in …ProductService required a single bean, but 2 were found"*. Fix (a): `@Primary` on `InMemoryProductRepository`. Fix (b): delete `JdbcProductRepository` (with only one implementation, `@Primary` is noise). The project is back to exactly one implementation.
- **Discussion — lines of ProductService to change for a real database:** **zero**, because `ProductService` only names the `ProductRepository` interface; only the new repository class and which bean Spring picks would change.

## Activity 6 — UML and LO4

- Diagram updated in [`uml/Product.puml`](uml/Product.puml) / [`uml/Product.md`](uml/Product.md): `ProductRepository <|.. InMemoryProductRepository`, `ProductController ..> ProductService`, `ProductService ..> ProductRepository` (arrow lands on the interface).
- Three-sentence justification: [`DESIGN-NOTES.md`](../DESIGN-NOTES.md).
