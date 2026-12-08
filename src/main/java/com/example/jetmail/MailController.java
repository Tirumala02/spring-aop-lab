package com.example.jetmail;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/mailer")
public class MailController {

    private final MailSender sender;

    public MailController(MailSender sender) {
        this.sender = sender;
    }

    @PostMapping("/send")
    public String send(
            @RequestParam String to,
            @RequestParam String subject,
            @RequestParam String mailBody) {

        sender.sendMail(to, subject, mailBody);
        return "SUCCESS " + to;
    }
}
