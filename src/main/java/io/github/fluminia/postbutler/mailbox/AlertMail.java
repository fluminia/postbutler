package io.github.fluminia.postbutler.mailbox;

import java.time.Instant;

public record AlertMail(String subject, Instant receivedDate, String html) {
}
