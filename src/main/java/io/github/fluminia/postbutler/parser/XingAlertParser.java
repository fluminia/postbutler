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
            String title = titleLink.text();
            String link = titleLink.attr("href");

            Elements textCells = block.select("td.DarkmodeWhiteText");
            String company = textCells.get(1).text();
            String location = textCells.get(2).text();

            String badge = block.select("td.DarkmodeTppPillStyle, td.DarkmodeDefaultPillStyle").text();

            Elements greyPills = block.select("span.DarkmodeGreyPill");
            String salary = "";
            String employmentType = "";

            for (Element pill : greyPills) {
                String text = pill.text();
                if (text.matches(".*\\d.*")) {
                    salary = text;
                } else {
                    employmentType = text;
                }
            }
            jobs.add(new JobPosting(Source.XING,title, company, location, badge, employmentType, salary, link));
        }
        return jobs;
    }
}
