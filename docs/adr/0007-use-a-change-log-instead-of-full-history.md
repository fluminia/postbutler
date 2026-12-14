# 7. Use a change log instead of full history

**English** | [Deutsch](0007-use-a-change-log-instead-of-full-history.de.md)

- **Status:** Accepted
- **Date:** 2026-12-14

## Context

When the requirements of a job change, the previous version could be kept in full, for example with tuple versioning or a bitemporal data model. Such models allow reconstructing any earlier state, but they make queries, constraints and maintenance considerably more complex. Earlier versions of a job posting have no lasting value for this application.

## Decision

The database stores only the current state of each job. Changes are recorded in a change log per job (`job_change`: job ID, date, free-text description of the change), filled from the change note in the AI's `UPDATE` operation. Expired jobs are flagged rather than deleted (soft delete).

## Consequences

- Simple data model and queries.
- It remains traceable what changed and when, but not the exact earlier wording.
- If full history is ever needed, it can be introduced later in a new ADR.
