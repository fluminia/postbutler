# 6. Den Stellenpool nur über von der KI bestätigte Operationen ändern

[English](0006-change-the-job-pool-only-through-ai-confirmed-operations.md) | **Deutsch**

- **Status:** Angenommen, ergänzt durch [ADR 0010](0010-keep-personalized-job-links-away-from-the-ai.de.md)
- **Datum:** 14.12.2026

## Kontext

Dieselbe Stelle taucht häufig mehrfach über verschiedene Plattformen und Mail-Zustellungen hinweg auf. Dubletten im Code anhand von Firma und Titel zu erkennen, ist unzuverlässig: Die Anforderungen derselben Stelle können sich im Zeitverlauf ändern, und ähnlich aussehende Anzeigen können verschiedene Stellen sein. Der KI-Agent, der die Detailseiten ohnehin aufruft, kann diese Unterscheidung zuverlässiger treffen.

## Entscheidung

- Die Dubletten-Erkennung bleibt beim KI-Agenten. Postbutler filtert keine Dubletten.
- Neue Treffer aus den Mails werden nicht direkt in die Datenbank geschrieben. Sie werden zusammen mit dem aktuellen Stellenpool exportiert, jede Stelle mit eindeutiger ID und Link.
- Der KI-Agent liefert eine Datei mit ausdrücklichen Operationen auf dem Pool zurück: `CREATE` (neue Stelle), `UPDATE` (geänderte Anforderungen, mit Änderungsnotiz) und `EXPIRE` (Stelle nicht mehr verfügbar).
- Nur diese Operationen verändern den Stellenpool.

## Konsequenzen

- Der Pool enthält nur geprüfte Stellen ohne Dubletten.
- Die KI muss stabile IDs unverändert zurückgeben; der Import weist Operationen mit unbekannten IDs zurück.
- Bis das Ergebnis der KI importiert ist, existieren neue Treffer nur in der Exportdatei.
