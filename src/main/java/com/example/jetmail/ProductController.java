package com.example.jetmail;

import com.example.jetmail.product.ProductNotFoundException;
import com.example.jetmail.product.ProductService;
import com.example.jetmail.product.admin.ProductAdminService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** One endpoint per ProductService method, so each can be called from Postman. */
@RestController
@RequestMapping("/products")
public class ProductController {

    private final ProductService productService;
    private final ProductAdminService adminService;

    public ProductController(ProductService productService, ProductAdminService adminService) {
        this.productService = productService;
        this.adminService = adminService;
    }

    @GetMapping("/name")
    public String name() {
        return productService.getName();
    }

    @GetMapping("/{code}/stock")
    public int stock(@PathVariable String code) {
        return productService.countStock(code);
    }

    @PutMapping("/{code}/price")
    public String price(@PathVariable String code, @RequestParam double price) {
        productService.updatePrice(code, price);
        return "PRICE UPDATED " + code;
    }

    @GetMapping
    public List<String> all() {
        return productService.listAll();
    }

    @DeleteMapping("/{code}")
    public String delete(@PathVariable String code) throws ProductNotFoundException {
        productService.deleteProduct(code);
        return "DELETED " + code;
    }

    @PostMapping("/admin/reset")
    public String reset() {
        adminService.resetAll();
        return "RESET DONE";
    }

    @GetMapping("/refresh")
    public String refresh() {
        return productService.refresh();
    }
}
