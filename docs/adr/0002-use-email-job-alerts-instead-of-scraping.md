# 2. Use email job alerts instead of scraping

**English** | [Deutsch](0002-use-email-job-alerts-instead-of-scraping.de.md)

- **Status:** Accepted
- **Date:** 2026-12-14

## Context

Job postings on platforms such as LinkedIn and XING need to be collected for evaluation. Three options were considered:

- **Authenticated scraping** (automated access through a user account) violates the platforms' terms of service, puts the account at risk and requires handing credentials to an automated system.
- **Unauthenticated scraping** (e.g. an AI agent with web search) is limited by login walls, rate limiting and bot detection, and in practice yields less relevant results than the platforms' own search.
- **Saved searches (job alerts)** use the platform's own matching on its complete data set and deliver the results by email.

## Decision

Postbutler uses job alert emails as its only data source. It retrieves them via IMAP from a mailbox and extracts the job postings from the HTML content. Scraping is not used.

## Consequences

- No conflict with the platforms' terms of service and no platform credentials in the system.
- The quality of the input depends on well-configured saved searches.
- Email HTML is not a stable interface: a parser is needed per source, and it must be adapted when a platform changes its email layout. Tests with anonymized sample emails detect such changes early.
