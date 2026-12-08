package com.example.jetmail.product.admin;

import com.example.jetmail.product.Audited;
import org.springframework.stereotype.Service;

/**
 * Lives in a SUB-package (product.admin) and is marked @Audited.
 * Shows the difference between  within(product.*)  and  within(product..*).
 */
@Service
@Audited
public class ProductAdminService {

    public void resetAll() {
        System.out.println("  [business] resetAll()");
    }
}
