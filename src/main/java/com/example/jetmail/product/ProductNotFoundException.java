package com.example.jetmail.product;

/** A checked exception. Used by the "throws" pattern in execution(..) (M7). */
public class ProductNotFoundException extends Exception {
    public ProductNotFoundException(String code) {
        super("Product not found: " + code);
    }
}
