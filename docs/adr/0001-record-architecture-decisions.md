# 1. Record architecture decisions

**English** | [Deutsch](0001-record-architecture-decisions.de.md)

- **Status:** Accepted
- **Date:** 2026-12-14

## Context

Decisions about architecture, security and scope should remain traceable, including the reasons behind them and the alternatives that were rejected.

## Decision

Significant decisions are recorded as Architecture Decision Records (ADRs) in `docs/adr/`, using the format described by Michael Nygard: context, decision, consequences. Each ADR is numbered and never rewritten once accepted; a changed decision is recorded in a new ADR that supersedes the old one.

## Consequences

- The reasoning behind the design is documented alongside the code and versioned with it.
- Recording a decision takes a few minutes of extra effort.
