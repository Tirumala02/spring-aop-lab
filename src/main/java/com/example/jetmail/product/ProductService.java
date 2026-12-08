package com.example.jetmail.product;

import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Target class for MorePointcutsAspect.
 * Every method has a DIFFERENT shape (arguments, return type, throws)
 * so each pointcut can pick a different set of methods.
 */
@Service
public class ProductService {

    // no arguments, returns String, name starts with "get"
    public String getName() {
        System.out.println("  [business] getName()");
        return "Pen";
    }

    // ONE argument (String), returns int
    public int countStock(String code) {
        System.out.println("  [business] countStock(" + code + ")");
        return 42;
    }

    // TWO arguments (String, double), returns void
    public void updatePrice(String code, double price) {
        System.out.println("  [business] updatePrice(" + code + ", " + price + ")");
    }

    // no arguments, returns a List
    public List<String> listAll() {
        System.out.println("  [business] listAll()");
        return List.of("Pen", "Book", "Bag");
    }

    // ONE argument, returns void, declares "throws ProductNotFoundException"
    public void deleteProduct(String code) throws ProductNotFoundException {
        if (code.equals("X")) {
            throw new ProductNotFoundException(code);
        }
        System.out.println("  [business] deleteProduct(" + code + ")");
    }

    // TRAP: calls getName() on "this", NOT through the Spring proxy.
    // So advice on getName() does NOT run for this inner call.
    public String refresh() {
        System.out.println("  [business] refresh() calls getName() internally");
        return "refreshed " + getName();
    }
}
