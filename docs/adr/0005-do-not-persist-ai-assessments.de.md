# 5. KI-Bewertungen nicht speichern

[English](0005-do-not-persist-ai-assessments.md) | **Deutsch**

- **Status:** Angenommen
- **Datum:** 14.12.2026

## Kontext

Der KI-Agent liefert zu jeder Stelle eine Bewertung und Priorisierung, z. B. Hinweise zu Arbeitszeitmodell, Homeoffice-Regelung, Gehaltsstruktur, offenen Fragen vor der Bewerbung oder Dringlichkeit. Diese Bewertungen könnten in der Datenbank gespeichert werden.

## Entscheidung

Bewertungen und Priorisierung der KI werden nicht gespeichert. Der Nutzer/die Nutzerin liest sie nach jedem Upload direkt im KI-Chat. Die Datenbank enthält ausschließlich den Stellenpool: die aktuellen Stellen mit ihren Links und Änderungsnotizen.

## Konsequenzen

- Einfacheres Datenmodell ohne zu pflegende Freitext-Bewertungen.
- Bewertungen müssen nicht konsistent gehalten werden, wenn sich eine Stelle ändert; die KI bewertet die Stellen im nächsten Durchlauf neu.
- Frühere Bewertungen lassen sich später nicht in Postbutler nachschlagen. Das ist vertretbar, da sie schnell veralten.
