# Tutorial 5 — Polymorphism & Abstraction: my answers

## Activity 0 — Predict the Output

Rule: **Compiles?** = look at the declared type (left of `=`). **Which version runs?** = look at the object made with `new` (right of `=`).

| # | Statement | Compiles? | Which version runs — or why not? |
|---|-----------|-----------|----------------------------------|
| 1 | `a.getSummary()` | Yes | Product's getSummary(), because `a` really is a Product. |
| 2 | `b.getSummary()` | Yes | DigitalProduct's getSummary(). The variable says Product, but the object is a DigitalProduct, so its override runs. |
| 3 | `c.getSummary()` | Yes | DigitalProduct's getSummary(). |
| 4 | `b.getDownloadUrl()` | No | The declared type Product has no getDownloadUrl(), so the compiler stops it (even though the object has it). |
| 5 | `c.getDownloadUrl()` | Yes | DigitalProduct's getDownloadUrl(). |
| 6 | `a.getDownloadUrl()` | No | Product has no getDownloadUrl(). |
| 7 | `((DigitalProduct) b).getDownloadUrl()` | Yes | DigitalProduct's getDownloadUrl(). The cast is true, `b` really is a DigitalProduct. |
| 8 | `((DigitalProduct) a).getDownloadUrl()` | Yes | Compiles, but at runtime throws **ClassCastException**, because `a` is a plain Product, not a DigitalProduct. |

**Rows 7 vs 8:** both compile because the cast tells the compiler "trust me"; the compiler only sees the declared type Product and cannot know which object is inside, so the check happens at runtime — in row 7 the object really is a DigitalProduct, in row 8 it is not, so it crashes.

## Activity 1 — Task 5 (new JSON field)

A new field **`summary`** appeared in GET /products. Jackson builds JSON from getters, so it called `getSummary()`; the value comes from DigitalProduct's override on the digital product and from Product's version (later PhysicalProduct's override) on the physical one.

## Activity 1 — Task 6 (break it on purpose)

With `@Override` on `getsummary()` the compiler says *"method does not override or implement a method from a supertype"*. Without `@Override` there is no error, but the method is just a new, separate method, so the digital product silently falls back to the generic summary. `@Override` protects me from typos and wrong signatures; without it the bug is hidden, which is more dangerous.

## Activity 2 — Task 9 (annotation experiment)

The code works without `@Override`, but I should always write it because if I make a typo or change the signature, the compiler catches the mistake instead of silently creating a new method that never gets called.

## Activity 3 — Task 12 (abstract method)

When the PhysicalProduct override is commented out, the error is *"PhysicalProduct is not abstract and does not override abstract method getSummary() in Product"*. An abstract method is safer than a generic default because every subclass is **forced** to give its own answer — the compiler will not let anyone forget.

## Activity 4 — Task 16 (Discountable)

A second new field **`discountedPrice`** appeared in the JSON (from `getDiscountedPrice()`). Both classes compile with different `applyDiscount` code because **the interface fixes the signature, not the body** — each class decides how to keep the promise (Digital: full rate; Physical: capped at 20%).

## Activity 5 — Task 19 (casting experiment)

`p.applyDiscount(0.10);` inside the `for (Product p : products)` loop gives *"cannot find symbol: method applyDiscount(double), location: variable p of type Product"*. It fails because the compiler only looks at the declared type `Product`, and Product does not implement Discountable — even though every object in the list really is Discountable. `if (p instanceof Discountable d) { d.applyDiscount(0.10); }` compiles because it checks and casts to the capability first. (Both experiments were deleted afterwards.)

**Discussion — a third subclass:** zero lines of `getAllSummaries()` need to change, because the loop only calls `p.getSummary()` and each object picks its own version at runtime.

## Stretch

- `BundleProduct` overrides `getSummary()` to report how many items it contains, and it already is in the seed data. `getAllSummaries()` needed **zero** changes.
- Should BundleProduct implement Discountable? My answer: **not yet**. We would first need to decide if the discount goes on the bundle price or on each item. Items have different rules (physical is capped at 20%), so discounting the bundle price could break the shipping rule. Until that rule is decided, it stays out.
