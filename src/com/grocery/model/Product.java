package com.grocery.model;

/**
 * Model class for a product sold in the grocery store.
 * Demonstrates Encapsulation: all fields are private and
 * are accessed only through getters and setters.
 */
public class Product {
    private int productId;
    private String name;
    private String category;
    private double price;
    private double gstRate;
    private int stockQty;
    private String unit;

    public Product() { }

    public Product(int productId, String name, String category,
                   double price, double gstRate, int stockQty, String unit) {
        this.productId = productId;
        this.name = name;
        this.category = category;
        this.price = price;
        this.gstRate = gstRate;
        this.stockQty = stockQty;
        this.unit = unit;
    }

    public int getProductId()            { return productId; }
    public void setProductId(int id)     { this.productId = id; }
    public String getName()              { return name; }
    public void setName(String name)     { this.name = name; }
    public String getCategory()          { return category; }
    public void setCategory(String c)    { this.category = c; }
    public double getPrice()             { return price; }
    public void setPrice(double price)   { this.price = price; }
    public double getGstRate()           { return gstRate; }
    public void setGstRate(double g)     { this.gstRate = g; }
    public int getStockQty()             { return stockQty; }
    public void setStockQty(int q)       { this.stockQty = q; }
    public String getUnit()              { return unit; }
    public void setUnit(String unit)     { this.unit = unit; }

    public boolean isLowStock() { return stockQty < 10; }

    @Override
    public String toString() {                 // used by the product combo box
        return productId + " - " + name;
    }
}
