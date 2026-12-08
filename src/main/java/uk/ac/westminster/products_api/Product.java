package uk.ac.westminster.products_api;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;

// Tells Jackson which subclass to build from POST JSON by looking at the fields:
// "downloadUrl" -> DigitalProduct, "weightKg" -> PhysicalProduct, "items" -> BundleProduct.
// Tutorial 5: defaultImpl = Product.class was removed, because Product is now abstract and cannot be built.
@JsonTypeInfo(use = JsonTypeInfo.Id.DEDUCTION)
@JsonSubTypes({
        @JsonSubTypes.Type(DigitalProduct.class),
        @JsonSubTypes.Type(PhysicalProduct.class),
        @JsonSubTypes.Type(BundleProduct.class)
})
// Tutorial 5: abstract, so nobody can create a meaningless "plain product" with new Product(...).
// Constructors stay, because the subclasses still call them through super(...).
public abstract class Product {

    private Long id;
    private String name;
    private double price;

    public Product() {}

    public Product(Long id, String name, double price) {
        this.id = id;
        this.name = name;
        this.price = price;
    }

    // No body. Product cannot answer this question,
    // so every concrete subclass MUST answer it.
    public abstract String getSummary();

    public Long getId() { return id; }

    public String getName() { return name; }

    public double getPrice() { return price; }

    public void setId(Long id) { this.id = id; }

    public void setName(String name) { this.name = name; }

    // Tutorial 8: the price rule from Lecture 2, found missing by DigitalProductTest.shouldRejectNegativePrice
    public void setPrice(double price) {
        if (price < 0) {
            throw new IllegalArgumentException("Price cannot be negative");
        }
        this.price = price;
    }
}
