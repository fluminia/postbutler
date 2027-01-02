package io.github.fluminia.postbutler.parser;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;

public class XingAlertParser {
    private static final Logger log = LoggerFactory.getLogger(XingAlertParser.class);

    List<JobPosting> parse(String html) {

        List<JobPosting> jobs = new ArrayList<>();

        Document document = Jsoup.parse(html);
        Elements blocks = document.select("table.mobileRightColumn");

        for (Element block : blocks) {
            Element titleLink = block.selectFirst("a.DarkmodePetrolLink");
            if (titleLink == null) {
                log.warn("Skipped a job block without title link");
                continue;
            }
            String title = titleLink.text();
            String link = titleLink.attr("href");

            List<String> details = new ArrayList<>();

            for (Element element : block.select("*")) {
                String text = element.ownText();
                if (!text.isEmpty() && element.closest("a") != titleLink) {
                    details.add(text);
                }
            }

            jobs.add(new JobPosting(Source.XING, title, link, details));
        }
        return jobs;
    }
}
