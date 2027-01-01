# 10. Personalisierte Stellenlinks nicht an die KI geben

[English](0010-keep-personalized-job-links-away-from-the-ai.md) | **Deutsch**

- **Status:** Angenommen
- **Datum:** 29.12.2026
- **Ergänzt:** [ADR 0003](0003-isolate-the-ai-from-the-mailbox.de.md), [ADR 0006](0006-change-the-job-pool-only-through-ai-confirmed-operations.de.md)

## Kontext

[ADR 0003](0003-isolate-the-ai-from-the-mailbox.de.md) ging davon aus, dass sich Links in Alert-Mails vor dem Export um Tracking-Parameter und personenbezogene Kennungen bereinigen lassen. Bei XING ist das nicht möglich: Jeder Link in einer XING-Alert-Mail ist eine personalisierte Weiterleitung, deren einziger Inhalt ein persönliches Token ist. Das Token identifiziert den Empfänger/die Empfängerin. Die öffentliche Adresse der Anzeige, zu der die Weiterleitung führt, steht nicht in der Mail. Außerdem bekommen Recruiter laut Mail ein Signal, wenn der Empfänger/die Empfängerin auf eine der empfohlenen Anzeigen klickt.

Bisher hat der KI-Agent jede Anzeige über ihren Link aufgerufen. Vier Möglichkeiten wurden betrachtet:

- **Die personalisierten Links wie bisher an die KI geben.** Personenbezogene Kennungen würden Postbutler verlassen, entgegen dem Grundsatz der Datensparsamkeit aus ADR 0003, und jeder Aufruf durch die KI könnte als Klick des Nutzers/der Nutzerin gewertet werden.
- **Alle Links vor dem Export automatisch auflösen.** Jeder Aufruf verwendet das persönliche Token, kann als Klick gewertet werden und würde auch für Anzeigen erfolgen, die den Nutzer/die Nutzerin gar nicht interessieren.
- **Die öffentlichen Suchergebnisse von XING auslesen**, um jede Anzeige zu finden. Das widerspricht [ADR 0002](0002-use-email-job-alerts-instead-of-scraping.de.md) und bricht bei jeder Änderung der Seiten.
- **Der KI nur die Angaben zu jeder Stelle geben** und sie die öffentliche Anzeige selbst suchen lassen; einzelne Links werden nur auf ausdrücklichen Wunsch aufgelöst.

## Entscheidung

- Personalisierte Links werden nie an die KI gegeben. Postbutler bewahrt sie ausschließlich für den Nutzer/die Nutzerin auf.
- Die KI erhält die Angaben zu jeder Stelle ([ADR 0011](0011-pass-job-details-to-the-ai-without-interpretation.de.md)) zusammen mit einer eindeutigen ID und sucht die öffentliche Anzeige selbst.
- Findet die KI eine Anzeige nicht oder ist sie unsicher, löst Postbutler den Link dieser einen Stelle auf ausdrücklichen Wunsch des Nutzers/der Nutzerin auf. Dabei wird die Anfrage gesendet, ohne der Weiterleitung zu folgen, nur die Zieladresse gelesen, und Cookies oder Antwortinhalte werden nie gespeichert oder protokolliert.
- Für andere Quellen gilt weiterhin die Regel aus ADR 0003: Ein Link wird nur exportiert, wenn er sich von allen personenbezogenen Kennungen bereinigen lässt. Andernfalls gilt dieses ADR.
- Im Export ([ADR 0006](0006-change-the-job-pool-only-through-ai-confirmed-operations.de.md)) werden Stellen über ihre ID identifiziert. Ein Link ist nur enthalten, wo dieses ADR es erlaubt.

## Konsequenzen

- Keine personenbezogenen Kennungen aus den Links verlassen Postbutler.
- Die KI findet eine Anzeige womöglich nicht oder findet die falsche. Sie meldet das je Stelle; der Originallink bleibt für den Nutzer/die Nutzerin immer erhalten.
- Postbutler muss die Antworten der KI über die ID den gespeicherten Links zuordnen. Die ID muss deshalb gleich bleiben, wenn dieselbe Mail erneut gelesen wird, und die Zuordnung muss aufbewahrt werden, bis die Antwort der KI importiert ist.
- Tests stellen sicher, dass kein personalisierter Link im Export erscheint.
- Beispiel-Mails, die als Testdaten dienen, werden vor dem Commit um ihre personalisierten Links anonymisiert.
