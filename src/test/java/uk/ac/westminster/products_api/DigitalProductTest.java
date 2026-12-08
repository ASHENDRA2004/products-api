package uk.ac.westminster.products_api;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

// Tutorial 8: plain JUnit 5 - no Spring, no mocks. A product is a plain Java object.
// We test through DigitalProduct because Product is abstract.
class DigitalProductTest {

    private DigitalProduct newEbook() {
        return new DigitalProduct(1L, "E-book", 9.99, "/dl/1", 4.2);
    }

    // ── Activity 1: the price rule ─────────────────────────────

    @Test
    void shouldUpdatePriceWhenValid() {
        DigitalProduct ebook = newEbook();

        ebook.setPrice(7.49);

        assertEquals(7.49, ebook.getPrice(), 0.001);
    }

    @Test
    void shouldRejectNegativePrice() {
        DigitalProduct ebook = newEbook();

        assertThrows(IllegalArgumentException.class,
                () -> ebook.setPrice(-0.01));
    }

    // ── Activity 4: boundary tests for the discount rule (0 to 0.20) ──

    @Test
    void shouldApplyDiscountWhenRateIsOrdinary() {
        DigitalProduct ebook = newEbook();

        ebook.applyDiscount(0.10);

        assertEquals(8.991, ebook.getDiscountedPrice(), 0.001);   // 9.99 x 0.90
    }

    @Test
    void shouldKeepFullPriceWhenRateIsZero() {
        DigitalProduct ebook = newEbook();

        ebook.applyDiscount(0.0);

        assertEquals(9.99, ebook.getDiscountedPrice(), 0.001);    // lower boundary, accepted
    }

    @Test
    void shouldApplyDiscountWhenRateIsExactlyTwentyPercent() {
        DigitalProduct ebook = newEbook();

        ebook.applyDiscount(0.20);

        assertEquals(7.992, ebook.getDiscountedPrice(), 0.001);   // upper boundary, accepted: 9.99 x 0.80
    }

    @Test
    void shouldRejectDiscountWhenRateIsNegative() {
        DigitalProduct ebook = newEbook();

        assertThrows(IllegalArgumentException.class,
                () -> ebook.applyDiscount(-0.01));                  // just below the lower boundary
    }

    @Test
    void shouldRejectDiscountWhenRateIsAboveTwentyPercent() {
        DigitalProduct ebook = newEbook();

        assertThrows(IllegalArgumentException.class,
                () -> ebook.applyDiscount(0.21));                   // just above the upper boundary
    }

    @Test
    void shouldKeepPriceUnchangedWhenDiscountIsRejected() {
        DigitalProduct ebook = newEbook();

        assertThrows(IllegalArgumentException.class,
                () -> ebook.applyDiscount(0.21));

        assertEquals(9.99, ebook.getDiscountedPrice(), 0.001);
        assertEquals(9.99, ebook.getPrice(), 0.001);
    }
}
