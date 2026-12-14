# 8. Treat AI output as untrusted data

**English** | [Deutsch](0008-treat-ai-output-as-untrusted-data.de.md)

- **Status:** Accepted
- **Date:** 2026-12-14

## Context

The AI agent reads job postings from the web. Their texts are not under our control and may contain instructions aimed at the AI (prompt injection). In addition, AI output can simply be wrong. A common but risky pattern is to execute AI output directly, for example as SQL statements or code.

## Decision

Files returned by the AI are treated as untrusted input:

- They are validated against a JSON schema.
- Only the defined operations (`CREATE`, `UPDATE`, `EXPIRE`) are accepted; each is executed by Postbutler's own code. AI output is never executed as SQL, code or a command.
- The user sees a preview of all changes and confirms them before import.
- The import runs in a single transaction (all or nothing).
- Every imported file is recorded with its checksum in an import log, so the same file cannot be imported twice (idempotency).

## Consequences

- At worst, wrong or manipulated AI output leads to individual incorrect operations, which are visible in the preview, rather than arbitrary changes to the database.
- The JSON schema becomes a contract that must be versioned and given to the AI agent with its instructions.
