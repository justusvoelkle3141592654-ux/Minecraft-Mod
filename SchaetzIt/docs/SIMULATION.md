# KI-Simulation

Erzeugt durch `./gradlew :core:simulate` (Test `SimulationTest`).

- Partien: **10000** (2–5 KI-Spieler, zufällige Stufen und Persönlichkeiten, Fragen-Datenbank mit 1065 Karten)
- Laufzeit: 13.3 s, durchschnittlich 161 Aktionen pro Partie
- Abstürze: **0**, ungültige Zustände: **0** (jede Aktion über `reduce` validiert; Punkte = Summe der Punkte-Ereignisse; keine negativen Punkte)

## Direkter Vergleich EXPERT gegen EASY (1000 Partien, 2 Spieler, gleiche Persönlichkeit)

| EXPERT gewinnt | EASY gewinnt | Unentschieden |
|---|---|---|
| 971 (97.1 %) | 18 (1.8 %) | 11 (1.1 %) |

## KI V3 gegen KI V2 (1000 Partien je Stufe, 2 Spieler, gleiche Persönlichkeit, Sitzplatz wechselt)

V3 nutzt zusätzlich Gedächtnis (öffentlich aufgedeckte Reihenfolgen), ein Gegnermodell aus dem Zweifel-Protokoll und Spielstand-Strategie.

| Stufe | V3 gewinnt | V2 gewinnt | Unentschieden |
|---|---|---|---|
| EASY | 429 (42.9 %) | 502 (50.2 %) | 69 (6.9 %) |
| MEDIUM | 496 (49.6 %) | 449 (44.9 %) | 55 (5.5 %) |
| HARD | 556 (55.6 %) | 379 (37.9 %) | 65 (6.5 %) |
| EXPERT | 562 (56.2 %) | 354 (35.4 %) | 84 (8.4 %) |

## Zweifel-Verhalten nach Stufe (alle Partien)

| Stufe | Entscheidungen | davon Zweifel | Zweifel berechtigt |
|---|---|---|---|
| EASY | 74384 | 56697 (76.2 %) | 20507 (36.2 %) |
| MEDIUM | 74296 | 42989 (57.9 %) | 19645 (45.7 %) |
| HARD | 74328 | 40210 (54.1 %) | 20700 (51.5 %) |
| EXPERT | 74240 | 32483 (43.8 %) | 21272 (65.5 %) |

## Siegquote nach Stufe (Platz 1 inkl. geteilter Siege / Teilnahmen)

| Stufe | Teilnahmen | Siege | Quote |
|---|---|---|---|
| EASY | 9298 | 727 | 7.8 % |
| MEDIUM | 9287 | 1665 | 17.9 % |
| HARD | 9291 | 3246 | 34.9 % |
| EXPERT | 9280 | 5321 | 57.3 % |

## Siegquote nach Persönlichkeit

| Persönlichkeit | Teilnahmen | Siege | Quote |
|---|---|---|---|
| Prof. Pixel | 3390 | 1029 | 30.4 % |
| Zocker-Zora | 3372 | 913 | 27.1 % |
| Vorsichtiger Vito | 3391 | 1053 | 31.1 % |
| Sportskanone Sina | 3383 | 1054 | 31.2 % |
| Tüftler Theo | 3352 | 1080 | 32.2 % |
| Naturfreundin Lexi | 3393 | 1049 | 30.9 % |
| Bruno Bauchgefühl | 3386 | 810 | 23.9 % |
| Kapitän Knut | 3374 | 1033 | 30.6 % |
| Strategin Stella | 3382 | 1106 | 32.7 % |
| Selbstbewusste Selma | 3373 | 1089 | 32.3 % |
| Chaos-Charly | 3360 | 743 | 22.1 % |
