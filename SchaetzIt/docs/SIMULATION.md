# KI-Simulation

Erzeugt durch `./gradlew :core:simulate` (Test `SimulationTest`).

- Partien: **10000** (2–5 KI-Spieler, zufällige Stufen und Persönlichkeiten, Fragen-Datenbank mit 498 Karten)
- Laufzeit: 10.4 s, durchschnittlich 170 Aktionen pro Partie
- Abstürze: **0**, ungültige Zustände: **0** (jede Aktion über `reduce` validiert; Punkte = Summe der Punkte-Ereignisse; keine negativen Punkte)

## Direkter Vergleich EXPERT gegen EASY (1000 Partien, 2 Spieler, gleiche Persönlichkeit)

| EXPERT gewinnt | EASY gewinnt | Unentschieden |
|---|---|---|
| 987 (98.7 %) | 10 (1.0 %) | 3 (0.3 %) |

## Siegquote nach Stufe (Platz 1 inkl. geteilter Siege / Teilnahmen)

| Stufe | Teilnahmen | Siege | Quote |
|---|---|---|---|
| EASY | 9298 | 803 | 8.6 % |
| MEDIUM | 9287 | 1714 | 18.5 % |
| HARD | 9291 | 3152 | 33.9 % |
| EXPERT | 9280 | 5236 | 56.4 % |

## Siegquote nach Persönlichkeit

| Persönlichkeit | Teilnahmen | Siege | Quote |
|---|---|---|---|
| Prof. Pixel | 4651 | 1420 | 30.5 % |
| Zocker-Zora | 4642 | 1266 | 27.3 % |
| Vorsichtiger Vito | 4655 | 1422 | 30.5 % |
| Sportskanone Sina | 4632 | 1338 | 28.9 % |
| Tüftler Theo | 4626 | 1382 | 29.9 % |
| Naturfreundin Lexi | 4665 | 1409 | 30.2 % |
| Bruno Bauchgefühl | 4640 | 1320 | 28.4 % |
| Kapitän Knut | 4645 | 1348 | 29.0 % |
