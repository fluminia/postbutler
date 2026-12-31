package io.github.fluminia.postbutler.parser;

public record JobPosting(
        String title,
        String company,
        String location,
        String badge,
        String employmentType,
        String salary,
        String link) {
}
