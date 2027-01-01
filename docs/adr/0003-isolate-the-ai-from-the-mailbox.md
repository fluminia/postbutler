# 3. Isolate the AI from the mailbox

**English** | [Deutsch](0003-isolate-the-ai-from-the-mailbox.de.md)

- **Status:** Accepted, amended by [ADR 0009](0009-forward-all-mail-and-filter-on-the-server.md) and [ADR 0010](0010-keep-personalized-job-links-away-from-the-ai.md)
- **Date:** 2026-12-14

## Context

The job postings are evaluated by an AI agent. The simplest technical solution would be to give the agent direct access to the mailbox. However, a mailbox is a highly sensitive asset: it is often used for password resets of other accounts, and alert emails contain personal tracking and login links.

## Decision

- The AI agent never receives mailbox access or any credentials. Postbutler sits between the mailbox and the AI as the only component with mailbox access.
- Postbutler uses a dedicated mailbox that contains only forwarded notification emails, and opens it read-only (least privilege).
- The AI only receives extracted fields. Links are stripped of tracking parameters and personal identifiers before export (data minimization).
- Credentials are passed via environment variables only and are excluded from the repository via `.gitignore`.

## Consequences

- If the Postbutler credentials ever leak, only the dedicated mailbox with notification emails is affected.
- Alert emails have to be forwarded to the dedicated mailbox (one-time setup of a mail filter rule).
- Postbutler must reliably clean links; this is covered by tests.
