package com.example.jetmail.order;

import com.example.jetmail.TrackTime;
import org.springframework.stereotype.Service;

/**
 * A second TARGET class, used to show every pointcut type.
 * Again: only business code here. All logging comes from PointcutTypesAspect.
 */
@Service
public class OrderService {

    public String placeOrder(String item, int qty) {
        System.out.println("  [business] Order placed: " + qty + " x " + item);
        return "ORDER-" + item.toUpperCase() + "-" + qty;
    }

    public void cancelOrder(int id) {
        if (id <= 0) {
            // This exception is thrown INSIDE the business method -> @AfterThrowing runs.
            throw new IllegalArgumentException("Order id must be positive: " + id);
        }
        System.out.println("  [business] Order cancelled: " + id);
    }

    @TrackTime("monthly report")
    public String generateReport() {
        System.out.println("  [business] Generating report...");
        try {
            Thread.sleep(200);   // pretend this is slow work
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        return "REPORT READY";
    }
}
