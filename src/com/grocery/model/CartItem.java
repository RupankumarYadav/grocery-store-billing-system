package com.grocery.model;

/** One line of the customer's cart (product + quantity). */
public class CartItem {
    private final Product product;
    private int quantity;

    public CartItem(Product product, int quantity) {
        this.product = product;
        this.quantity = quantity;
    }

    public Product getProduct()        { return product; }
    public int getQuantity()           { return quantity; }
    public void addQuantity(int qty)   { this.quantity += qty; }

    /** Amount before tax = price x quantity */
    public double getAmount()   { return product.getPrice() * quantity; }

    /** GST on this line */
    public double getGstAmount() { return getAmount() * product.getGstRate() / 100.0; }

    /** Amount including GST */
    public double getTotal()    { return getAmount() + getGstAmount(); }
}
