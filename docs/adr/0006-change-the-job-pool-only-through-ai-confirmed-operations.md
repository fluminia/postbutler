# 6. Change the job pool only through AI-confirmed operations

**English** | [Deutsch](0006-change-the-job-pool-only-through-ai-confirmed-operations.de.md)

- **Status:** Accepted, amended by [ADR 0010](0010-keep-personalized-job-links-away-from-the-ai.md)
- **Date:** 2026-12-14

## Context

The same job often appears repeatedly across platforms and email deliveries. Detecting duplicates by comparing company and title in code is unreliable: the requirements of the same job can change over time, and similar-looking postings can be different jobs. The AI agent, which opens the detail pages anyway, can make this distinction more reliably.

## Decision

- Duplicate detection remains with the AI agent. Postbutler does not filter duplicates.
- New hits from the emails are not written to the database directly. They are exported together with the current job pool, each job with a unique ID and a link.
- The AI agent returns a file with explicit operations on the pool: `CREATE` (new job), `UPDATE` (changed requirements, with a change note) and `EXPIRE` (job no longer available).
- Only these operations change the job pool.

## Consequences

- The pool contains only verified jobs without duplicates.
- The AI must return stable IDs unchanged; the import rejects operations with unknown IDs.
- Until the AI's result has been imported, new hits exist only in the export file.
