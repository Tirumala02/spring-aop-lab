# LAB 02: Spring AOP: Logging, Validation and Timing

**Goal:** keep cross-cutting concerns (logging, validation, timing, auditing) **outside** the business method.

## Files
| File | Role |
|---|---|
| `MailChimpSender.java` | The **target**: only business code, nothing else |
| `MailAspect.java` | The **aspect**: one pointcut + five advice types |
| `MailController.java` | `POST /mailer/send` |
| `ApiErrorHandler.java` | Turns the validation error into a clean **400 Bad Request** |
| `PointcutTypesAspect.java` | **Every pointcut type**, one simple example each (P1–P13) |
| `order/OrderService.java` | Second target: `placeOrder`, `cancelOrder`, `generateReport` |
| `OrderController.java` | `POST /orders`, `DELETE /orders/{id}`, `GET /orders/report` |
| `TrackTime.java` | Our own annotation, used by `@annotation(..)` |
| `MorePointcutsAspect.java` | **16 more pointcuts** (M1–M16): one rule each |
| `product/ProductService.java` | Methods with different shapes (args, return type, throws) |
| `product/admin/ProductAdminService.java` | Sub-package class marked `@Audited` |
| `ProductController.java` | One `/products` endpoint per method |
| `pom.xml` | adds `spring-boot-starter-aspectj` (needed for `@Aspect`) |

## Vocabulary (see the comments in `MailAspect.java`)
| Term | In this lab |
|---|---|
| **Aspect** | `MailAspect` class |
| **Pointcut** | `execution(* com.example.jetmail..*.sendMail(..))`: *any return type, any class in `com.example.jetmail` or below, method `sendMail`, any arguments* |
| **Join point** | one real call of `sendMail(..)` |
| **Advice** | `@Before`, `@Around`, `@AfterReturning`, `@AfterThrowing`, `@After` |
| **Weaving** | Spring wraps the bean in a proxy that runs the advice |

## Test 1: valid email
`POST http://localhost:8080/mailer/send?to=ravi@example.com&subject=Hi&mailBody=Hello` → `SUCCESS ravi@example.com`
```
[@Before] Intercepted sendMail
[@Before] Arguments: [ravi@example.com, Hi, Hello]
  [business] Mail sent using MailChimp to ravi@example.com
[@AfterReturning] Success, returned: true
[@After] Audit: sendMail finished
[@Around] sendMail executed in 1 ms
```

## Test 2: invalid email
`POST http://localhost:8080/mailer/send?to=ravi-example.com&subject=Hi&mailBody=Hello` → **400** `Invalid email: ravi-example.com`
```
[@Before] Intercepted sendMail
[@Before] Arguments: [ravi-example.com, Hi, Hello]
```
The business method **never ran**: `@Before` stopped the call. `@AfterThrowing`/`@After` did not run either, because the exception happened in the advice *before* the target method started.

## Part 2: all pointcut types (`PointcutTypesAspect.java`)
A pointcut answers **"WHICH methods?"**. Each advice prints its tag, e.g. `[P4 within]`, so the console shows what matched.

| Tag | Pointcut | Matches |
|---|---|---|
| P1 | `execution(public String com.example.jetmail.order.OrderService.placeOrder(String, int))` | one exact method |
| P2 | `execution(* com.example.jetmail.order.*.*(..))` | any method of any class in the package |
| P3 | `execution(* ...OrderService.cancel*(..))` | methods whose name starts with `cancel` |
| P4 | `within(com.example.jetmail.order..*)` | every method in the package (and sub-packages) |
| P5 | `this(com.example.jetmail.order.OrderService)` | the **proxy** is an `OrderService` |
| P6 | `target(com.example.jetmail.MailSender)` | the **real object** implements `MailSender` |
| P7 | `args(String, int)` | methods taking exactly `(String, int)` |
| P8 | `args(item, qty)` | same, and the **values** are passed into the advice |
| P9 | `@annotation(trackTime)` | methods marked `@TrackTime` (used with `@Around` to time them) |
| P10 | `@within(org.springframework.stereotype.Service)` | all methods of `@Service` classes |
| P11 | `bean(*Sender)` | beans whose **name** ends in `Sender` (Spring-only) |
| P12 | `placeOrder() \|\| cancelOrder()` | **OR**: either named pointcut |
| P13 | `within(..order..*) && !@annotation(..TrackTime)` | **AND + NOT** |

Plus `@AfterReturning` (gets the return value), `@AfterThrowing` (gets the exception) and `@After` (always runs) on the order methods.

### Try it
| Request | Response | Watch the console for |
|---|---|---|
| `POST /orders?item=pen&qty=2` | `ORDER-PEN-2` | P1 P2 P4 P5 P7 P8 P10 P12 P13 + `[AfterReturning] new order id = ORDER-PEN-2` |
| `DELETE /orders/5` | `CANCELLED 5` | P2 P3 P4 P5 P10 P12 P13 + `[After (finally)]` |
| `DELETE /orders/0` | **400** `Order id must be positive: 0` | `[AfterThrowing] cancel failed ...` + `[After (finally)]` |
| `GET /orders/report` | `REPORT READY` | `[P9 @annotation] monthly report took 2xx ms` (no P13: it is excluded with `!`) |
| `POST /mailer/send?...` | `SUCCESS ...` | P6 `target` and P11 `bean(*Sender)` |

Run all checks: `./mvnw test` (`PointcutTypesTest` verifies each pointcut matches the right calls).

> Not shown: `@target` and `@args`. In Spring Boot they try to match every bean (even Spring's own), so use `@within` and `args` instead.

## Part 3: more pointcuts, one rule each (`MorePointcutsAspect.java`)

### Read an `execution(..)` pattern
```
execution( [modifier]  RETURN-TYPE  PACKAGE.CLASS.METHOD( ARGUMENTS )  [throws X] )
execution(  public     String       com.x.ProductService.getName()                )
```
| Symbol | Meaning | Example |
|---|---|---|
| `*` | any **one** thing | `*` return type, `get*` name, `(*)` exactly one argument |
| `..` | any **number** | `(..)` zero or more args; `product..*` package **and** sub-packages |
| `+` | the type **and all sub-types** | `MailSender+` = every class that implements `MailSender` |
| `()` | **no** arguments | `*.*()` |

### The 16 rules
| Tag | Pointcut | Rule it teaches |
|---|---|---|
| M1 | `execution(* ..ProductService.*())` | `()` = no arguments |
| M2 | `execution(* ..ProductService.*(*))` | `(*)` = exactly one argument |
| M3 | `execution(* ..ProductService.*(String, ..))` | first argument is a String, then anything |
| M4 | `execution(void com.example.jetmail.product..*.*(..))` | return type `void` |
| M5 | `execution(java.util.List ...)` | return type `List` (use the full name) |
| M6 | `execution(* ...get*(..))` | method name starts with `get` |
| M7 | `execution(* ...*(..) throws ...ProductNotFoundException)` | method **declares** `throws X` |
| M8 | `within(com.example.jetmail.product.*)` | **only** this package |
| M9 | `within(com.example.jetmail.product..*)` | this package **+ sub-packages** |
| M10 | `within(com.example.jetmail.product.ProductService)` | one exact class |
| M11 | `execution(* com.example.jetmail.MailSender+.*(..))` | all implementations of an interface |
| M12 | `@within(com.example.jetmail.product.Audited)` | class carries an annotation |
| M13 | `bean(productService)` | exact bean name |
| M14 | `within(..product..*) && !bean(productService)` | NOT a bean |
| M15 | `args(String, double)` | runtime argument types |
| M16 | `args(code, ..)` | read the first argument's **value** |

### Which method matches which pointcut (✅ = matches)
| Endpoint → method | M1 | M2 | M3 | M4 | M5 | M6 | M7 | M8 | M9 | M10 | M12 | M13 | M14 | M15 | M16 |
|---|---|---|---|---|---|---|---|---|---|---|---|---|---|---|---|
| `GET /products/name` → `getName()` | ✅ | | | | | ✅ | | ✅ | ✅ | ✅ | | ✅ | | | |
| `GET /products/P1/stock` → `countStock(String)` | | ✅ | ✅ | | | | | ✅ | ✅ | ✅ | | ✅ | | | ✅ |
| `PUT /products/P1/price?price=99.5` → `updatePrice(String,double)` | | | ✅ | ✅ | | | | ✅ | ✅ | ✅ | | ✅ | | ✅ | ✅ |
| `GET /products` → `listAll()` | ✅ | | | | ✅ | | | ✅ | ✅ | ✅ | | ✅ | | | |
| `DELETE /products/P1` → `deleteProduct(String)` | | ✅ | ✅ | ✅ | | | ✅ | ✅ | ✅ | ✅ | | ✅ | | | ✅ |
| `POST /products/admin/reset` → `resetAll()` (sub-package, `@Audited`) | | | | ✅ | | | | | ✅ | | ✅ | | ✅ | | |

M11 matches only `POST /mailer/send` (`MailChimpSender implements MailSender`).
`DELETE /products/X` → **404** and `[AfterThrowing ProductNotFoundException]` (advice that catches **one** exception type).
`MorePointcutsTest` checks this whole table automatically. (You will also see `[P10 @within(@Service)]` on product calls, because they are `@Service` classes too.)

### ⚠️ The #1 AOP trap: calls inside the same class
`GET /products/refresh` → `refresh()` calls `getName()` **internally**. The console shows `[business] getName()` but **no `[M6 name get*]`**.
Why: advice lives in the Spring **proxy**. An internal `this.getName()` call never goes through the proxy, so no advice runs.
Same reason: **private** methods and **final** methods are never advised.

## Things to notice
- `MailChimpSender.sendMail` has **zero** logging/timing/validation code.
- `@Around` must call `pjp.proceed()`, otherwise the real method never runs.
- Pointcut tip: `execution(* *.sendMail(..))` from older notes only matches classes in the default package. Always include the package, as in `com.example.jetmail..*`.

## Exercise
Add a second business method `sendBulk(..)` and change the pointcut to `send*` so both are intercepted.
