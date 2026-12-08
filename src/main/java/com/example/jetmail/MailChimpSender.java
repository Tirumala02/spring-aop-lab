package com.example.jetmail;

import org.springframework.stereotype.Component;

/**
 * The TARGET business method. Look how clean it is:
 * no logging, no validation, no timing code. The aspect adds those from outside.
 */
@Component
public class MailChimpSender implements MailSender {

    @Override
    public boolean sendMail(String to, String subject, String mailBody) {
        System.out.println("  [business] Mail sent using MailChimp to " + to);
        return true;
    }
}
