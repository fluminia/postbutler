package io.github.fluminia.postbutler.mailbox;

import jakarta.mail.*;
import jakarta.mail.search.FromStringTerm;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;

@Service
public class MailboxReader {
    private final MailboxProperties properties;

    public MailboxReader(MailboxProperties properties) {
        this.properties = properties;
    }

    public List<AlertMail> readAlertMails(String from) throws MessagingException, IOException {
        Properties mailProperties = new Properties();

        mailProperties.put("mail.imaps.ssl.checkserveridentity", "true");

        Session session = Session.getInstance(mailProperties);

        try (Store store = session.getStore("imaps")) {
            store.connect(properties.host(), properties.port(), properties.username(), properties.password());
            try (Folder inbox = store.getFolder("INBOX")) {
                inbox.open(Folder.READ_ONLY);
                List<AlertMail> alertMails = new ArrayList<>();
                FromStringTerm searchTerm = new FromStringTerm(from);

                for (Message message : inbox.search(searchTerm)) {
                    String subject = message.getSubject();
                    Instant receivedDate = message.getReceivedDate().toInstant();
                    String html = extractHtml(message);

                    alertMails.add(new AlertMail(subject, receivedDate, html));
                }
                return alertMails;
            }
        }
    }

    private String extractHtml(Message message) throws MessagingException, IOException {
        if (message.getContent() instanceof Multipart multipart) {
            int count = multipart.getCount();
            for (int i = 0; i < count; i++) {
                BodyPart bodyPart = multipart.getBodyPart(i);
                if (bodyPart.isMimeType("text/html") && bodyPart.getContent() instanceof String html) {
                    return html;
                }
            }
        }
        return null;
    }
}
