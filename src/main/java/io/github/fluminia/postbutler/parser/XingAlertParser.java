package io.github.fluminia.postbutler.parser;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;

import java.util.ArrayList;
import java.util.List;

public class XingAlertParser {
    List<JobPosting> parse(String html) {

        List<JobPosting> jobs = new ArrayList<>();

        Document document = Jsoup.parse(html);
        Elements blocks = document.select("table.mobileRightColumn");

        for (Element block : blocks) {
            Element titleLink = block.selectFirst("a.DarkmodePetrolLink");
            if (titleLink == null) {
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
