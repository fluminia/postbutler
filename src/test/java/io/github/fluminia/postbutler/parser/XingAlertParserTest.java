package io.github.fluminia.postbutler.parser;

import org.junit.jupiter.api.Test;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

public class XingAlertParserTest {

    private String loadHtml(String path) throws IOException {
        try (InputStream in = getClass().getResourceAsStream(path)) {
            if (in == null) {
                throw new FileNotFoundException("Test resource not found: " + path);
            }
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        }
    }

    @Test
    void parsesAllJobsOfXingAlert() throws IOException {
        String html = loadHtml("/xing/alert-1.html");
        List<JobPosting> jobs = new XingAlertParser().parse(html);
        assertThat(jobs).hasSize(7);
    }

    @Test
    void extractsAllFieldsOfFirstJob() throws IOException {
        JobPosting expected = new JobPosting(
                Source.XING,
                "Senior Software Engineer (m/w/d)",
                "https://www.xing.com/m/TOKEN",
                List.of("Dringend gesucht",
                        "GRIMME Landmaschinenfabrik SE & Co. KG",
                        "Damme",
                        "bevorzugtes Tätigkeitsfeld",
                        "Karriere-Stufe",
                        "Vollzeit",
                        "56.000 € - 74.000 €",
                        "Einfach bewerben"));

        String html = loadHtml("/xing/alert-1.html");
        List<JobPosting> jobs = new XingAlertParser().parse(html);
        JobPosting first = jobs.getFirst();
        assertThat(first).isEqualTo(expected);
    }

    @Test
    void skipsBlockWithoutTitleLink() {
        String html = """
                <table class="mobileRightColumn">
                  <tr><td>Kein Link</td></tr>
                </table>
                """;
        List<JobPosting> jobs = new XingAlertParser().parse(html);
        assertThat(jobs).isEmpty();
    }
}
