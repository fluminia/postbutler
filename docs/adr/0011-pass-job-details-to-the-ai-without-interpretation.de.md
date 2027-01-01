# 11. Stellenangaben ohne Deutung an die KI weitergeben

[English](0011-pass-job-details-to-the-ai-without-interpretation.md) | **Deutsch**

- **Status:** Angenommen
- **Datum:** 01.01.2027

## Kontext

Der erste XING-Parser ordnete jede Stelle festen Feldern zu: Firma, Ort, Etikett, Arbeitszeit und Gehalt. Er erkannte sie an den CSS-Klassen und an der Position der Elemente im HTML der Mail. Das erwies sich als anfällig, denn das HTML von Mails ist keine stabile Schnittstelle ([ADR 0002](0002-use-email-job-alerts-instead-of-scraping.de.md)):

- Firma und Ort sind im HTML nicht beschriftet; sie lassen sich nur an ihrer Position unterscheiden. Fehlt eine Zeile oder kommt eine hinzu, landen Werte ohne jede Fehlermeldung im falschen Feld.
- Eine zusätzliche Pille, etwa für Homeoffice, könnte die Arbeitszeit überschreiben oder für ein Gehalt gehalten werden.
- Der Parser verwarf Angaben, die für die Bewertung nützlich sind, etwa das bevorzugte Tätigkeitsfeld.

Solche stillen Fehler sind schlimmer als ein Abbruch, weil sie niemand bemerkt. Der KI-Agent dagegen kann unbeschriftete Texte zuverlässig deuten: Er erkennt einen Ort oder eine Gehaltsspanne, ohne dass man ihm sagt, was was ist.

Zwei Möglichkeiten wurden betrachtet:

- **Ein Schema je Quelle**, das Pflicht- und optionale Felder samt Reihenfolge festlegt und Stellenblöcke verwirft, die nicht dazu passen. Das ist genau, aber jede Änderung am Layout erfordert Anpassungen, und eine Vertauschung unbeschrifteter Zeilen wie Firma und Ort lässt sich trotzdem nicht erkennen.
- **Nur das herausziehen, was Postbutler selbst braucht**, und alles andere ohne Deutung weitergeben.

## Entscheidung

- Je Stelle zieht Postbutler nur die Quelle, den Titel und den Link heraus. Titel und Link stammen beide aus dem Titel-Link der Stelle: Sein Text ist der Titel, sein Ziel ist der Link.
- Alle übrigen Texte des Stellenblocks werden als Liste unbeschrifteter Angaben weitergegeben, in der Reihenfolge, in der sie in der Mail stehen. Nur der Inhalt des Titel-Links bleibt draußen, weil der Titel schon herausgezogen ist. Texte in anderen Links bleiben erhalten, weil sie Informationen tragen können, etwa dass eine Schnellbewerbung möglich ist.
- Ein Stellenblock ohne Titel-Link passt nicht zum erwarteten Aufbau. Er wird übersprungen und gemeldet.
- Die Deutung der Angaben bleibt der KI überlassen. Wo der Stellenpool strukturierte Felder wie Firma oder Ort braucht, liefert die KI sie mit ihren Operationen zurück ([ADR 0006](0006-change-the-job-pool-only-through-ai-confirmed-operations.de.md)), und Postbutler prüft sie wie jede andere KI-Ausgabe ([ADR 0008](0008-treat-ai-output-as-untrusted-data.de.md)).
- Der Umgang mit Links richtet sich nach [ADR 0010](0010-keep-personalized-job-links-away-from-the-ai.de.md).

## Konsequenzen

- Änderungen an nebensächlichen Elementen des Layouts führen nicht mehr zu falschen oder verlorenen Werten. Der Parser stützt sich nur noch auf zwei Merkmale des Layouts: die Klasse der Stellenblöcke und den Titel-Link.
- Die KI erhält alle Angaben, die die Mail zu einer Stelle enthält.
- Der Export ist für Menschen weniger selbsterklärend, weil die Bedeutung der einzelnen Angaben nicht dabeisteht.
- Filtern oder Sortieren nach Firma oder Ort ist in Postbutler erst möglich, wenn die KI strukturierte Felder zurückgeliefert hat.
- Eine Layoutänderung, die den Titel-Link entfernt, ließe alle Stellen einer Mail verschwinden. Damit das auffällt, werden übersprungene Blöcke gemeldet, und die Zahl der gefundenen Stellen wird mit der Zahl im Betreff verglichen.
