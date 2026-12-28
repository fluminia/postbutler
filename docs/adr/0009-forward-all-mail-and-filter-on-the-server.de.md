# 9. Alle Mails weiterleiten und serverseitig filtern

[English](0009-forward-all-mail-and-filter-on-the-server.md) | **Deutsch**

- **Status:** Angenommen
- **Datum:** 26.12.2026
- **Ergänzt:** [ADR 0003](0003-isolate-the-ai-from-the-mailbox.de.md)

## Kontext

[ADR 0003](0003-isolate-the-ai-from-the-mailbox.de.md) gibt Postbutler ein dediziertes Postfach, das nur Benachrichtigungs-Mails enthält. Dabei wurde angenommen, dass eine Filterregel im privaten Postfach nur die Alert-Mails weiterleitet. Der Anbieter des privaten Postfachs unterstützt das nicht: Filterregeln können Mails verschieben, kopieren, markieren, behalten oder verwerfen, aber nicht weiterleiten. Weiterleiten lassen sich nur alle eingehenden Mails.

Die E-Mail-Adresse bei den Jobplattformen zu ändern, kommt nicht in Frage, weil deren übrige Benachrichtigungen dann nicht mehr im privaten Postfach ankämen.

Postbutler braucht die Alert-Mails im Original: Der Absender bestimmt die Quelle, und der HTML-Inhalt ist die Eingabe für die Parser ([ADR 0002](0002-use-email-job-alerts-instead-of-scraping.de.md)). Vier Möglichkeiten wurden betrachtet:

- **Manuell weiterleiten.** Beim normalen Weiterleiten wird der Absender durch die eigene Adresse ersetzt, und das HTML kann gekürzt oder umformatiert werden. Das Weiterleiten als Anhang erhält das Original, erfordert aber für jede Mail einen Handgriff, und Postbutler müsste den Anhang auspacken.
- **Das private Postfach direkt lesen.** Kein Handaufwand, aber die Zugangsdaten von Postbutler würden das gesamte private Postfach öffnen. Das widerspricht dem Least-Privilege-Grundsatz aus ADR 0003.
- **Ein Sammeldienst im dedizierten Postfach**, der Mails aus dem privaten Postfach abholt. Die Zugangsdaten des privaten Postfachs müssten dann im dedizierten Konto hinterlegt werden; wer Zugriff auf dieses Konto hat, käme also auch an das private Postfach.
- **Alle Mails weiterleiten und beim Eingang filtern.** Das private Postfach leitet jede eingehende Mail weiter. Serverseitige Filterregeln im dedizierten Postfach behalten die Alert-Mails und verwerfen alles andere.

## Entscheidung

- Das private Postfach leitet alle eingehenden Mails an das dedizierte Postfach weiter. Die Originale bleiben im privaten Postfach.
- Im dedizierten Postfach behält je eine serverseitige Filterregel pro Alert-Quelle die passenden Mails im Posteingang und beendet die weitere Filterverarbeitung.
- Eine letzte Regel verwirft alle übrigen Mails still. Sie werden im dedizierten Postfach nie gespeichert, auch nicht im Papierkorb.
- Die Filterregeln werden aktiviert, bevor die Weiterleitung eingeschaltet wird.
- Postbutler öffnet weiterhin nur den Posteingang des dedizierten Postfachs, und zwar ausschließlich lesend.

## Konsequenzen

- Alert-Mails kommen automatisch im dedizierten Postfach an, mit ihrem ursprünglichen Absender und HTML-Inhalt. Manuell weitergeleitete Mails würden dagegen verworfen, weil sie die eigene Adresse als Absender tragen.
- Der Least-Privilege-Grundsatz aus ADR 0003 gilt weiter: Werden die Zugangsdaten von Postbutler bekannt, sind nur Alert-Mails betroffen.
- Jede private Mail durchläuft kurz das dedizierte Konto. Beide Postfächer liegen beim selben Anbieter, es erhält also kein weiterer Beteiligter die Mails.
- Eine neue Alert-Quelle braucht eine neue Filterregel; bis dahin werden ihre Mails verworfen. Verloren geht nichts, weil die Originale im privaten Postfach bleiben.
- Manche Anbieter beantworten verworfene Mails mit einer Fehlermeldung an den Absender. Vor einem Wechsel des Anbieters muss das getestet werden. Beim aktuellen Anbieter wird still verworfen.
- Weiterleitung und Filterung laufen auf dem Mailserver. Die Verarbeitung durch Postbutler wird weiterhin nur manuell ausgelöst ([ADR 0004](0004-trigger-processing-manually.de.md)).
