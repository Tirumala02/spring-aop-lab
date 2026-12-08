package com.example.jetmail;

import com.example.jetmail.product.ProductNotFoundException;
import com.example.jetmail.product.ProductService;
import com.example.jetmail.product.admin.ProductAdminService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;

import java.util.Arrays;
import java.util.Set;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** For every method: EXACTLY which M-pointcuts must match (and therefore which must not). */
@SpringBootTest
@ExtendWith(OutputCaptureExtension.class)
class MorePointcutsTest {

    @Autowired ProductService products;
    @Autowired ProductAdminService admin;
    @Autowired MailSender mailSender;

    private static final Pattern TAG = Pattern.compile("\\[(M\\d+) ");

    /** Runs the call and returns the M-tags printed during it. */
    private Set<String> tags(CapturedOutput out, Runnable call) {
        int from = out.getOut().length();
        call.run();
        Set<String> found = new TreeSet<>();
        Matcher m = TAG.matcher(out.getOut().substring(from));
        while (m.find()) found.add(m.group(1));
        return found;
    }

    private static Set<String> set(String... t) { return new TreeSet<>(Arrays.asList(t)); }

    @Test
    void eachMethodMatchesExactlyTheRightPointcuts(CapturedOutput out) {
        assertThat(tags(out, products::getName))
                .isEqualTo(set("M1", "M6", "M8", "M9", "M10", "M13"));
        assertThat(tags(out, () -> products.countStock("P1")))
                .isEqualTo(set("M2", "M3", "M8", "M9", "M10", "M13", "M16"));
        assertThat(tags(out, () -> products.updatePrice("P1", 99.5)))
                .isEqualTo(set("M3", "M4", "M8", "M9", "M10", "M13", "M15", "M16"));
        assertThat(tags(out, products::listAll))
                .isEqualTo(set("M1", "M5", "M8", "M9", "M10", "M13"));
        assertThat(tags(out, () -> { try { products.deleteProduct("P1"); } catch (ProductNotFoundException e) { throw new RuntimeException(e); } }))
                .isEqualTo(set("M2", "M3", "M4", "M7", "M8", "M9", "M10", "M13", "M16"));
        assertThat(tags(out, admin::resetAll))
                .isEqualTo(set("M4", "M9", "M12", "M14"));
        assertThat(tags(out, () -> mailSender.sendMail("ravi@example.com", "Hi", "Hello")))
                .isEqualTo(set("M11"));
    }

    @Test
    void innerCallIsNotIntercepted(CapturedOutput out) {
        // refresh() is advised, but its internal getName() call skips the proxy -> no M6.
        assertThat(tags(out, products::refresh)).contains("M1").doesNotContain("M6");
        assertThat(out.getOut()).contains("[business] getName()");
    }

    @Test
    void afterThrowingOnlyForThatExceptionType(CapturedOutput out) {
        assertThatThrownBy(() -> products.deleteProduct("X")).isInstanceOf(ProductNotFoundException.class);
        assertThat(out.getOut()).contains("[AfterThrowing ProductNotFoundException] Product not found: X");
    }
}
