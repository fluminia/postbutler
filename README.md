# Postbutler

**English** | [Deutsch](README.de.md)

> Fetches notification emails, turns their content into structured data and keeps the results up to date in a database – on demand, and without giving an AI access to the mailbox.

**Status:** 🚧 Work in progress – v0.1 in development (see [Roadmap](#roadmap))

---

## Motivation

There are two obvious ways to analyze job postings on platforms such as LinkedIn or XING automatically – both with significant drawbacks:

- **Authenticated scraping**, i.e. automated access through a user account, violates the platforms' terms of service, puts the account at risk and requires handing credentials to an automated system. This approach is therefore deliberately ruled out.
- **Unauthenticated scraping**, for example by an AI agent with web search, yields only limited results: login walls, rate limiting and bot detection restrict access, and in practice the results do not match the relevance of the platform's own search.

The most accurate results come from saved searches (job alerts). They use the platform's matching on its complete data set and are delivered regularly by email. Email is therefore the intended output channel – but it is unstructured (HTML) and offers no interface.

The emails alone are not sufficient for the actual evaluation. For each job they contain only basic details such as title, company and location; key information such as requirements, working model or application deadlines is only available on the respective detail page. The same jobs appear repeatedly across platforms and deliveries, so duplicates are hard to spot reliably by hand. The emails do not provide a consolidated overview of all open positions with the most important information at a glance.

The evaluation is therefore done by an AI agent: it opens the detail pages, detects duplicates and changed requirements, assesses each job and prioritizes it. So far, however, handing the data to the agent requires manual copying and causes media breaks.

Postbutler closes this gap as a local ingestion layer between the mailbox and the AI: it fetches the alert emails, extracts the jobs into a structured format and applies the AI's feedback to a database in a controlled way. The AI only ever receives prepared data – **never access to the mailbox or to credentials**.

Like a butler, Postbutler opens the mail, sorts it and presents it neatly prepared. The AI does the assessment; the decision stays with the human (human in the loop).

## How it works

```mermaid
flowchart LR
    A[Dedicated mailbox<br/>IMAP] -->|On demand: fetch mails| B[Postbutler]
    E[(PostgreSQL<br/>job pool)] -->|current pool| B
    B -->|JSON export:<br/>new hits + pool| C[AI agent<br/>manual upload]
    C -->|Assessment and<br/>prioritization in chat| H[Human]
    C -->|JSON with pool changes<br/>CREATE / UPDATE / EXPIRE| D[Import folder]
    D -->|On demand: import| B
    B -->|apply changes| E
    E --> F[Job overview<br/>with links to postings]
```

1. **Fetch:** Postbutler reads the alert emails from a dedicated mailbox via IMAP and extracts the jobs they contain: the source, title and link of each job, plus its remaining details as unlabeled texts.
2. **Export:** Postbutler creates a JSON file containing the new hits from the emails and the current job pool from the database, each with a unique ID. Links are only included if they contain no personal identifiers. The file is handed to the AI agent manually.
3. **Assess:** The AI agent looks up the postings (via their link or, if the link is personalized, by searching for the public posting), matches new hits against the pool, detects duplicates, changed requirements and expired jobs, and assesses and prioritizes each job – for example with notes on working hours, remote work policy, salary structure, open questions to clarify before applying, or urgency. **The human sees the assessments and prioritization directly in the chat; they are deliberately not stored.**
4. **Import:** The AI agent also returns a JSON file with the changes to the job pool: new jobs with structured fields such as company and location (CREATE), changed requirements with a change note (UPDATE) and expired jobs (EXPIRE). Postbutler validates the file, shows a preview and, after confirmation, applies the changes to the database in a single transaction.
5. **Use:** An overview shows all current jobs with a link to the posting at any time. In the next run, the AI agent receives the pool again and can look up and recheck every job again.

## Architecture and security principles

- **Human in the loop:** Fetching, export and import are deliberately triggered manually only; there is no scheduled processing.
- **Data minimization:** The AI only receives the extracted details of each job – no complete emails. Links are only passed on if they can be stripped of all personal identifiers; personalized links, such as those in XING emails, stay with Postbutler.
- **Least privilege:** Postbutler works with a dedicated mailbox that contains only notification emails, and accesses it read-only.
- **Secret management:** Credentials are passed exclusively via environment variables; the repository is checked for accidentally committed credentials using secret scanning.
- **Untrusted input:** Responses from the AI are treated as data, not as commands. Import files are validated against a JSON schema; only defined operations are executed, transactionally (all or nothing). This also limits the impact of possible prompt injection via job posting texts.
- **Persistence:** Data is kept in a relational data model (PostgreSQL) with versioned schema migrations, integrity constraints and a change log per job.
- **Traceability:** Expired jobs are not deleted but flagged (soft delete); changes to requirements are recorded per job in a change log; every import is logged (audit log) and idempotent.
- **Separation of concerns:** Duplicate detection, assessment and prioritization remain with the AI agent, since the requirements of the same job can change over time. Postbutler is responsible for fetching the emails, extracting the jobs and maintaining the job pool; interpreting the details of each job is left to the AI. The database holds the current pool, not the AI's assessments. New hits from the emails only enter the pool after confirmation by the AI agent (CREATE), so the pool contains only verified jobs without duplicates.

The rationale for key decisions is recorded as Architecture Decision Records (ADRs) in `docs/adr/`.

## Tech stack (planned)

| Area | Technology |
|---|---|
| Backend | Java 21, Spring Boot 4 |
| Mail retrieval | Jakarta Mail (IMAP) |
| HTML processing | jsoup |
| Persistence | PostgreSQL, Spring Data JPA / Hibernate, Flyway |
| Testing | JUnit 5, GreenMail, Testcontainers |
| Frontend | Angular |
| Operations | Docker Compose |
| CI | GitHub Actions |
| Documentation | Markdown, arc42, ADRs, OpenAPI (springdoc) |

## Roadmap

Developed in one-week iterations. Each milestone is tagged as a release.

- [ ] **v0.1 – MVP: read mails and export:** IMAP retrieval, parser for one source, simple JSON export of new hits (without database), tests with GreenMail and anonymized sample emails
- [ ] **v0.2 – Persist:** PostgreSQL via Docker Compose, Flyway migrations, JPA, CI with GitHub Actions
- [ ] **v0.3 – Exchange with the AI:** JSON export including the job pool, import with schema validation, preview, transaction and import log
- [ ] **v0.4 – Overview:** Angular UI listing all current jobs with links to the postings

**Outlook:** additional sources (e.g. saved searches on Kleinanzeigen, inquiries on mobile.de), integration with AI agents via the Model Context Protocol (MCP), demo instance in the cloud.

## Documentation

- Architecture based on [arc42](https://arc42.org): `docs/architecture/` *(coming soon)*
- Architecture decisions: [`docs/adr/`](docs/adr/)

## Configuration

Postbutler reads the mailbox settings exclusively from environment variables, never from files in the repository (see [ADR 0003](docs/adr/0003-isolate-the-ai-from-the-mailbox.md)). [`.env.example`](.env.example) lists all variables.

| Variable | Description | Default |
|---|---|---|
| `POSTBUTLER_MAILBOX_HOST` | IMAP server of the dedicated mailbox | – |
| `POSTBUTLER_MAILBOX_PORT` | IMAP port (IMAPS) | 993 |
| `POSTBUTLER_MAILBOX_USERNAME` | Login name of the mailbox | – |
| `POSTBUTLER_MAILBOX_PASSWORD` | Password of the mailbox | – |

If a required value is missing, the application stops at startup with a message naming the missing variable.

## Getting started

Coming with release v0.1.

## License

See [LICENSE](LICENSE).

## Author

Dagmar Hengesbach – software developer with many years of experience building database-driven business applications, both on-premises and as SaaS. Current focus: Java, Spring Boot and PostgreSQL.
