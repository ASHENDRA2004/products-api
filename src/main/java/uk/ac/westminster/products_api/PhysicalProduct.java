package uk.ac.westminster.products_api;

// A PhysicalProduct IS-A Product because it has an id, name and price like every product, and can go anywhere a Product is expected.
// A ShoppingCart would fail this test: a cart is not a product, it HAS products, so it should hold a List<Product> field instead of extending Product.
public class PhysicalProduct extends Product implements Discountable {

    private double weightKg;
    private String dimensions;
    private double discountedPrice;

    public PhysicalProduct() {
    }

    public PhysicalProduct(Long id, String name, double price,
                           double weightKg, String dimensions) {
        super(id, name, price);
        this.weightKg = weightKg;
        this.dimensions = dimensions;
        this.discountedPrice = price;
    }

    // Task 9: the code still works without @Override, but you should always write it,
    // because if I make a typo or change the signature (getsummary, or add a parameter)
    // the compiler catches the mistake instead of silently using a different method.
    @Override
    public String getSummary() {
        return "Physical: " + getName()
                + " | Weight: " + weightKg + " kg";
    }

    @Override
    public void applyDiscount(double rate) {
        // Tutorial 8: same Discountable rule as DigitalProduct - 0 to 20% or an IllegalArgumentException.
        // (Before, a physical product silently capped anything above 20%; now a wrong rate is rejected.)
        if (rate < 0 || rate > 0.20) {
            throw new IllegalArgumentException("Discount must be between 0 and 20%");
        }
        this.discountedPrice = getPrice() * (1 - rate);
    }

    @Override
    public double getDiscountedPrice() {
        return discountedPrice;
    }

    public double getWeightKg() {
        return weightKg;
    }

    public String getDimensions() {
        return dimensions;
    }
}
