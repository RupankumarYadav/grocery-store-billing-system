package com.grocery.exception;

/** Custom checked exception thrown when the shop does not have enough stock. */
public class InsufficientStockException extends Exception {
    public InsufficientStockException(String productName, int available, int asked) {
        super("Only " + available + " unit(s) of '" + productName
              + "' in stock, but " + asked + " requested.");
    }
}
