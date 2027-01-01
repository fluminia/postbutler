# 4. Verarbeitung nur manuell auslösen

[English](0004-trigger-processing-manually.md) | **Deutsch**

- **Status:** Angenommen
- **Datum:** 14.12.2026

## Kontext

Das Abrufen der Mails, der Export für die KI und der Import der KI-Ergebnisse könnten automatisch nach Zeitplan laufen. Alternativ löst der Nutzer/die Nutzerin jeden Schritt ausdrücklich selbst aus.

## Entscheidung

Alle Verarbeitungsschritte (Abruf, Export, Import) werden manuell ausgelöst. Es gibt keine zeitgesteuerte oder Hintergrundverarbeitung. Der Postfach-Zugriff erfolgt bei Bedarf direkt über Jakarta Mail statt über einen Polling-Adapter.

## Konsequenzen

- Der Nutzer/die Nutzerin behält die Kontrolle darüber, wann Daten gelesen werden und wann sich die Datenbank ändert (Human in the Loop).
- Weniger bewegliche Teile: kein Scheduler, keine Hintergrund-Threads, einfachere Fehlerbehandlung.
- Die Ergebnisse sind nur so aktuell wie der letzte manuelle Durchlauf. Ein zeitgesteuerter Modus ließe sich später ergänzen, ohne die Kernlogik zu ändern.
