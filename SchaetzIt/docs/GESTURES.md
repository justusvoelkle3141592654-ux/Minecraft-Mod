# Gesten

Alle Schwellwerte stehen in `app/src/main/java/de/schaetzit/app/ui/board/GestureConfig.kt`.
Jede Geste hat einen Schwellwert für die Strecke **oder** eine Mindestgeschwindigkeit
(„Fling“, gemessen mit `VelocityTracker`). Wird keiner erreicht, federt das Objekt zurück.

| Handlung | Geste | Auslösen bei |
|---|---|---|
| Karte vom Stapel ziehen | Karte nach oben ziehen | > 40 % der Kartenhöhe oder > 1200 dp/s nach oben |
| Kartenhalter drehen | seitlich wischen | > 35 % der Halterbreite oder > 800 dp/s |
| Karte einschieben | Karte von unten in den Halter schieben | Oberkante 30 % im Schlitz oder > 1000 dp/s |
| Balken auflegen | Balken auf das Kontrollfenster ziehen | innerhalb 48 dp um das Fenster |
| Anzweifeln | Balken wegziehen | > 72 dp vom Fenster entfernt loslassen |
| „Alles korrekt!“ / weiter | Karte im Halter nach oben schieben | > 45 % einer Begriffszeile oder > 900 dp/s |
| Klötzchen legen | auf das Pfeil-Feld ziehen oder schnippen | Fangzone 0,9 Klötzchen über / 0,7 unter dem Feld |
| Begriff anzeigen | Klötzchen antippen | – |

Rückmeldung: angehobene Objekte werden um 8 % vergrößert und kippen je nach Geschwindigkeit
bis 6°; Zielzonen leuchten auf, solange ein passendes Objekt gezogen wird; ein ungültiger Ablageort
lässt das Klötzchen kurz wackeln (7 dp); Federn mit Dämpfung 0,70 und Steifigkeit 400.
Über dem Spielbrett werden System-Zurück-Gesten mit `systemGestureExclusion()` ausgeschlossen (Android begrenzt die ausgeschlossene Randhöhe; die Konstante `EDGE_EXCLUSION_DP` ist derzeit nicht verdrahtet).

## Sortier-Hilfen (Einstellungen → Spiel)

- **Automatisches Einrasten** an: Die Reihe öffnet beim Ziehen eine Lücke, das Klötzchen rastet ein.
  Aus: Die Reihe bleibt stehen; eingesetzt wird beim Loslassen an der nächstgelegenen Stelle.
- **Positionshinweise**: Markierung an der Zielstelle und Punkte an allen möglichen Plätzen.
- **Hilfslinien**: gestrichelte Linien zwischen den Plätzen auf dem Pfeil-Feld.
- **Automatische Sortierung**: siehe FEATURES_V3.md (nur regelneutral).

## Alternative Steuerung (Barrierefreiheit)

Einstellungen → Barrierefreiheit → „Alternative Steuerung“: Alle Spielaktionen sind dann
zusätzlich als Tasten verfügbar. Bedienelemente haben Inhaltsbeschreibungen für Screenreader.
„Große Bedienelemente“ und die Textgröße (85–150 %) sind einstellbar.

## Getestet

`UiFlowTest.roundIsPlayedWithGestures` spielt die Rundenvorbereitung und die ersten Züge nur
mit Wischgesten (Robolectric, also simulierte Touch-Ereignisse). Auf einem echten Gerät
wurden die Gesten **nicht** getestet.
