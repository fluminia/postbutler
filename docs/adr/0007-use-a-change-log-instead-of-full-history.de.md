# 7. Änderungsprotokoll statt vollständiger Historisierung

[English](0007-use-a-change-log-instead-of-full-history.md) | **Deutsch**

- **Status:** Angenommen
- **Datum:** 14.12.2026

## Kontext

Wenn sich die Anforderungen einer Stelle ändern, könnte die vorherige Fassung vollständig erhalten bleiben, etwa durch Tupel-Versionierung oder ein bitemporales Datenmodell. Solche Modelle erlauben es, jeden früheren Stand zu rekonstruieren, machen Abfragen, Integritätsbedingungen und Wartung aber deutlich aufwendiger. Frühere Fassungen einer Stellenanzeige haben für diese Anwendung keinen dauerhaften Wert.

## Entscheidung

Die Datenbank speichert je Stelle nur den aktuellen Stand. Änderungen werden in einem Änderungsprotokoll je Stelle festgehalten (`job_change`: Stellen-ID, Datum, Freitext-Beschreibung der Änderung), befüllt aus der Änderungsnotiz der `UPDATE`-Operation der KI. Abgelaufene Stellen werden markiert statt gelöscht (Soft Delete).

## Konsequenzen

- Einfaches Datenmodell und einfache Abfragen.
- Nachvollziehbar bleibt, was sich wann geändert hat, nicht aber der genaue frühere Wortlaut.
- Falls eine vollständige Historisierung jemals nötig wird, kann sie später mit einer neuen ADR eingeführt werden.
