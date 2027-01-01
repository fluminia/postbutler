package io.github.fluminia.postbutler.parser;

import java.util.List;

public record JobPosting(
        Source source,
        String title,
        String link,
        List<String> details) {
}
