package com.example.jetmail;

import com.example.jetmail.order.OrderService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping
    public String place(@RequestParam String item, @RequestParam int qty) {
        return orderService.placeOrder(item, qty);
    }

    @DeleteMapping("/{id}")
    public String cancel(@PathVariable int id) {
        orderService.cancelOrder(id);
        return "CANCELLED " + id;
    }

    @GetMapping("/report")
    public String report() {
        return orderService.generateReport();
    }
}
