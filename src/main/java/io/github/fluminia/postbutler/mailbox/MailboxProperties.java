package io.github.fluminia.postbutler.mailbox;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "postbutler.mailbox")
public record MailboxProperties(String host, int port, String username, String password) {

    public MailboxProperties {
        requireText(host, "host");
        requireText(username, "username");
        requireText(password, "password");
    }

    private static void requireText(String value, String name) {
        if (value == null || value.isBlank()) {
            throw new IllegalStateException("Missing mailbox setting postbutler.mailbox." + name
                    + " (environment variable POSTBUTLER_MAILBOX_" + name.toUpperCase() + ")");
        }
    }

    @Override
    public String toString() {
        return "MailboxProperties[host=" + host + ", port=" + port
                + ", username=" + username + ", password=***]";
    }
}