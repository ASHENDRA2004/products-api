# Controller → Service → Repository — UML Class Diagram (Tutorial 7)

- `ProductController ..> ProductService` — **dependency** (dotted line, open arrow). Injected through the controller's constructor.
- `ProductService ..> ProductRepository` — **dependency on the interface**, not on `InMemoryProductRepository`. This arrow is the design claim: the service does not know how products are stored.
- `ProductRepository <|.. InMemoryProductRepository` — **realisation** (dashed line, hollow triangle). The only thing that touches the concrete class is this arrow coming up from it.
- `ProductRepository ..> Product` — the storage contract is about products.
- Every arrow points downwards; nothing points back up to the controller.

Source: [`Product.puml`](Product.puml) (render it in IntelliJ's PlantUML plugin). The full `Product` hierarchy is in [`product-hierarchy.puml`](product-hierarchy.puml).

```mermaid
classDiagram
    class Product {
        <<abstract>>
        -Long id
        -String name
        -double price
        +getSummary()* String
        +getId() Long
        +setId(Long id) void
    }
    class ProductController {
        -ProductService productService
        +ProductController(ProductService productService)
        +getAllProducts() List~Product~
        +getSummaries() List~String~
        +getProductById(Long id) Product
        +addProduct(DigitalProduct product) Product
        +deleteProduct(Long id) void
        +search(String name) List~Product~
        +cheaperThan(double price) List~Product~
    }
    class ProductService {
        -ProductRepository repository
        +ProductService(ProductRepository repository)
        +getAllProducts() List~Product~
        +getAllSummaries() List~String~
        +getProductById(Long id) Product
        +addProduct(Product product) Product
        +deleteProduct(Long id) void
        +findByName(String name) List~Product~
        +findCheaperThan(double price) List~Product~
    }
    class ProductRepository {
        <<interface>>
        +findAll() List~Product~
        +findById(Long id) Optional~Product~
        +save(Product product) Product
        +delete(Long id) void
    }
    class InMemoryProductRepository {
        -Map~Long, Product~ store
        -Long nextId
        +InMemoryProductRepository()
        +findAll() List~Product~
        +findById(Long id) Optional~Product~
        +save(Product product) Product
        +delete(Long id) void
    }
    ProductRepository <|.. InMemoryProductRepository
    ProductController ..> ProductService
    ProductService ..> ProductRepository
    ProductRepository ..> Product
```
