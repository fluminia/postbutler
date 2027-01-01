# 3. Die KI vom Postfach fernhalten

[English](0003-isolate-the-ai-from-the-mailbox.md) | **Deutsch**

- **Status:** Angenommen, ergänzt durch [ADR 0009](0009-forward-all-mail-and-filter-on-the-server.de.md) und [ADR 0010](0010-keep-personalized-job-links-away-from-the-ai.de.md)
- **Datum:** 14.12.2026

## Kontext

Die Stellenangebote werden von einem KI-Agenten ausgewertet. Technisch am einfachsten wäre es, dem Agenten direkten Zugriff auf das Postfach zu geben. Ein Postfach ist jedoch besonders schützenswert: Es wird oft für Passwort-Resets anderer Konten genutzt, und Alert-Mails enthalten personenbezogene Tracking- und Login-Links.

## Entscheidung

- Der KI-Agent erhält niemals Zugriff auf das Postfach oder Zugangsdaten. Postbutler sitzt als einzige Komponente mit Postfach-Zugriff zwischen Postfach und KI.
- Postbutler nutzt ein dediziertes Postfach, das nur weitergeleitete Benachrichtigungs-Mails enthält, und greift ausschließlich lesend darauf zu (Least Privilege).
- Die KI erhält nur extrahierte Felder. Links werden vor dem Export um Tracking-Parameter und personenbezogene Kennungen bereinigt (Datensparsamkeit).
- Zugangsdaten werden ausschließlich über Umgebungsvariablen übergeben und per `.gitignore` aus dem Repository ausgeschlossen.

## Konsequenzen

- Sollten die Zugangsdaten von Postbutler jemals bekannt werden, ist nur das dedizierte Postfach mit Benachrichtigungs-Mails betroffen.
- Die Alert-Mails müssen an das dedizierte Postfach weitergeleitet werden (einmalige Einrichtung einer Filterregel).
- Postbutler muss Links zuverlässig bereinigen; dies wird durch Tests abgesichert.
