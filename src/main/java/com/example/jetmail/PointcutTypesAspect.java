package com.example.jetmail;

import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.*;
import org.springframework.stereotype.Component;

/**
 * ALL POINTCUT TYPES, one simple example each.
 *
 * A pointcut answers "WHICH methods?". Spring AOP supports these designators:
 *   execution  within  this  target  args  @annotation  @within  bean
 * and you can join them with  &&  ||  !
 *
 * Every advice prints a tag like [P3 within], so in the console you can see
 * exactly which pointcut matched which call.
 */
@Aspect
@Component
public class PointcutTypesAspect {

    // ---------- 1. execution: match by METHOD SIGNATURE ----------

    /** P1: exact signature: public, returns String, OrderService.placeOrder(String, int). */
    @Before("execution(public String com.example.jetmail.order.OrderService.placeOrder(String, int))")
    public void p1ExactSignature(JoinPoint jp) {
        log("P1 execution exact", jp);
    }

    /** P2: wildcards: any return type (*), any class (*), any method (*), any arguments (..). */
    @Before("execution(* com.example.jetmail.order.*.*(..))")
    public void p2AnyMethodInPackage(JoinPoint jp) {
        log("P2 execution wildcard", jp);
    }

    /** P3: name pattern: every method whose name starts with "cancel". */
    @Before("execution(* com.example.jetmail.order.OrderService.cancel*(..))")
    public void p3NamePattern(JoinPoint jp) {
        log("P3 execution cancel*", jp);
    }

    // ---------- 2. within: match by CLASS / PACKAGE ----------

    /** P4: every method of every class in the order package (and its sub-packages). */
    @Before("within(com.example.jetmail.order..*)")
    public void p4Within(JoinPoint jp) {
        log("P4 within", jp);
    }

    // ---------- 3. this / target: match by TYPE ----------

    /** P5: the PROXY object is an OrderService (Spring Boot makes class-based proxies). */
    @Before("this(com.example.jetmail.order.OrderService)")
    public void p5This(JoinPoint jp) {
        log("P5 this", jp);
    }

    /** P6: the REAL object behind the proxy implements MailSender. */
    @Before("target(com.example.jetmail.MailSender)")
    public void p6Target(JoinPoint jp) {
        log("P6 target", jp);
    }

    // ---------- 4. args: match by ARGUMENT TYPES (and read them) ----------

    /** P7: methods whose arguments are exactly (String, int). */
    @Before("within(com.example.jetmail.order..*) && args(String, int)")
    public void p7ArgsTypes(JoinPoint jp) {
        log("P7 args(String,int)", jp);
    }

    /** P8: same idea, but the argument VALUES are passed straight into this method. */
    @Before("within(com.example.jetmail.order..*) && args(item, qty)")
    public void p8ArgsBinding(JoinPoint jp, String item, int qty) {
        System.out.println("[P8 args binding] item=" + item + ", qty=" + qty);
    }

    // ---------- 5. annotations ----------

    /** P9: any method that has our @TrackTime annotation. @Around = we time it. */
    @Around("@annotation(trackTime)")
    public Object p9Annotation(ProceedingJoinPoint pjp, TrackTime trackTime) throws Throwable {
        long start = System.currentTimeMillis();
        Object result = pjp.proceed();
        long ms = System.currentTimeMillis() - start;
        System.out.println("[P9 @annotation] " + trackTime.value() + " took " + ms + " ms");
        return result;
    }

    /** P10: any method in a class annotated with @Service (only inside our app). */
    @Before("@within(org.springframework.stereotype.Service) && within(com.example.jetmail..*)")
    public void p10AtWithin(JoinPoint jp) {
        log("P10 @within(@Service)", jp);
    }

    // ---------- 6. bean: match by SPRING BEAN NAME (Spring only, not AspectJ) ----------

    /** P11: every bean whose name ends with "Sender", e.g. mailChimpSender. */
    @Before("bean(*Sender)")
    public void p11Bean(JoinPoint jp) {
        log("P11 bean(*Sender)", jp);
    }

    // ---------- 7. combining pointcuts: && || ! ----------

    @Pointcut("execution(* com.example.jetmail.order.OrderService.placeOrder(..))")
    public void placeOrder() {}

    @Pointcut("execution(* com.example.jetmail.order.OrderService.cancelOrder(..))")
    public void cancelOrder() {}

    /** P12: OR: place OR cancel. */
    @Before("placeOrder() || cancelOrder()")
    public void p12Or(JoinPoint jp) {
        log("P12 place || cancel", jp);
    }

    /** P13: AND + NOT: anything in the order package EXCEPT the @TrackTime methods. */
    @Before("within(com.example.jetmail.order..*) && !@annotation(com.example.jetmail.TrackTime)")
    public void p13AndNot(JoinPoint jp) {
        log("P13 within && !@annotation", jp);
    }

    // ---------- the other advice types on the order methods ----------

    /** Runs only when placeOrder returns normally; the return value is passed in. */
    @AfterReturning(pointcut = "placeOrder()", returning = "orderId")
    public void afterOrderPlaced(String orderId) {
        System.out.println("[AfterReturning] new order id = " + orderId);
    }

    /** Runs only when cancelOrder throws; the exception is passed in. */
    @AfterThrowing(pointcut = "cancelOrder()", throwing = "ex")
    public void afterCancelFailed(Exception ex) {
        System.out.println("[AfterThrowing] cancel failed: " + ex.getMessage());
    }

    /** Runs ALWAYS after cancelOrder, success or failure (like finally). */
    @After("cancelOrder()")
    public void afterCancel(JoinPoint jp) {
        log("After (finally)", jp);
    }

    private void log(String tag, JoinPoint jp) {
        System.out.println("[" + tag + "] " + jp.getSignature().toShortString());
    }
}
