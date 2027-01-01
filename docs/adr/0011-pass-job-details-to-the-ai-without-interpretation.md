# 11. Pass job details to the AI without interpretation

**English** | [Deutsch](0011-pass-job-details-to-the-ai-without-interpretation.de.md)

- **Status:** Accepted
- **Date:** 2027-01-01

## Context

The first XING parser assigned each job to fixed fields: company, location, label, employment type and salary. It identified them by the CSS classes and the position of elements in the email HTML. This turned out to be fragile, because email HTML is not a stable interface ([ADR 0002](0002-use-email-job-alerts-instead-of-scraping.md)):

- Company and location are not labeled in the HTML; they can only be told apart by their position. If a line is missing or added, values end up in the wrong field without any error.
- An additional pill, for example for remote work, could overwrite the employment type or be taken for a salary.
- The parser discarded information that is useful for the assessment, for example the preferred field of activity.

Such silent errors are worse than a failure, because nobody notices them. The AI agent, on the other hand, can interpret unlabeled text reliably: it recognizes a town or a salary range without being told which is which.

Two options were considered:

- **A schema per source** that defines required and optional fields and their order, and rejects job blocks that do not match. This is precise, but every layout change requires adjustments, and a swap between unlabeled lines such as company and location still cannot be detected.
- **Extracting only what Postbutler needs itself** and passing everything else on without interpretation.

## Decision

- For each job, Postbutler extracts only the source, the title and the link. Title and link both come from the job's title link: its text is the title, its target is the link.
- All other texts of the job block are passed on as a list of unlabeled details, in the order in which they appear in the email. Only the content of the title link is left out, because the title has already been extracted. Texts in other links are kept, because they can carry information, for example that a quick application is possible.
- A job block without a title link does not match the expected structure. It is skipped and reported.
- Interpreting the details is left to the AI. Where the job pool needs structured fields such as company or location, the AI returns them with its operations ([ADR 0006](0006-change-the-job-pool-only-through-ai-confirmed-operations.md)), and Postbutler validates them like any other AI output ([ADR 0008](0008-treat-ai-output-as-untrusted-data.md)).
- The handling of links follows [ADR 0010](0010-keep-personalized-job-links-away-from-the-ai.md).

## Consequences

- Changes to secondary layout elements no longer lead to wrong or lost values. The parser relies on only two features of the layout: the class of the job blocks and the title link.
- The AI receives all information the email contains about a job.
- The export is less self-explanatory for humans, because the meaning of each detail is not stated.
- Filtering or sorting by company or location within Postbutler is only possible once the AI has returned structured fields.
- A layout change that removes the title link would make all jobs of an email disappear. To notice this, skipped blocks are reported, and the number of jobs found is compared with the number stated in the subject line.
