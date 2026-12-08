package com.example.jetmail;

import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.*;
import org.springframework.stereotype.Component;

import java.util.Arrays;

/**
 * ASPECT = a class that holds cross-cutting code (logging, validation, timing).
 *
 * POINTCUT  = WHICH methods?  -> every sendMail(..) inside com.example.jetmail and its sub-packages
 * ADVICE    = WHAT and WHEN?  -> @Before, @Around, @AfterReturning, @AfterThrowing, @After
 * JOIN POINT = one actual execution of sendMail(..) at runtime
 */
@Aspect
@Component
public class MailAspect {

    /** One reusable pointcut. Read it as: any return type (*), any class in com.example.jetmail..,
     *  method named sendMail, any arguments (..). */
    @Pointcut("execution(* com.example.jetmail..*.sendMail(..))")
    public void sendMailMethods() {}

    /** @Before: runs BEFORE the method. Used here for logging + validation. */
    @Before("sendMailMethods()")
    public void validateAndLog(JoinPoint joinPoint) {

        Object[] args = joinPoint.getArgs();

        System.out.println("[@Before] Intercepted " + joinPoint.getSignature().getName());
        System.out.println("[@Before] Arguments: " + Arrays.toString(args));

        if (args.length > 0) {
            String email = String.valueOf(args[0]);
            if (!email.contains("@")) {
                // Throwing here STOPS the call: the business method never runs.
                throw new IllegalArgumentException("Invalid email: " + email);
            }
        }
    }

    /** @Around: WRAPS the whole execution. pjp.proceed() is the call to the real method. */
    @Around("sendMailMethods()")
    public Object measureExecutionTime(ProceedingJoinPoint pjp) throws Throwable {

        long start = System.currentTimeMillis();
        Object result = pjp.proceed();          // <-- the real sendMail(..) runs here
        long end = System.currentTimeMillis();

        System.out.println("[@Around] " + pjp.getSignature().getName()
                + " executed in " + (end - start) + " ms");

        return result;
    }

    /** @AfterReturning: only when the method finished successfully. */
    @AfterReturning(pointcut = "sendMailMethods()", returning = "result")
    public void recordSuccess(JoinPoint joinPoint, Object result) {
        System.out.println("[@AfterReturning] Success, returned: " + result);
    }

    /** @AfterThrowing: only when an exception was thrown. */
    @AfterThrowing(pointcut = "sendMailMethods()", throwing = "ex")
    public void trackError(JoinPoint joinPoint, Exception ex) {
        System.out.println("[@AfterThrowing] Failed: " + ex.getMessage());
    }

    /** @After: ALWAYS runs at the end (success or failure), like a finally block. */
    @After("sendMailMethods()")
    public void audit(JoinPoint joinPoint) {
        System.out.println("[@After] Audit: " + joinPoint.getSignature().getName() + " finished");
    }
}
