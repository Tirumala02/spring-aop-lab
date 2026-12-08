package com.example.jetmail;

import com.example.jetmail.product.ProductNotFoundException;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.*;
import org.springframework.stereotype.Component;

/**
 * MORE POINTCUTS: one rule per pointcut, all on ProductService / ProductAdminService.
 *
 * How to read an execution(..) pattern:
 *
 *   execution( [modifier]  RETURN-TYPE   PACKAGE.CLASS.METHOD ( ARGUMENTS )  [throws X] )
 *   execution(  public     String        com.x.ProductService.getName  ()    )
 *
 *   *    = any ONE thing   (one return type, one name, one argument, one package level)
 *   ..   = any NUMBER      (in arguments: zero or more args; in packages: this package + all sub-packages)
 *   +    = this type AND all its sub-types (classes that implement / extend it)
 *
 * Call the /products endpoints and read the [M..] tags in the console.
 */
@Aspect
@Component
public class MorePointcutsAspect {

    // ================= A. ARGUMENT patterns =================

    /** M1  ()  = NO arguments.  Matches getName(), listAll(), refresh(). */
    @Before("execution(* com.example.jetmail.product.ProductService.*())")
    public void m1NoArgs(JoinPoint jp) { log("M1 no args ()", jp); }

    /** M2  (*)  = exactly ONE argument of any type.  Matches countStock(..), deleteProduct(..). */
    @Before("execution(* com.example.jetmail.product.ProductService.*(*))")
    public void m2OneArg(JoinPoint jp) { log("M2 one arg (*)", jp); }

    /** M3  (String, ..)  = FIRST argument is a String, then anything.
     *  Matches countStock, updatePrice, deleteProduct. */
    @Before("execution(* com.example.jetmail.product.ProductService.*(String, ..))")
    public void m3FirstArgString(JoinPoint jp) { log("M3 first arg (String, ..)", jp); }

    // ================= B. RETURN TYPE patterns =================

    /** M4  void  = methods that return nothing.  Matches updatePrice, deleteProduct, resetAll. */
    @Before("execution(void com.example.jetmail.product..*.*(..))")
    public void m4ReturnsVoid(JoinPoint jp) { log("M4 returns void", jp); }

    /** M5  java.util.List  = methods that return a List.  Matches listAll(). */
    @Before("execution(java.util.List com.example.jetmail.product..*.*(..))")
    public void m5ReturnsList(JoinPoint jp) { log("M5 returns List", jp); }

    // ================= C. METHOD NAME and THROWS =================

    /** M6  get*  = method name starts with "get".  Matches getName(). */
    @Before("execution(* com.example.jetmail.product..*.get*(..))")
    public void m6NameStartsWithGet(JoinPoint jp) { log("M6 name get*", jp); }

    /** M7  throws X  = methods that DECLARE "throws ProductNotFoundException".  Matches deleteProduct. */
    @Before("execution(* com.example.jetmail.product..*.*(..) throws com.example.jetmail.product.ProductNotFoundException)")
    public void m7DeclaresThrows(JoinPoint jp) { log("M7 throws ProductNotFoundException", jp); }

    // ================= D. PACKAGE and CLASS: .* versus ..* =================

    /** M8  product.*   = classes DIRECTLY in "product". NOT product.admin. */
    @Before("within(com.example.jetmail.product.*)")
    public void m8OnlyThisPackage(JoinPoint jp) { log("M8 within(product.*)", jp); }

    /** M9  product..*  = "product" AND every sub-package (product.admin too). */
    @Before("within(com.example.jetmail.product..*)")
    public void m9PackageAndSubPackages(JoinPoint jp) { log("M9 within(product..*)", jp); }

    /** M10  one exact class: only ProductService. */
    @Before("within(com.example.jetmail.product.ProductService)")
    public void m10OneClass(JoinPoint jp) { log("M10 within(ProductService)", jp); }

    // ================= E. INTERFACE + SUB-TYPES =================

    /** M11  MailSender+  = every class that IMPLEMENTS MailSender (MailChimpSender ...). */
    @Before("execution(* com.example.jetmail.MailSender+.*(..))")
    public void m11Subtypes(JoinPoint jp) { log("M11 MailSender+ (implementations)", jp); }

    // ================= F. CLASS ANNOTATION =================

    /** M12  @within(Audited) = every method of a class marked @Audited.  Matches resetAll(). */
    @Before("@within(com.example.jetmail.product.Audited)")
    public void m12ClassAnnotation(JoinPoint jp) { log("M12 @within(@Audited)", jp); }

    // ================= G. BEAN NAME =================

    /** M13  exact bean name "productService" (class name with a small first letter). */
    @Before("bean(productService)")
    public void m13ExactBean(JoinPoint jp) { log("M13 bean(productService)", jp); }

    /** M14  NOT a bean: everything in product..* EXCEPT the productService bean.  Matches resetAll(). */
    @Before("within(com.example.jetmail.product..*) && !bean(productService)")
    public void m14NotBean(JoinPoint jp) { log("M14 !bean(productService)", jp); }

    // ================= H. args(..) =================

    /** M15  args(String, double) = the actual arguments are a String and a double.  Matches updatePrice. */
    @Before("within(com.example.jetmail.product..*) && args(String, double)")
    public void m15ArgsTypes(JoinPoint jp) { log("M15 args(String, double)", jp); }

    /** M16  args(code, ..) = take the FIRST argument's value into the advice. */
    @Before("within(com.example.jetmail.product..*) && args(code, ..)")
    public void m16FirstArgValue(JoinPoint jp, String code) {
        System.out.println("[M16 args(code, ..)] " + jp.getSignature().getName() + " got code=" + code);
    }

    // ================= I. Catch ONE exception type =================

    /** Runs only when a ProductNotFoundException is thrown (other exceptions are ignored). */
    @AfterThrowing(pointcut = "within(com.example.jetmail.product..*)", throwing = "ex")
    public void productNotFound(ProductNotFoundException ex) {
        System.out.println("[AfterThrowing ProductNotFoundException] " + ex.getMessage());
    }

    private void log(String tag, JoinPoint jp) {
        System.out.println("[" + tag + "] " + jp.getSignature().toShortString());
    }
}
