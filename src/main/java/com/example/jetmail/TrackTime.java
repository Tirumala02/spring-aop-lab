package com.example.jetmail;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Our OWN annotation. Put @TrackTime on any method and the aspect will time it.
 * Used by the @annotation(..) pointcut in PointcutTypesAspect.
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)   // must be RUNTIME so Spring can see it while the app runs
public @interface TrackTime {
    String value() default "";
}
