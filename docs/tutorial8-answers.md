# Tutorial 8 — Testing & Code Quality: my answers

## Activity 0 — Will This Test Ever Fail?

Question for every row: **what change to the code would turn this test red?**

| # | Test | Can it fail? | What change would turn it red? |
|---|------|--------------|--------------------------------|
| 1 | `assertEquals(p, p)` | No | It compares the product with itself, so it is always true whatever findById returns (only an exception before it could stop it, and that is not what it checks). |
| 2 | `try { findById(99L) } catch (ProductNotFoundException e) {}` | No | If findById stopped throwing, the try block just finishes and the test still passes — nothing says "fail if no exception". |
| 3 | `assertThrows(ProductNotFoundException.class, () -> findById(99L))` | Yes | If findById stopped throwing for a missing id (e.g. returned null), or threw a different exception. |
| 4 | `service.findAll();` with no assertion | No | No assertion at all; it only fails if findAll crashes. It checks nothing about the result. |
| 5 | `assertNotNull(service.findById(1L))` | Yes (weakly) | If findById returned null or threw for id 1. It would NOT notice the wrong product being returned. |
| 6 | `repository.findById(1L).get().getName()` | No | It calls the **mock**, not the service, so it only checks what we told the mock to answer. The service is never called. |
| 7 | `ebook.setPrice(5.00); assertEquals(5.00, ebook.getPrice(), 0.001)` | Yes | If setPrice did not store the value (or getPrice returned the wrong field). |

**Rows 2 vs 3:** row 2 passes even when the code is broken because a try/catch with no `fail()` is happy whether or not the exception happens; `assertThrows` fails the test when nothing is thrown.

**Discussion:** a marker finding row 1 or row 2 would conclude the tests give green ticks and coverage without checking anything.

## Activity 1 — First JUnit tests

- **Task 3:** `spring-boot-starter-webmvc-test` (scope test) was missing from `pom.xml` — added; it brings JUnit 5, Mockito and MockMvc.
- **Task 5:** `shouldRejectNegativePrice` **failed first** — my `setPrice` had no check. Added `if (price < 0) throw new IllegalArgumentException(...)` to `Product.setPrice` (the Lecture 2 rule). Now green.
- **Task 6:** with `price < -1`, the failure is *"Expected IllegalArgumentException to be thrown, but nothing was thrown."* Put back to `price < 0`.

## Activity 2 — Mockito

- **Task 8 in English:** "when the repository is asked for all products, answer with this list (ebook, monitor)."
- **Task 10:** removing `@ExtendWith(MockitoExtension.class)` or removing `@Mock` both give *Cannot invoke "…findAll()" because "this.repository" is null*. `@ExtendWith` switches Mockito on for the class (without it no annotation is processed); `@Mock` tells Mockito which field to fill with a fake — miss either and the field stays null.
- **Task 11 (forget the when line):** prediction: ProductNotFoundException. Result: **ProductNotFoundException**. An unstubbed mock returns its empty default, `Optional.empty()`, so the service correctly says "not found".
- My service method names are `getAllProducts` / `getProductById` (not findAll / findById), so the tests use those.

## Activity 3 — verify

- **Task 13:** replacing `return repository.save(product);` with `return product;` gives *"Wanted but not invoked: repository.save(…)"*. The `assertEquals` on the name still passed — only `verify` noticed nothing was saved.
- **Task 14:** `shouldNotDeleteWhenProductMissing` uses `verify(repository, never()).delete(any())`.

## Activity 4 — Boundary tests

- **Test names (task 15):** shouldApplyDiscountWhenRateIsOrdinary (0.10 → 8.991), shouldKeepFullPriceWhenRateIsZero (0 → 9.99), shouldApplyDiscountWhenRateIsExactlyTwentyPercent (0.20 → 7.992), shouldRejectDiscountWhenRateIsNegative (-0.01), shouldRejectDiscountWhenRateIsAboveTwentyPercent (0.21), shouldKeepPriceUnchangedWhenDiscountIsRejected.
- **Task 17 — who was wrong?** The **code**. `DigitalProduct.applyDiscount` accepted any rate, so the -0.01, 0.21 and "unchanged after rejection" tests were red. Added `if (rate < 0 || rate > 0.20) throw new IllegalArgumentException("Discount must be between 0 and 20%")`. `PhysicalProduct` used to silently cap at 20%; it now follows the same rule.
- **Why 0.20 and 0.21, not 0.10 and 0.50?** Bugs live on the line: a `<` vs `<=` mistake only shows up at the exact edge. If someone changes `rate > 0.20` to `rate >= 0.20`, **shouldApplyDiscountWhenRateIsExactlyTwentyPercent** turns red.

## Activity 5 — Coverage

- **Task 19:** `InMemoryProductRepository` was mostly red because in `ProductServiceTest` the repository was a mock, so its real code never ran. `InMemoryProductRepositoryTest` (created with `new` in `@BeforeEach`, no Mockito) covers save/findById/findAll/delete. The new-product test checks the id is **not null**, not `1`, because the seed products already use 1–3.
- **Task 20:** every test has an answer to "what would turn it red?" — no test without an assertion, no `assertEquals(x, x)`, no try/catch.

## Activity 6 — Marker's command

- `./mvnw test` → see the `Tests run:` Results line and BUILD SUCCESS (screenshot for report Section 4).
- Three sentences: [`TESTING-NOTES.md`](../TESTING-NOTES.md).

## Exit ticket

1. `when(...)` goes in **Arrange** and tells the mock what to answer; `verify(...)` goes in **Assert** and checks the service actually called the mock.
2. A null `@Mock` field: forgot `@ExtendWith(MockitoExtension.class)` on the class, or forgot `@Mock` on the field.
3. Row 2 of Activity 0 (try/catch with no fail) could never fail; none of mine can, because every exception check uses `assertThrows`.

## Stretch — @WebMvcTest

`ProductControllerTest` uses `@WebMvcTest(ProductController.class)`, an `@Autowired MockMvc` and a `@MockitoBean ProductService`: `GET /products/1` → 200 with `$.name = "E-book"`; `GET /products/99` → 404 from `GlobalExceptionHandler`, without starting the application.
