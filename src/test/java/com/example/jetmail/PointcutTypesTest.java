package com.example.jetmail;

import com.example.jetmail.order.OrderService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Checks that every pointcut matches exactly the calls it should. */
@SpringBootTest
@ExtendWith(OutputCaptureExtension.class)
class PointcutTypesTest {

    @Autowired OrderService orderService;
    @Autowired MailSender mailSender;

    @Test
    void placeOrder(CapturedOutput out) {
        assertThat(orderService.placeOrder("pen", 2)).isEqualTo("ORDER-PEN-2");
        assertThat(out.getOut()).contains(
                "[P1 execution exact]", "[P2 execution wildcard]", "[P4 within]", "[P5 this]",
                "[P7 args(String,int)]", "[P8 args binding] item=pen, qty=2", "[P10 @within(@Service)]",
                "[P12 place || cancel]", "[P13 within && !@annotation]",
                "[AfterReturning] new order id = ORDER-PEN-2");
        assertThat(out.getOut()).doesNotContain("[P3 execution cancel*]", "[P6 target]", "[P11 bean", "[P9");
    }

    @Test
    void cancelOrderFails(CapturedOutput out) {
        assertThatThrownBy(() -> orderService.cancelOrder(0)).isInstanceOf(IllegalArgumentException.class);
        assertThat(out.getOut()).contains("[P3 execution cancel*]", "[P12 place || cancel]",
                "[AfterThrowing] cancel failed: Order id must be positive: 0", "[After (finally)]");
        assertThat(out.getOut()).doesNotContain("[P1 ", "[P7 ", "[P8 ");
    }

    @Test
    void cancelOrderWorks(CapturedOutput out) {
        orderService.cancelOrder(5);
        assertThat(out.getOut()).contains("Order cancelled: 5", "[After (finally)]");
        assertThat(out.getOut()).doesNotContain("[AfterThrowing]");
    }

    @Test
    void report(CapturedOutput out) {
        assertThat(orderService.generateReport()).isEqualTo("REPORT READY");
        assertThat(out.getOut()).contains("[P9 @annotation] monthly report took", "[P4 within]");
        assertThat(out.getOut()).doesNotContain("[P13 ");
    }

    @Test
    void mailSender(CapturedOutput out) {
        assertThat(mailSender.sendMail("ravi@example.com", "Hi", "Hello")).isTrue();
        assertThat(out.getOut()).contains("[P6 target]", "[P11 bean(*Sender)]",
                "[@Before] Intercepted sendMail", "[@AfterReturning] Success");
        assertThat(out.getOut()).doesNotContain("[P4 within]", "[P10 ");
    }

    @Test
    void invalidEmailStoppedByBefore() {
        assertThatThrownBy(() -> mailSender.sendMail("ravi-example.com", "Hi", "Hello"))
                .isInstanceOf(IllegalArgumentException.class).hasMessageContaining("Invalid email");
    }
}
