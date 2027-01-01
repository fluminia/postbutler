# 8. KI-Ausgaben als nicht vertrauenswürdige Daten behandeln

[English](0008-treat-ai-output-as-untrusted-data.md) | **Deutsch**

- **Status:** Angenommen
- **Datum:** 14.12.2026

## Kontext

Der KI-Agent liest Stellenanzeigen aus dem Netz. Deren Texte unterliegen nicht unserer Kontrolle und können Anweisungen an die KI enthalten (Prompt Injection). Zudem können KI-Ausgaben schlicht fehlerhaft sein. Ein verbreitetes, aber riskantes Muster ist es, KI-Ausgaben direkt auszuführen, etwa als SQL-Anweisungen oder Code.

## Entscheidung

Von der KI gelieferte Dateien werden als nicht vertrauenswürdige Eingaben behandelt:

- Sie werden gegen ein JSON-Schema validiert.
- Nur die definierten Operationen (`CREATE`, `UPDATE`, `EXPIRE`) werden akzeptiert; jede wird durch Postbutlers eigenen Code ausgeführt. KI-Ausgaben werden niemals als SQL, Code oder Befehl ausgeführt.
- Der Nutzer/die Nutzerin sieht vor dem Import eine Vorschau aller Änderungen und bestätigt sie.
- Der Import läuft in einer einzigen Transaktion (alles oder nichts).
- Jede importierte Datei wird mit ihrer Prüfsumme in einem Import-Protokoll vermerkt, sodass dieselbe Datei nicht zweimal importiert werden kann (Idempotenz).

## Konsequenzen

- Fehlerhafte oder manipulierte KI-Ausgaben führen schlimmstenfalls zu einzelnen falschen Operationen, die in der Vorschau sichtbar sind, statt zu beliebigen Änderungen an der Datenbank.
- Das JSON-Schema wird zu einem Vertrag, der versioniert und dem KI-Agenten mit seinen Anweisungen übergeben werden muss.
