# Postbutler

[English](README.md) | **Deutsch**

> Holt Benachrichtigungs-Mails ab, bereitet ihren Inhalt strukturiert auf und hält die Ergebnisse in einer Datenbank aktuell – auf Knopfdruck und ohne dass eine KI Zugriff auf das Postfach bekommt.

**Status:** 🚧 In Arbeit – v0.1 in Entwicklung (siehe [Roadmap](#roadmap))

---

## Motivation

Für die automatisierte Auswertung von Stellenangeboten auf Plattformen wie LinkedIn oder XING gibt es zwei naheliegende Wege – beide mit erheblichen Nachteilen:

- **Authenticated Scraping**, also der automatisierte Zugriff über ein Benutzerkonto, verstößt gegen die Nutzungsbedingungen der Plattformen, gefährdet das Konto und erfordert die Weitergabe von Zugangsdaten an ein automatisiertes System. Dieser Weg wird daher bewusst ausgeschlossen.
- **Unauthenticated Scraping**, etwa durch einen KI-Agenten mit Websuche, liefert nur eingeschränkte Ergebnisse: Login-Walls, Rate-Limiting und Bot-Erkennung begrenzen den Zugriff, und die Treffer erreichen in der Praxis nicht die Relevanz der plattforminternen Suche.

Die treffsichersten Ergebnisse liefern gespeicherte Suchaufträge (Job Alerts). Sie nutzen das Matching der Plattform auf dem vollständigen Datenbestand und werden regelmäßig per E-Mail zugestellt. Die E-Mail ist damit der vorgesehene Ausgabekanal – allerdings unstrukturiert (HTML) und ohne Schnittstelle.

Für die eigentliche Auswertung reichen die Mails nicht aus. Sie enthalten je Stelle nur Eckdaten wie Titel, Firma und Ort; entscheidende Informationen wie Anforderungen, Arbeitsmodell oder Bewerbungsfristen stehen erst auf der jeweiligen Detailseite. Über mehrere Plattformen und Zustellungen hinweg tauchen dieselben Stellen wiederholt auf, sodass Dubletten von Hand kaum zuverlässig zu erkennen sind. Einen konsolidierten Überblick über alle offenen Stellen mit den wichtigsten Informationen auf einen Blick bieten die Mails nicht.

Die Auswertung übernimmt deshalb ein KI-Agent: Er ruft die Detailseiten auf, erkennt Dubletten und geänderte Anforderungen, schätzt jede Stelle ein und priorisiert sie. Die Übergabe an den Agenten erfordert bislang jedoch manuelles Kopieren und führt zu Medienbrüchen.

Postbutler schließt diese Lücke als lokale Ingestion-Schicht zwischen Postfach und KI: Er holt die Alert-Mails ab, extrahiert die Stellen in ein strukturiertes Format und übernimmt die Rückmeldungen der KI kontrolliert in eine Datenbank. Die KI erhält ausschließlich aufbereitete Daten – **nie Zugriff auf das Postfach oder auf Zugangsdaten**.

Wie ein Butler öffnet Postbutler die Post, sortiert sie und legt sie aufbereitet vor. Die Bewertung übernimmt die KI, die Entscheidung bleibt beim Menschen (Human in the Loop).

## So funktioniert es

```mermaid
flowchart LR
    A[Separates Postfach<br/>IMAP] -->|Knopfdruck: Mails abrufen| B[Postbutler]
    E[(PostgreSQL<br/>Stellenpool)] -->|aktueller Pool| B
    B -->|JSON-Export:<br/>neue Treffer + Pool| C[KI-Agent<br/>manueller Upload]
    C -->|Bewertung und<br/>Priorisierung im Chat| H[Mensch]
    C -->|JSON mit Pool-Änderungen<br/>CREATE / UPDATE / EXPIRE| D[Import-Ordner]
    D -->|Knopfdruck: Import| B
    B -->|Änderungen übernehmen| E
    E --> F[Stellenübersicht<br/>mit Links zur Ausschreibung]
```

1. **Abrufen:** Postbutler liest per IMAP die Alert-Mails aus einem separaten Postfach und extrahiert die enthaltenen Stellen: je Stelle Quelle, Titel und Link sowie die übrigen Angaben als unbeschriftete Texte.
2. **Exportieren:** Postbutler erzeugt eine JSON-Datei mit den neuen Treffern aus den Mails und dem aktuellen Stellenpool aus der Datenbank, jeweils mit eindeutiger ID. Links werden nur mitgegeben, wenn sie keine personenbezogenen Kennungen enthalten. Die Datei wird manuell an den KI-Agenten übergeben.
3. **Bewerten:** Der KI-Agent ruft die Ausschreibungen auf (über ihren Link oder, wenn der Link personalisiert ist, über eine Suche nach der öffentlichen Anzeige), gleicht neue Treffer mit dem Pool ab, erkennt Dubletten, geänderte Anforderungen und abgelaufene Stellen und bewertet und priorisiert jede Stelle, z. B. mit Hinweisen zu Arbeitszeitmodell, Homeoffice-Regelung, Gehaltsstruktur, offenen Fragen vor der Bewerbung oder Dringlichkeit. **Bewertungen und Priorisierung sieht der Mensch direkt im Chat; sie werden bewusst nicht gespeichert.**
4. **Importieren:** Der KI-Agent liefert zusätzlich eine JSON-Datei mit den Änderungen am Stellenpool: neue Stellen mit strukturierten Feldern wie Firma und Ort (CREATE), geänderte Anforderungen mit Änderungsnotiz (UPDATE) und abgelaufene Stellen (EXPIRE). Postbutler validiert die Datei, zeigt eine Vorschau und übernimmt die Änderungen nach Bestätigung transaktional in die Datenbank.
5. **Nutzen:** Eine Übersicht zeigt jederzeit alle aktuellen Stellen mit Link zur Ausschreibung. Beim nächsten Durchlauf erhält der KI-Agent den Pool erneut und kann jede Stelle wieder aufrufen und prüfen.

## Architektur- und Sicherheitsprinzipien

- **Human in the Loop:** Abruf, Export und Import werden bewusst nur manuell ausgelöst; es gibt keine zeitgesteuerte Verarbeitung.
- **Datensparsamkeit (Data Minimization):** Die KI erhält nur die extrahierten Angaben je Stelle – keine vollständigen Mails. Links werden nur weitergegeben, wenn sie sich von allen personenbezogenen Kennungen bereinigen lassen; personalisierte Links wie die in XING-Mails bleiben bei Postbutler.
- **Least Privilege:** Postbutler arbeitet mit einem dedizierten Postfach, das ausschließlich Benachrichtigungs-Mails enthält, und greift nur lesend darauf zu.
- **Secret Management:** Zugangsdaten werden ausschließlich über Umgebungsvariablen übergeben; das Repository wird per Secret-Scanning auf versehentlich eingecheckte Zugangsdaten geprüft.
- **Untrusted Input:** Antworten der KI werden als Daten behandelt, nicht als Befehle. Importdateien werden gegen ein JSON-Schema validiert; nur definierte Operationen werden ausgeführt, transaktional (alles oder nichts). Das begrenzt auch die Auswirkungen möglicher Prompt Injection über Anzeigentexte.
- **Persistenz:** Die Daten werden in einem relationalen Datenmodell (PostgreSQL) gehalten, mit versionierten Schema-Migrationen, Integritätsbedingungen und einem Änderungsprotokoll je Stelle.
- **Nachvollziehbarkeit:** Abgelaufene Stellen werden nicht gelöscht, sondern markiert (Soft Delete); Änderungen an Anforderungen werden je Stelle in einem Änderungsprotokoll festgehalten; jeder Import wird protokolliert (Audit-Log) und ist idempotent.
- **Separation of Concerns:** Dubletten-Erkennung, Bewertung und Priorisierung bleiben beim KI-Agenten, da sich die Anforderungen derselben Stelle im Zeitverlauf ändern können. Postbutler ist für den Abruf der Mails, das Extrahieren der Stellen und die Pflege des Stellenpools zuständig; die Deutung der Angaben je Stelle übernimmt die KI. Die Datenbank hält den aktuellen Pool, nicht die Bewertungen der KI. Neue Treffer aus den Mails gelangen erst nach Bestätigung durch den KI-Agenten (CREATE) in den Pool, sodass dieser nur geprüfte Stellen ohne Dubletten enthält.

Die Begründungen für zentrale Entscheidungen werden als Architecture Decision Records (ADRs) unter `docs/adr/` festgehalten.

## Tech-Stack (geplant)

| Bereich | Technologie |
|---|---|
| Backend | Java 21, Spring Boot 4 |
| Mail-Abruf | Jakarta Mail (IMAP) |
| HTML-Verarbeitung | jsoup |
| Persistenz | PostgreSQL, Spring Data JPA / Hibernate, Flyway |
| Tests | JUnit 5, GreenMail, Testcontainers |
| Frontend | Angular |
| Betrieb | Docker Compose |
| CI | GitHub Actions |
| Dokumentation | Markdown, arc42, ADRs, OpenAPI (springdoc) |

## Roadmap

Entwickelt in einwöchigen Iterationen. Jeder Meilenstein wird als Release getaggt.

- [ ] **v0.1 – MVP: Mails lesen und exportieren:** IMAP-Abruf, Parser für eine Quelle, einfacher JSON-Export der neuen Treffer (ohne Datenbank), Tests mit GreenMail und anonymisierten Beispiel-Mails
- [ ] **v0.2 – Speichern:** PostgreSQL via Docker Compose, Flyway-Migrationen, JPA, CI mit GitHub Actions
- [ ] **v0.3 – Austausch mit der KI:** JSON-Export inklusive Stellenpool, Import mit Schema-Validierung, Vorschau, Transaktion und Import-Protokoll
- [ ] **v0.4 – Übersicht:** Angular-Oberfläche mit allen aktuellen Stellen und Links zur Ausschreibung

**Ausblick:** weitere Quellen (z. B. Suchaufträge bei Kleinanzeigen, Anfragen bei mobile.de), Anbindung an KI-Agenten über das Model Context Protocol (MCP), Demo-Instanz in der Cloud.

## Dokumentation

- Architektur nach [arc42](https://arc42.org): `docs/architecture/` *(folgt)*
- Architekturentscheidungen: [docs/adr/](docs/adr/README.de.md)

## Konfiguration

Postbutler liest die Postfach-Einstellungen ausschließlich aus Umgebungsvariablen, nie aus Dateien im Repository (siehe [ADR 0003](docs/adr/0003-isolate-the-ai-from-the-mailbox.de.md)). [`.env.example`](.env.example) listet alle Variablen auf.

| Variable | Beschreibung | Standard |
|---|---|---|
| `POSTBUTLER_MAILBOX_HOST` | IMAP-Server des separaten Postfachs | – |
| `POSTBUTLER_MAILBOX_PORT` | IMAP-Port (IMAPS) | 993 |
| `POSTBUTLER_MAILBOX_USERNAME` | Benutzername des Postfachs | – |
| `POSTBUTLER_MAILBOX_PASSWORD` | Passwort des Postfachs | – |

Fehlt ein Pflichtwert, bricht die Anwendung beim Start mit einer Meldung ab, die die fehlende Variable nennt.

## Installation und Start

Folgt mit Release v0.1.

## Lizenz

Siehe [LICENSE](LICENSE).

## Autorin

Dagmar Hengesbach – Softwareentwicklerin mit langjähriger Erfahrung in der Entwicklung datenbankgestützter Fachanwendungen, sowohl on-premise als auch als SaaS. Aktueller Schwerpunkt: Java, Spring Boot und PostgreSQL.
