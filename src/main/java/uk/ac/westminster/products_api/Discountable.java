package uk.ac.westminster.products_api;

// An interface says what a class CAN DO, not what it IS.
public interface Discountable {

    // A contract. No bodies, no fields, no constructor.
    // Any class that implements this promises to provide both.

    void applyDiscount(double rate);

    double getDiscountedPrice();
}
