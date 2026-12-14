# 5. Do not persist AI assessments

**English** | [Deutsch](0005-do-not-persist-ai-assessments.de.md)

- **Status:** Accepted
- **Date:** 2026-12-14

## Context

For each job, the AI agent provides an assessment and a prioritization, for example notes on working hours, remote work policy, salary structure, open questions to clarify before applying, or urgency. These assessments could be stored in the database.

## Decision

AI assessments and prioritization are not stored. The user reads them directly in the AI chat after each upload. The database holds the job pool only: the current jobs with their links and change notes.

## Consequences

- Simpler data model with no free-text assessment data to maintain.
- No need to keep assessments consistent when a job changes; the AI reassesses jobs in the next run.
- Earlier assessments cannot be looked up in Postbutler later. This is acceptable because they become outdated quickly.
