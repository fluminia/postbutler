# 2. Job-Alerts per E-Mail statt Scraping

[English](0002-use-email-job-alerts-instead-of-scraping.md) | **Deutsch**

- **Status:** Angenommen
- **Datum:** 14.12.2026

## Kontext

Stellenangebote von Plattformen wie LinkedIn und XING sollen zur Auswertung gesammelt werden. Drei Wege wurden betrachtet:

- **Authenticated Scraping** (automatisierter Zugriff über ein Benutzerkonto) verstößt gegen die Nutzungsbedingungen der Plattformen, gefährdet das Konto und erfordert die Weitergabe von Zugangsdaten an ein automatisiertes System.
- **Unauthenticated Scraping** (z. B. durch einen KI-Agenten mit Websuche) wird durch Login-Walls, Rate-Limiting und Bot-Erkennung eingeschränkt und liefert in der Praxis weniger relevante Ergebnisse als die plattforminterne Suche.
- **Gespeicherte Suchaufträge (Job-Alerts)** nutzen das Matching der Plattform auf dem vollständigen Datenbestand und stellen die Ergebnisse per E-Mail zu.

## Entscheidung

Postbutler nutzt ausschließlich Job-Alert-Mails als Datenquelle. Er ruft sie per IMAP aus einem Postfach ab und extrahiert die Stellenangebote aus dem HTML-Inhalt. Scraping wird nicht eingesetzt.

## Konsequenzen

- Kein Konflikt mit den Nutzungsbedingungen der Plattformen und keine Plattform-Zugangsdaten im System.
- Die Qualität der Eingangsdaten hängt von gut eingerichteten Suchaufträgen ab.
- Das HTML der Mails ist keine stabile Schnittstelle: Je Quelle wird ein Parser benötigt, der angepasst werden muss, wenn eine Plattform ihr Mail-Layout ändert. Tests mit anonymisierten Beispiel-Mails machen solche Änderungen frühzeitig sichtbar.
