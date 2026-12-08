package com.example.jetmail;

public interface MailSender {
    boolean sendMail(String to, String subject, String mailBody);
}
