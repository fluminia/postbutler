package io.github.fluminia.postbutler.mailbox;

import jakarta.mail.MessagingException;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.util.List;

@RestController
public class MailboxController {
    private final MailboxReader reader;

    MailboxController(MailboxReader reader) {
        this.reader = reader;
    }

    @GetMapping("/mailbox/alert-mails")
    List<AlertMail> alertMails(@RequestParam String from) throws MessagingException, IOException {
        return reader.readAlertMails(from);
    }
}
