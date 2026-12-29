package io.github.fluminia.postbutler.mailbox;

import jakarta.mail.*;
import jakarta.mail.search.FromStringTerm;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Properties;

@Service
public class MailboxReader {
    private final MailboxProperties properties;

    public MailboxReader(MailboxProperties properties) {
        this.properties = properties;
    }

    public List<String> readSubjects(String from) throws MessagingException {
        Properties mailProperties = new Properties();


        mailProperties.put("mail.imaps.ssl.checkserveridentity", "true");

        Session session = Session.getInstance(mailProperties);

        try (Store store = session.getStore("imaps")) {
            store.connect(properties.host(), properties.port(), properties.username(), properties.password());
            try (Folder inbox = store.getFolder("INBOX")) {
                inbox.open(Folder.READ_ONLY);
                List<String> subjects = new ArrayList<>();
                FromStringTerm searchTerm = new FromStringTerm(from);
                for (Message message : inbox.search(searchTerm)) {
                    subjects.add(message.getSubject());
                }
                return subjects;
            }
        }
    }
}
