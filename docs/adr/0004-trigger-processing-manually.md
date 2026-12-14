# 4. Trigger processing manually

**English** | [Deutsch](0004-trigger-processing-manually.de.md)

- **Status:** Accepted
- **Date:** 2026-12-14

## Context

Fetching emails, exporting data for the AI and importing the AI's results could run automatically on a schedule. Alternatively, each step can be triggered explicitly by the user.

## Decision

All processing steps (fetch, export, import) are triggered manually by the user. There is no scheduled or background processing. The mailbox is accessed with plain Jakarta Mail on demand rather than with a polling adapter.

## Consequences

- The user stays in control of when data is read and when the database changes (human in the loop).
- Fewer moving parts: no scheduler, no background threads, simpler error handling.
- Results are only as current as the last manual run. A scheduled mode could be added later without changing the core logic.
