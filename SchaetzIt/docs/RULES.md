# Spielregeln: Bestätigt vs. Annahme

Grundlage: offizielle Spielanleitung „Schätz it“, moses. Verlag, Art.-Nr. 90152,
2. Auflage 2024 (PDF auf moses-verlag.de). Die App formuliert die Regeln mit eigenen Worten.

## Bestätigt durch die Anleitung (so umgesetzt)

| Regel | Umsetzung |
|---|---|
| 2–5 Spieler | `RuleConfig.MIN_PLAYERS/MAX_PLAYERS`, Assistent verhindert andere Werte |
| Material: Kartenhalter mit Kontrollfenster, Holzbalken, 9 Klötzchen, Fragenstapel | Spielbrett-Elemente |
| Rundenstart: unterste Karte ziehen, Halter umdrehen, Karte von unten einschieben, zurückdrehen, Kontrollfenster mit Balken schließen, Karte hochschieben bis Frage + 2 Begriffe sichtbar | Phasen `DRAW_CARD` … `REVEAL_FIRST`, jede Phase ist eine eigene Geste |
| Beginner ordnet die ersten zwei Klötzchen | Phase `PLACE` mit zwei offenen Klötzchen |
| Nächste Person: durchwinken oder anzweifeln, danach neuen Begriff einordnen | `DECIDE` → `PLACE` |
| Durchwinken: Person davor +2, auch wenn später ein Fehler auffällt | `pointsWave = 2` |
| Zweifel berechtigt: Zweifler +1, Person davor 0, Klötzchen korrekt sortieren | `pointsCorrectDoubt = 1`, Phase `CORRECT_BLOCKS` (Fenster schließen erst bei korrekter Reihe) |
| Zweifel unberechtigt: Zweifler −1, Person davor +2 | `pointsWrongDoubt = -1`, `pointsDoubtedButCorrect = 2` |
| Nach dem 9. Begriff: ein letztes Mal anzweifeln; angezweifelte Person prüft heimlich; bei falscher Reihe darf neu sortiert werden, +1 bei Erfolg | `finalDoubt = true`, Phase `FINAL_RESORT`, `pointsFinalResort = 1` |
| Nächste Runde beginnt die Person links vom letzten Beginner | `GameEngine.nextRound` |
| Spielende, wenn jeder einmal begonnen hat; mehr Durchgänge möglich | `cycles` (1–5 im Assistenten, Standard 1) |
| Gleichstand = geteilter Sieg | `GameEngine.winners/ranking` |
| Stapel nach Schwierigkeit vorsortiert | Deck wird nach Schwierigkeit sortiert (leicht zuerst) |

## Annahmen (nicht in der Anleitung geregelt)

| Punkt | Annahme in der App | Änderbar |
|---|---|---|
| Kann der Punktestand unter 0 fallen? Die Punkteleiste beginnt bei „Start“. | Nein (Standard). | Einstellung „Negative Punktestände erlauben“ |
| Wer beginnt die erste Runde? („wer sich zuletzt gehörig verschätzt hat“) | Zufall oder Auswahl im Assistenten | ja |
| Darf man beim eigenen Zug bereits liegende Klötzchen verschieben? | Nein, nur die in diesem Zug gelegten (Tipp betrifft nur den neuen Begriff). Ausnahme: nach berechtigtem Zweifel und beim letzten Neu-Sortieren dürfen alle bewegt werden. | Code (`GameEngine.place`) |
| „Heimliches Prüfen“ beim letzten Zweifel | Die App prüft automatisch und zeigt nur „korrekt/falsch“ an; die Lösung bleibt verdeckt. | – |
| Zählweise „richtige Schätzung“ für die Statistik | Ein gelegtes Klötzchen steht relativ zu allen anderen richtig. | – |
| Farbzuordnung der Klötzchen zu den Begriffen | Pro Karte zufällig, aber fest. | – |
| Kartenanzahl | Die Originalkarten werden nicht verwendet; eigene Datenbank mit 498 Karten (je 9–12 Begriffe, pro Runde werden 9 gezogen). | `tools/build_questions.py` |

Alle Punktwerte stehen in `RuleConfig` und lassen sich zentral ändern.

## Abweichung zur Spezifikation (Masterprompt V2, Abschnitt 5.4)

Die Spezifikation (5.4, Punkt 2) sagt „Schätzen (nur bei Durchwinken)“, d. h. nach einem Zweifel endet der Zug ohne neuen Begriff. Die gedruckte Anleitung
sagt dagegen, dass die Person nach dem Zweifeln (berechtigt oder nicht) **anschließend den
nächsten Begriff einordnet**. Die App folgt der Anleitung: nach dem Zweifel geht es über
`CORRECT_BLOCKS` bzw. `CLOSE_AFTER_WRONG_DOUBT` → `ADVANCE` → `PLACE` weiter.

## Nicht umgesetzt

- Tiebreak-Karte des Originals: Bei Gleichstand gibt es einen geteilten Sieg.

## Automatische Sortierung (3.0.0) und Spielregeln

Die Komfort-Sortierung greift nur, wenn die Reihenfolge laut Regel bereits für alle sichtbar
feststeht (nach berechtigtem Zweifel bei offenem Kontrollfenster) oder die Karte schon aufgedeckt
ist (Auflösung). Schätzungen und das heimliche Neu-Sortieren beim letzten Zweifel bleiben immer
Entscheidung des Spielers (`SortPlanner.autoSortAllowed`, getestet in `V3Test`).
