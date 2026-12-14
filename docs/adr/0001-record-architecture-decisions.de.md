# 1. Architekturentscheidungen dokumentieren

[English](0001-record-architecture-decisions.md) | **Deutsch**

- **Status:** Angenommen
- **Datum:** 14.12.2026

## Kontext

Entscheidungen zu Architektur, Sicherheit und Umfang sollen nachvollziehbar bleiben – einschließlich ihrer Begründung und der verworfenen Alternativen.

## Entscheidung

Wesentliche Entscheidungen werden als Architecture Decision Records (ADRs) in `docs/adr/` festgehalten, im Format nach Michael Nygard: Kontext, Entscheidung, Konsequenzen. Jede ADR ist nummeriert und wird nach ihrer Annahme nicht mehr umgeschrieben; eine geänderte Entscheidung wird in einer neuen ADR dokumentiert, die die alte ablöst.

## Konsequenzen

- Die Begründungen für den Entwurf sind zusammen mit dem Code dokumentiert und werden mit ihm versioniert.
- Das Festhalten einer Entscheidung kostet einige Minuten zusätzlichen Aufwand.
